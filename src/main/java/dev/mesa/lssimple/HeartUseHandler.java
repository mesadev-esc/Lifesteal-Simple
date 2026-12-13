package dev.mesa.lssimple;

import net.fabricmc.fabric.api.event.player.BlockEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class HeartUseHandler {
	private HeartUseHandler() {
	}

	public static void register() {
		UseItemCallback.EVENT.register((player, level, hand) -> consume(player, level, hand));
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (ReviveBeacon.isReviveBeacon(level, hitResult.getBlockPos()) && level instanceof ServerLevel) {
				return InteractionResult.PASS;
			}

			return consume(player, level, hand);
		});
		// These are FIRST_NON_NULL events: returning null lets vanilla (and other mods) handle the block.
		// Returning PASS here would swallow every chest, crafting table and furnace interaction.
		BlockEvents.USE_WITHOUT_ITEM.register((state, level, pos, player, hitResult) -> {
			if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !ReviveBeacon.isReviveBeacon(level, pos)) {
				return null;
			}

			return ReviveBeacon.use(serverPlayer, level, pos);
		});
		BlockEvents.USE_ITEM_ON.register((stack, state, level, pos, player, hand, hitResult) -> {
			if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !ReviveBeacon.isReviveBeacon(level, pos)) {
				return null;
			}

			// Clicking a revive beacon with an item in hand opens the menu instead of using the item on it.
			return ReviveBeacon.use(serverPlayer, level, pos);
		});
	}

	private static InteractionResult consume(Player player, Level level, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (!HeartStacks.isHeart(stack)) {
			return InteractionResult.PASS;
		}

		if (!(level instanceof ServerLevel) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.PASS;
		}

		int hearts = PermanentHearts.get(serverPlayer.getUUID()) + 1;
		PermanentHearts.set(serverPlayer.getUUID(), hearts);
		PermanentHearts.apply(serverPlayer);
		stack.shrink(1);

		return InteractionResult.SUCCESS;
	}
}
