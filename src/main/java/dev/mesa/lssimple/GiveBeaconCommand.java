package dev.mesa.lssimple;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/**
 * {@code /give_beacon_of_life [player]}: hands out a Beacon of Life without spelling out the item
 * components by hand.
 */
public final class GiveBeaconCommand {
	private GiveBeaconCommand() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> register(dispatcher));
	}

	private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("give_beacon_of_life")
				.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				.executes(context -> give(context, context.getSource().getPlayerOrException()))
				.then(Commands.argument("player", EntityArgument.player())
						.executes(context -> give(context, EntityArgument.getPlayer(context, "player")))));
	}

	private static int give(CommandContext<CommandSourceStack> context, ServerPlayer target) {
		ItemStack beacon = ReviveBeacon.create();

		if (!target.getInventory().add(beacon) && !beacon.isEmpty()) {
			target.level().addFreshEntity(new ItemEntity(target.level(), target.getX(), target.getY() + 0.5D, target.getZ(), beacon));
		}

		context.getSource().sendSuccess(() -> Component.literal("Gave a Beacon of Life to " + target.getName().getString() + "."), true);

		return 1;
	}
}
