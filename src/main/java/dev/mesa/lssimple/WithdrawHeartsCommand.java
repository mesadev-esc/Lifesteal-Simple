package dev.mesa.lssimple;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public final class WithdrawHeartsCommand {
	private WithdrawHeartsCommand() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> register(dispatcher));
	}

	private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("withdraw_hearts")
				.then(Commands.argument("amount", IntegerArgumentType.integer(1))
						.executes(context -> withdraw(context, IntegerArgumentType.getInteger(context, "amount"))))
				.executes(context -> {
					context.getSource().sendFailure(Component.literal("Usage: /withdraw_hearts <amount>"));
					return 0;
				}));
	}

	private static int withdraw(CommandContext<CommandSourceStack> context, int amount) throws CommandSyntaxException {
		ServerPlayer player = context.getSource().getPlayerOrException();
		int hearts = PermanentHearts.get(player.getUUID());
		int remaining = hearts - amount;

		if (remaining < PermanentHearts.MIN_HEARTS) {
			context.getSource().sendFailure(Component.literal("You cannot withdraw " + amount + " heart(s): you only have "
					+ hearts + " permanent heart(s) and must keep at least " + PermanentHearts.MIN_HEARTS + "."));
			return 0;
		}

		PermanentHearts.set(player.getUUID(), remaining);
		PermanentHearts.apply(player);

		ItemStack withdrawn = HeartStacks.create(amount);

		if (!player.getInventory().add(withdrawn) && !withdrawn.isEmpty()) {
			player.level().addFreshEntity(new ItemEntity(player.level(), player.getX(), player.getY() + 0.5D, player.getZ(), withdrawn));
		}
		return amount;
	}
}
