package com.glowblocks;

import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class GlowConfig {
	public static final ChatFormatting[] COLORS = {
		ChatFormatting.AQUA, ChatFormatting.GREEN, ChatFormatting.YELLOW, ChatFormatting.GOLD,
		ChatFormatting.RED, ChatFormatting.LIGHT_PURPLE, ChatFormatting.BLUE, ChatFormatting.WHITE };
	public static final int MIN_RADIUS = 8, MAX_RADIUS = 64, MAX_ENTITIES = 256;

	public static boolean enabled = false;
	public static int radius = 24;
	public static int colorIndex = 0;
	/** Blocs sélectionnés (instances du registre). */
	public static final Set<Block> blocks = new HashSet<>();

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("glowblocks.json"); }

	public static void resetBlocks() {
		blocks.clear();
		blocks.addAll(List.of(Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, Blocks.ANCIENT_DEBRIS,
				Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE));
	}

	public static void load() {
		resetBlocks();
		Path p = file();
		if (!Files.exists(p)) return;
		try {
			JsonObject o = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
			if (o.has("enabled")) enabled = o.get("enabled").getAsBoolean();
			if (o.has("radius")) radius = Math.max(MIN_RADIUS, Math.min(MAX_RADIUS, o.get("radius").getAsInt()));
			if (o.has("color")) colorIndex = Math.floorMod(o.get("color").getAsInt(), COLORS.length);
			if (o.has("blocks")) {
				blocks.clear();
				for (JsonElement e : o.getAsJsonArray("blocks")) {
					Identifier id = Identifier.tryParse(e.getAsString());
					if (id != null) BuiltInRegistries.BLOCK.getOptional(id).ifPresent(blocks::add);
				}
			}
		} catch (Exception e) { GlowBlocks.LOGGER.error("Failed to load config", e); }
	}

	public static void save() {
		JsonObject o = new JsonObject();
		o.addProperty("enabled", enabled);
		o.addProperty("radius", radius);
		o.addProperty("color", colorIndex);
		JsonArray a = new JsonArray();
		for (Block b : blocks) a.add(BuiltInRegistries.BLOCK.getKey(b).toString());
		o.add("blocks", a);
		try {
			Files.createDirectories(file().getParent());
			Files.writeString(file(), GSON.toJson(o));
		} catch (Exception e) { GlowBlocks.LOGGER.error("Failed to save config", e); }
	}
}
