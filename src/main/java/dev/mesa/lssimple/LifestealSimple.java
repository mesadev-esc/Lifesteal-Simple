package dev.mesa.lssimple;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LifestealSimple implements ModInitializer {
	public static final String MOD_ID = "lifesteal_simple";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		HeartEvents.register();
		HeartUseHandler.register();
		WithdrawHeartsCommand.register();
		SetHeartsCommand.register();
		GiveBeaconCommand.register();

		LOGGER.info("Lifesteal Simple initialized");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
