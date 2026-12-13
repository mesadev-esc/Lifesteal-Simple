package dev.mesa.lssimple;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import net.minecraft.server.players.NameAndId;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The beacon of life, a one time use revive beacon.
 *
 * <p>Like the heart it is a vanilla block carrying a marker in its custom data, so vanilla clients
 * render it as an ordinary beacon without this mod installed. Right clicking a placed revive beacon
 * shows the banned players as heads; clicking a head unbans that player and destroys the beacon.
 */
public final class ReviveBeacon {
	public static final String MARKER = "lifesteal_revive_beacon";
	public static final Component NAME = Component.literal("Beacon of Life")
			.withStyle(ChatFormatting.AQUA)
			.withStyle(style -> style.withItalic(false));

	private ReviveBeacon() {
	}

	/**
	 * The beacon item to give: a non stackable beacon named "Beacon of Life" carrying the marker.
	 */
	public static ItemStack create() {
		ItemStack stack = new ItemStack(Items.BEACON);
		stack.set(DataComponents.CUSTOM_NAME, NAME);
		stack.set(DataComponents.MAX_STACK_SIZE, 1);

		CompoundTag marker = new CompoundTag();
		marker.putBoolean(MARKER, true);
		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(marker));

		return stack;
	}

	public static boolean isReviveBeacon(ItemStack stack) {
		if (stack.isEmpty() || !stack.is(Items.BEACON)) {
			return false;
		}

		if (NAME.getString().equals(stack.getHoverName().getString())) {
			return true;
		}

		CustomData data = stack.get(DataComponents.CUSTOM_DATA);

		return data != null && data.copyTag().getBooleanOr(MARKER, false);
	}

	/**
	 * Whether the placed block is a revive beacon. Placing a block copies the item's custom data onto
	 * the block entity, which is how the placed marker is found.
	 */
	public static boolean isReviveBeacon(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);

		if (!state.is(Blocks.BEACON)) {
			return false;
		}

		BlockEntity blockEntity = level.getBlockEntity(pos);

		if (blockEntity == null) {
			return false;
		}

		CustomData data = blockEntity.components().get(DataComponents.CUSTOM_DATA);

		return data != null && data.copyTag().getBooleanOr(MARKER, false);
	}

	public static net.minecraft.world.InteractionResult use(ServerPlayer player, Level level, BlockPos pos) {
		player.openMenu(new ReviveMenu.Provider(pos, bannedPlayers(player.level().getServer())));

		return net.minecraft.world.InteractionResult.CONSUME;
	}

	/**
	 * Every currently banned player, in a stable order so the heads do not jump around.
	 */
	static List<BannedPlayer> bannedPlayers(MinecraftServer server) {
		List<BannedPlayer> banned = new ArrayList<>();

		for (var entry : server.getPlayerList().getBans().getEntries()) {
			NameAndId nameAndId = entry.getUser();
			String name = nameAndId.name();

			if (name == null || name.isBlank()) {
				continue;
			}

			banned.add(new BannedPlayer(nameAndId.id(), name));
		}

		banned.sort(Comparator.comparing(BannedPlayer::name, String.CASE_INSENSITIVE_ORDER));

		return banned;
	}

	/**
	 * Unbans the player, gives them a fresh start of {@link PermanentHearts#REVIVED_HEARTS} hearts and
	 * destroys the beacon that was clicked, without dropping it.
	 */
	static void revive(ServerPlayer player, BlockPos pos, BannedPlayer target) {
		ServerLevel level = (ServerLevel) player.level();
		MinecraftServer server = level.getServer();

		if (server.getPlayerList().getBans().remove(new NameAndId(target.id(), target.name()))) {
			LifestealSimple.LOGGER.info("{} revived {}", player.getName().getString(), target.name());
		} else {
			LifestealSimple.LOGGER.info("{} used a revive beacon on {}, who was no longer banned", player.getName().getString(), target.name());
		}

		PermanentHearts.set(target.id(), PermanentHearts.REVIVED_HEARTS);

		level.removeBlockEntity(pos);
		level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());

		player.sendSystemMessage(Component.literal("Revived " + target.name() + " with "
				+ PermanentHearts.REVIVED_HEARTS + " hearts. The Beacon of Life is gone."));
	}

	static ItemStack head(BannedPlayer target) {
		ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
		stack.set(DataComponents.PROFILE, ResolvableProfile.createUnresolved(target.name()));
		stack.set(DataComponents.CUSTOM_NAME, Component.literal(target.name())
				.withStyle(ChatFormatting.WHITE)
				.withStyle(style -> style.withItalic(false)));

		return stack;
	}

	/**
	 * A player that is currently banned.
	 */
	record BannedPlayer(UUID id, String name) {
	}
}
