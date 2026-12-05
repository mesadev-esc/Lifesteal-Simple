package dev.mesa.lssimple;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

public final class HeartStacks {
	private static final String MARKER = "lifesteal_heart";
	private static final Component HEART_NAME = Component.literal("Heart")
			.withStyle(ChatFormatting.RED)
			.withStyle(style -> style.withItalic(false));

	private HeartStacks() {
	}

	public static ItemStack create(int count) {
		ItemStack stack = new ItemStack(Items.NETHER_STAR, count);
		CompoundTag marker = new CompoundTag();
		marker.putBoolean(MARKER, true);

		stack.set(DataComponents.CUSTOM_NAME, HEART_NAME);
		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(marker));

		return stack;
	}

	public static boolean isHeart(ItemStack stack) {
		if (stack.isEmpty() || stack.getItem() != Items.NETHER_STAR) {
			return false;
		}

		CustomData data = stack.get(DataComponents.CUSTOM_DATA);

		return data != null && data.copyTag().getBooleanOr(MARKER, false);
	}
}
