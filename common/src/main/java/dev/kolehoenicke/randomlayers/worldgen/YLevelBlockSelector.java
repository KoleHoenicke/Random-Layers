package dev.kolehoenicke.randomlayers.worldgen;

import dev.kolehoenicke.randomlayers.config.TerrainConfig;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;

public class YLevelBlockSelector {
	private static final Map<RegistryKey<World>, Map<Integer, Block>> yLevelBlockCache = new ConcurrentHashMap<>();
	private static volatile Long cachedWorldSeed = null;

	public static Block selectBlockForYLevel(int yLevel, long worldSeed) {
		return selectBlockForYLevel(yLevel, worldSeed, null);
	}

	public static Block selectBlockForYLevel(int yLevel, long worldSeed, RegistryKey<World> dimensionKey) {
		if (dimensionKey != null) {
			Block forcedBlock = TerrainConfig.getForcedBlock(dimensionKey, yLevel);
			if (forcedBlock != null) {
				return forcedBlock;
			}
		}

		if (cachedWorldSeed == null || !cachedWorldSeed.equals(worldSeed)) {
			clearCache();
			cachedWorldSeed = worldSeed;
		}

		if (dimensionKey != null) {
			Map<Integer, Block> dimensionCache = yLevelBlockCache.get(dimensionKey);
			if (dimensionCache != null) {
				Block cachedBlock = dimensionCache.get(yLevel);
				if (cachedBlock != null) {
					return cachedBlock;
				}
			}
		}

		List<Block> blocks = dimensionKey != null
			? TerrainConfig.getValidBlocksForEnvironment(dimensionKey)
			: TerrainConfig.getValidBlocks();

		if (blocks.isEmpty()) {
			throw new IllegalStateException("No valid blocks available for Y-level generation!");
		}

		long seed = generateSeedFromYLevel(yLevel, worldSeed, dimensionKey);
		Random random = new Random(seed);
		int blockIndex = random.nextInt(blocks.size());
		Block selectedBlock = blocks.get(blockIndex);

		if (dimensionKey != null) {
			yLevelBlockCache
				.computeIfAbsent(dimensionKey, key -> new ConcurrentHashMap<>())
				.put(yLevel, selectedBlock);
		}

		return selectedBlock;
	}

	private static long generateSeedFromYLevel(int yLevel, long worldSeed, RegistryKey<World> dimensionKey) {
		long dimensionHash = 0L;
		if (dimensionKey != null) {
			dimensionHash = dimensionKey.getValue().toString().hashCode();
		}

		long seed = worldSeed ^ (yLevel * 486187739L) ^ (dimensionHash * 982451653L);
		seed ^= (seed >>> 33);
		seed *= -49064778989728563L;
		seed ^= (seed >>> 33);
		seed *= -4265267296055464877L;
		seed ^= (seed >>> 33);
		return seed;
	}

	public static void clearCache() {
		yLevelBlockCache.clear();
		cachedWorldSeed = null;
	}

	public static int getCacheSize() {
		return yLevelBlockCache.values().stream().mapToInt(Map::size).sum();
	}
}
