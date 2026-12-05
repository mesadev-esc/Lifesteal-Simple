package dev.mesa.lssimple.mixin;

import dev.mesa.lssimple.HeartStacks;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin {
	@Inject(method = "dropEquipment", at = @At("HEAD"))
	private void lifestealSimple$destroyHeartsInsteadOfDropping(ServerLevel level, CallbackInfo info) {
		if (Boolean.TRUE.equals(level.getGameRules().get(GameRules.KEEP_INVENTORY))) {
			return;
		}

		Player player = (Player) (Object) this;
		Inventory inventory = player.getInventory();

		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			if (HeartStacks.isHeart(inventory.getItem(slot))) {
				inventory.setItem(slot, ItemStack.EMPTY);
			}
		}

		for (EquipmentSlot slot : EquipmentSlot.values()) {
			if (HeartStacks.isHeart(player.getItemBySlot(slot))) {
				player.setItemSlot(slot, ItemStack.EMPTY);
			}
		}
	}
}
