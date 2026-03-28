package dev.kolehoenicke.randomlayers.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.kolehoenicke.randomlayers.RandomLayersCore;
import dev.kolehoenicke.randomlayers.platform.PlatformBridge;
import dev.kolehoenicke.randomlayers.worldgen.YLevelBlockSelector;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;

public final class RandomLayersConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final String CONFIG_FILE_NAME = "randomlayers.json";

	public static RandomLayersConfig INSTANCE = defaults();

	public boolean includeModdedBlocks = true;
	public List<String> namespaceBlacklist = new ArrayList<>();
	public List<String> blockIdBlacklist = new ArrayList<>();
	public boolean replaceStructures = true;
	public boolean preserveAllBlockEntities = true;
	public boolean preserveBlockEntityBlocks = true;
	public boolean preserveVanillaCriticalBlocks = true;
	public boolean preserveBottomBedrockOnly = true;
	public boolean enableOverworld = true;
	public boolean enableNether = true;
	public boolean enableEnd = true;

	private static RandomLayersConfig defaults() {
		return new RandomLayersConfig();
	}

	public static synchronized void load() {
		Path configPath = getConfigPath();
		try {
			if (Files.notExists(configPath)) {
				INSTANCE = defaults();
				save();
				RandomLayersCore.LOGGER.info("Created default config at {}", configPath);
				return;
			}

			try (Reader reader = Files.newBufferedReader(configPath)) {
				RandomLayersConfig loaded = GSON.fromJson(reader, RandomLayersConfig.class);
				INSTANCE = loaded == null ? defaults() : loaded;
			}
		} catch (Exception e) {
			RandomLayersCore.LOGGER.error("Failed to load config, falling back to defaults", e);
			INSTANCE = defaults();
		}

		INSTANCE.normalize();
		reloadCaches();
	}

	public static synchronized void save() {
		Path configPath = getConfigPath();
		INSTANCE.normalize();
		try {
			Files.createDirectories(configPath.getParent());
			try (Writer writer = Files.newBufferedWriter(configPath)) {
				GSON.toJson(INSTANCE, writer);
			}
		} catch (Exception e) {
			RandomLayersCore.LOGGER.error("Failed to save config at {}", configPath, e);
		}
		reloadCaches();
	}

	public static synchronized void reload() {
		load();
	}

	public static void reloadCaches() {
		TerrainConfig.clearCachedValidBlocks();
		YLevelBlockSelector.clearCache();
	}

	public void normalize() {
		namespaceBlacklist = normalizeNamespaceList(namespaceBlacklist);
		blockIdBlacklist = normalizeBlockIdList(blockIdBlacklist);
	}

	public boolean isDimensionEnabled(RegistryKey<World> dimensionKey) {
		if (World.OVERWORLD.equals(dimensionKey)) {
			return enableOverworld;
		}
		if (World.NETHER.equals(dimensionKey)) {
			return enableNether;
		}
		if (World.END.equals(dimensionKey)) {
			return enableEnd;
		}
		return true;
	}

	private static List<String> normalizeNamespaceList(List<String> values) {
		if (values == null) {
			return new ArrayList<>();
		}
		Set<String> normalized = values.stream()
			.filter(value -> value != null && !value.isBlank())
			.map(value -> value.trim().toLowerCase(Locale.ROOT))
			.collect(Collectors.toCollection(LinkedHashSet::new));
		return new ArrayList<>(normalized);
	}

	private static List<String> normalizeBlockIdList(List<String> values) {
		if (values == null) {
			return new ArrayList<>();
		}
		Set<String> normalized = values.stream()
			.filter(value -> value != null && !value.isBlank())
			.map(value -> value.trim().toLowerCase(Locale.ROOT))
			.collect(Collectors.toCollection(LinkedHashSet::new));
		return new ArrayList<>(normalized);
	}

	private static Path getConfigPath() {
		return PlatformBridge.getConfigDir().resolve(CONFIG_FILE_NAME);
	}
}
