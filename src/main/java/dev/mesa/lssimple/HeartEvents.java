package dev.mesa.lssimple;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class HeartEvents {
	private static final long INDIRECT_KILL_WINDOW = 300L;

	private static final Map<UUID, LastAttacker> RECENT_ATTACKERS = new HashMap<>();

	private HeartEvents() {
	}

	public static void register() {
		ServerLifecycleEvents.SERVER_STARTED.register(PermanentHearts::load);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> PermanentHearts.save());

		ServerLivingEntityEvents.AFTER_DAMAGE.register(HeartEvents::rememberAttacker);
		ServerLivingEntityEvents.AFTER_DEATH.register(HeartEvents::onDeath);

		ServerPlayerEvents.JOIN.register(PermanentHearts::apply);
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			RECENT_ATTACKERS.remove(newPlayer.getUUID());
			PermanentHearts.apply(newPlayer);
		});
		ServerPlayerEvents.LEAVE.register(player -> RECENT_ATTACKERS.remove(player.getUUID()));
	}

	private static void rememberAttacker(LivingEntity entity, DamageSource source, float baseDamage, float damageTaken, boolean blocked) {
		if (!(entity instanceof ServerPlayer victim)) {
			return;
		}

		ServerPlayer attacker = responsiblePlayer(source);

		if (attacker == null || attacker == victim) {
			return;
		}

		RECENT_ATTACKERS.put(victim.getUUID(), new LastAttacker(attacker.getUUID(), victim.level().getGameTime()));
	}

	private static void onDeath(LivingEntity entity, DamageSource source) {
		if (!(entity instanceof ServerPlayer victim)) {
			return;
		}

		UUID victimId = victim.getUUID();
		int hearts = PermanentHearts.get(victimId);
		ServerPlayer killer = resolveKiller(victim, source);

		RECENT_ATTACKERS.remove(victimId);

		if (hearts <= PermanentHearts.MIN_HEARTS) {
			banForLastHeart(victim);
		} else {
			int remaining = hearts - 1;
			PermanentHearts.set(victimId, remaining);
			PermanentHearts.apply(victim);
		}

		if (killer != null && !killer.getUUID().equals(victimId)) {
			int gained = PermanentHearts.get(killer.getUUID()) + 1;
			PermanentHearts.set(killer.getUUID(), gained);
			PermanentHearts.apply(killer);
		}
	}

	private static ServerPlayer resolveKiller(ServerPlayer victim, DamageSource source) {
		ServerPlayer direct = responsiblePlayer(source);

		if (direct != null && direct != victim) {
			return direct;
		}

		LivingEntity killCredit = victim.getKillCredit();

		if (killCredit instanceof ServerPlayer player && player != victim) {
			return player;
		}

		LivingEntity lastAttacker = victim.getLastAttacker();

		if (lastAttacker instanceof ServerPlayer player && player != victim) {
			return player;
		}

		LastAttacker recent = RECENT_ATTACKERS.get(victim.getUUID());

		if (recent == null || victim.level().getGameTime() - recent.tick() > INDIRECT_KILL_WINDOW) {
			return null;
		}

		MinecraftServer server = victim.level().getServer();
		ServerPlayer player = server.getPlayerList().getPlayer(recent.player());

		return player == victim ? null : player;
	}

	private static ServerPlayer responsiblePlayer(DamageSource source) {
		Entity attacker = source.getEntity();

		if (attacker instanceof ServerPlayer player) {
			return player;
		}

		return null;
	}

	private static void banForLastHeart(ServerPlayer victim) {
		MinecraftServer server = victim.level().getServer();
		String reason = "You died on your last heart!";

		server.getPlayerList().getBans().add(new UserBanListEntry(victim.nameAndId(), new Date(), "Lifesteal", null, reason));
		victim.connection.disconnect(Component.literal(reason));

		LifestealSimple.LOGGER.info("Banned {} for dying on their last permanent heart", victim.getName().getString());
	}

	private record LastAttacker(UUID player, long tick) {
	}
}
