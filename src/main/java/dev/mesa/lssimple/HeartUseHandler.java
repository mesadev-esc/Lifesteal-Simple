package dev.mesa.lssimple;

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
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> consume(player, level, hand));
	}

	private static InteractionResult consume(Player player, Level level, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (!HeartStacks.isHeart(stack)) {
			return InteractionResult.PASS;
		}

		if (!(level instanceof ServerLevel) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}

		int hearts = PermanentHearts.get(serverPlayer.getUUID()) + 1;
		PermanentHearts.set(serverPlayer.getUUID(), hearts);
		PermanentHearts.apply(serverPlayer);
		stack.shrink(1);

		return InteractionResult.SUCCESS;
	}
}
