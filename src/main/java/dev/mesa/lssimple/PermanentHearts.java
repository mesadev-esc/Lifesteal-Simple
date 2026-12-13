package dev.mesa.lssimple;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.storage.LevelResource;

/**
 * Server side, persistent store of how many permanent hearts every player has.
 *
 * <p>One permanent heart is two health points, a fresh player starts with {@link #DEFAULT_HEARTS}
 * (the vanilla ten hearts) and can never go below {@link #MIN_HEARTS} while playing.
 */
public final class PermanentHearts {
	public static final int DEFAULT_HEARTS = 10;
	public static final int MIN_HEARTS = 1;
	public static final int REVIVED_HEARTS = 5;

	private static final double HEALTH_PER_HEART = 2.0D;
	private static final String FILE_NAME = "lifesteal_hearts.json";

	private static final Identifier MODIFIER_ID = LifestealSimple.id("permanent_hearts");

	private static final Map<UUID, Integer> HEARTS = new HashMap<>();
	private static Path saveFile;

	private PermanentHearts() {
	}

	public static int get(UUID player) {
		Integer hearts = HEARTS.get(player);

		return hearts == null ? DEFAULT_HEARTS : hearts;
	}

	public static void set(UUID player, int hearts) {
		HEARTS.put(player, Math.max(MIN_HEARTS, hearts));
		save();
	}

	/**
	 * Rewrites the max health attribute so the player's health matches their permanent hearts.
	 */
	public static void apply(ServerPlayer player) {
		AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);

		if (maxHealth == null) {
			return;
		}

		double bonus = get(player.getUUID()) * HEALTH_PER_HEART - DEFAULT_HEARTS * HEALTH_PER_HEART;

		if (bonus == 0.0D) {
			maxHealth.removeModifier(MODIFIER_ID);
		} else {
			maxHealth.addOrReplacePermanentModifier(new AttributeModifier(MODIFIER_ID, bonus, AttributeModifier.Operation.ADD_VALUE));
		}

		if (player.getHealth() > player.getMaxHealth()) {
			player.setHealth(player.getMaxHealth());
		}
	}

	public static void load(MinecraftServer server) {
		HEARTS.clear();
		saveFile = server.getWorldPath(LevelResource.ROOT).resolve(FILE_NAME);

		if (!Files.exists(saveFile)) {
			return;
		}

		try (Reader reader = Files.newBufferedReader(saveFile, StandardCharsets.UTF_8)) {
			JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

			for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
				try {
					HEARTS.put(UUID.fromString(entry.getKey()), Math.max(MIN_HEARTS, entry.getValue().getAsInt()));
				} catch (RuntimeException e) {
					LifestealSimple.LOGGER.warn("Skipping malformed hearts entry for {}", entry.getKey());
				}
			}
		} catch (IOException | RuntimeException e) {
			LifestealSimple.LOGGER.error("Failed to read {}", saveFile, e);
		}
	}

	public static void save() {
		if (saveFile == null) {
			return;
		}

		JsonObject root = new JsonObject();
		HEARTS.forEach((player, hearts) -> root.addProperty(player.toString(), hearts));

		try {
			Files.createDirectories(saveFile.getParent());
			Files.writeString(saveFile, new GsonBuilder().setPrettyPrinting().create().toJson(root), StandardCharsets.UTF_8);
		} catch (IOException e) {
			LifestealSimple.LOGGER.error("Failed to write {}", saveFile, e);
		}
	}
}
