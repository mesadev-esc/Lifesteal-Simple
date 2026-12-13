package dev.mesa.lssimple;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

/**
 * Builds and recognises the heart item.
 *
 * <p>The heart is a plain vanilla nether star carrying only vanilla components, so a vanilla client
 * can render and name it without this mod installed. A hidden marker in the custom data component
 * keeps renamed nether stars from counting as hearts. The marker is what the crafting recipe and
 * the {@code /give} command produce as well.
 */
public final class HeartStacks {
	private static final String MARKER = "lifesteal_heart";
	private static final Component HEART_NAME = Component.literal("Heart")
			.withStyle(ChatFormatting.RED)
			.withStyle(style -> style.withItalic(false));

	private HeartStacks() {
	}

	public static ItemStack create(int count) {
		ItemStack stack = new ItemStack(Items.NETHER_STAR, count);
		stack.set(DataComponents.CUSTOM_NAME, HEART_NAME);

		return identify(stack);
	}

	/**
	 * Adds the hidden heart marker to a nether star so the mod treats it as a heart.
	 */
	public static ItemStack identify(ItemStack stack) {
		CompoundTag marker = new CompoundTag();
		marker.putBoolean(MARKER, true);
		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(marker));

		return stack;
	}

	public static boolean isHeart(ItemStack stack) {
		if (stack.isEmpty() || !stack.is(Items.NETHER_STAR)) {
			return false;
		}

		CustomData data = stack.get(DataComponents.CUSTOM_DATA);

		return data != null && data.copyTag().getBooleanOr(MARKER, false);
	}

}
