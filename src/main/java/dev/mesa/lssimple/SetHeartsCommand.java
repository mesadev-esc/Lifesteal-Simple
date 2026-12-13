package dev.mesa.lssimple;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * /sethearts &lt;player&gt; &lt;amount&gt; sets a player's permanent hearts directly.
 */
public final class SetHeartsCommand {
	private SetHeartsCommand() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> register(dispatcher));
	}

	private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("sethearts")
				.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				.then(Commands.argument("player", EntityArgument.player())
						.then(Commands.argument("amount", IntegerArgumentType.integer(PermanentHearts.MIN_HEARTS))
								.executes(context -> setHearts(context,
										EntityArgument.getPlayer(context, "player"),
										IntegerArgumentType.getInteger(context, "amount"))))));
	}

	private static int setHearts(com.mojang.brigadier.context.CommandContext<CommandSourceStack> context, ServerPlayer target, int amount) {
		PermanentHearts.set(target.getUUID(), amount);
		PermanentHearts.apply(target);

		String name = target.getName().getString();

		context.getSource().sendSuccess(() -> Component.literal("Set " + name + "'s permanent hearts to " + amount + "."), true);
		target.sendSystemMessage(Component.literal("Your permanent hearts were set to " + amount + "."));

		return amount;
	}
}
