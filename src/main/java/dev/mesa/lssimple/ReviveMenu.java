package dev.mesa.lssimple;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/**
 * The "Who do you want to revive?" screen: a vanilla six row chest showing one head per banned player.
 *
 * <p>It uses a vanilla menu type because the client has no mod installed, so the screen is a chest
 * screen the vanilla client already knows how to draw. Clicking a head is handled on the server,
 * which unbans that player and destroys the beacon; nothing can be taken from or put into the menu.
 */
public final class ReviveMenu extends ChestMenu {
	private static final int COLUMNS = 9;
	private static final int ROWS = 6;

	private final BlockPos pos;
	private final List<ReviveBeacon.BannedPlayer> banned;

	private ReviveMenu(int id, Inventory inventory, BlockPos pos, List<ReviveBeacon.BannedPlayer> banned) {
		super(MenuType.GENERIC_9x6, id, inventory, menuContainer(banned), ROWS);
		this.pos = pos;
		this.banned = banned;
	}

	private static Container menuContainer(List<ReviveBeacon.BannedPlayer> banned) {
		SimpleContainer container = new SimpleContainer(COLUMNS * ROWS) {
			@Override
			public boolean canPlaceItem(int slot, ItemStack stack) {
				return false;
			}
		};

		int heads = Math.min(banned.size(), COLUMNS * ROWS);

		for (int index = 0; index < heads; index++) {
			container.setItem(index, ReviveBeacon.head(banned.get(index)));
		}

		return container;
	}

	@Override
	public void clicked(int slotId, int button, ContainerInput input, Player player) {
		if (slotId >= 0 && slotId < banned.size() && player instanceof ServerPlayer serverPlayer) {
			ReviveBeacon.BannedPlayer target = banned.get(slotId);

			serverPlayer.closeContainer();
			ReviveBeacon.revive(serverPlayer, pos, target);
		}

		// Everything else, including the player's own inventory shown below, does nothing.
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean stillValid(Player player) {
		return ReviveBeacon.isReviveBeacon(player.level(), pos);
	}

	/**
	 * Opens the menu with the given banned players in the given order.
	 */
	public record Provider(BlockPos pos, List<ReviveBeacon.BannedPlayer> banned) implements net.minecraft.world.MenuProvider {
		@Override
		public Component getDisplayName() {
			return Component.literal("Who do you want to revive?");
		}

		@Override
		public ReviveMenu createMenu(int id, Inventory inventory, Player player) {
			return new ReviveMenu(id, inventory, pos, banned);
		}
	}
}
