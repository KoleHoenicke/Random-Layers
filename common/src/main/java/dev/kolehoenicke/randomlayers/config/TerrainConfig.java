package dev.kolehoenicke.randomlayers.config;

import dev.kolehoenicke.randomlayers.RandomLayersCore;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.world.World;

public class TerrainConfig {
	private static final Set<Block> BLACKLISTED_BLOCKS = new HashSet<>();
	private static final Map<RegistryKey<World>, Set<Block>> ENVIRONMENT_BLACKLISTS = new HashMap<>();
	private static final Map<RegistryKey<World>, Map<Integer, Block>> FORCED_BLOCKS = new HashMap<>();
	private static List<Block> cachedValidBlocks;
	private static final Map<RegistryKey<World>, List<Block>> cachedValidBlocksByEnvironment = new ConcurrentHashMap<>();

	private static void initializeEnvironmentBlacklists() {
		Set<Block> netherBlacklist = new HashSet<>();
		netherBlacklist.add(Blocks.ICE);
		netherBlacklist.add(Blocks.PACKED_ICE);
		netherBlacklist.add(Blocks.BLUE_ICE);
		netherBlacklist.add(Blocks.SNOW);
		netherBlacklist.add(Blocks.SNOW_BLOCK);
		netherBlacklist.add(Blocks.POWDER_SNOW);
		netherBlacklist.add(Blocks.TNT);
		ENVIRONMENT_BLACKLISTS.put(World.NETHER, netherBlacklist);

		Set<Block> endBlacklist = new HashSet<>();
		endBlacklist.add(Blocks.NETHERRACK);
		endBlacklist.add(Blocks.WATER);
		endBlacklist.add(Blocks.SOUL_SOIL);
		endBlacklist.add(Blocks.CRIMSON_NYLIUM);
		endBlacklist.add(Blocks.WARPED_NYLIUM);
		ENVIRONMENT_BLACKLISTS.put(World.END, endBlacklist);

		ENVIRONMENT_BLACKLISTS.put(World.OVERWORLD, Set.of(Blocks.LAVA, Blocks.TNT));
	}

	public static List<Block> getValidBlocks() {
		if (cachedValidBlocks == null) {
			cachedValidBlocks = Registries.BLOCK.stream()
				.filter(block -> !BLACKLISTED_BLOCKS.contains(block))
				.filter(TerrainConfig::isAllowedByUserConfig)
				.filter(TerrainConfig::isFullSolidBlock)
				.collect(Collectors.toList());
			RandomLayersCore.LOGGER.info("Cached {} valid solid blocks for layer generation", cachedValidBlocks.size());
		}
		return cachedValidBlocks;
	}

	private static boolean isFullSolidBlock(Block block) {
		if (block == Blocks.WATER || block == Blocks.LAVA || block == Blocks.SOUL_SAND) {
			return true;
		}

		BlockState state = block.getDefaultState();
		VoxelShape shape = state.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN);
		return shape.equals(VoxelShapes.fullCube());
	}

	public static boolean isBlacklisted(Block block) {
		return BLACKLISTED_BLOCKS.contains(block);
	}

	public static void addToBlacklist(Block block) {
		BLACKLISTED_BLOCKS.add(block);
		clearCachedValidBlocks();
	}

	public static void addToEnvironmentBlacklist(RegistryKey<World> dimensionKey, Block block) {
		ENVIRONMENT_BLACKLISTS.computeIfAbsent(dimensionKey, key -> new HashSet<>()).add(block);
		clearCachedValidBlocksForEnvironment(dimensionKey);
	}

	public static void removeFromEnvironmentBlacklist(RegistryKey<World> dimensionKey, Block block) {
		Set<Block> blacklist = ENVIRONMENT_BLACKLISTS.get(dimensionKey);
		if (blacklist != null) {
			blacklist.remove(block);
			clearCachedValidBlocksForEnvironment(dimensionKey);
		}
	}

	public static boolean isBlacklistedInEnvironment(RegistryKey<World> dimensionKey, Block block) {
		Set<Block> blacklist = ENVIRONMENT_BLACKLISTS.get(dimensionKey);
		return blacklist != null && blacklist.contains(block);
	}

	public static void setForcedBlock(RegistryKey<World> dimensionKey, int yLevel, Block block) {
		FORCED_BLOCKS.computeIfAbsent(dimensionKey, key -> new HashMap<>()).put(yLevel, block);
		RandomLayersCore.LOGGER.info("Forced block {} at Y={} in dimension {}", block, yLevel, dimensionKey.getValue());
	}

	public static Block getForcedBlock(RegistryKey<World> dimensionKey, int yLevel) {
		Map<Integer, Block> forcedBlocks = FORCED_BLOCKS.get(dimensionKey);
		if (forcedBlocks != null) {
			return forcedBlocks.get(yLevel);
		}
		return null;
	}

	public static void removeForcedBlock(RegistryKey<World> dimensionKey, int yLevel) {
		Map<Integer, Block> forcedBlocks = FORCED_BLOCKS.get(dimensionKey);
		if (forcedBlocks != null) {
			forcedBlocks.remove(yLevel);
			if (forcedBlocks.isEmpty()) {
				FORCED_BLOCKS.remove(dimensionKey);
			}
		}
	}

	public static void clearForcedBlocksForDimension(RegistryKey<World> dimensionKey) {
		FORCED_BLOCKS.remove(dimensionKey);
	}

	public static List<Block> getValidBlocksForEnvironment(RegistryKey<World> dimensionKey) {
		return cachedValidBlocksByEnvironment.computeIfAbsent(dimensionKey, key -> {
			Set<Block> environmentBlacklist = ENVIRONMENT_BLACKLISTS.get(key);
			List<Block> blocks = Registries.BLOCK.stream()
				.filter(block -> !BLACKLISTED_BLOCKS.contains(block))
				.filter(TerrainConfig::isAllowedByUserConfig)
				.filter(block -> environmentBlacklist == null || !environmentBlacklist.contains(block))
				.filter(TerrainConfig::isFullSolidBlock)
				.collect(Collectors.toList());
			RandomLayersCore.LOGGER.info(
				"Cached {} valid solid blocks for dimension {}",
				blocks.size(),
				key.getValue()
			);
			return blocks;
		});
	}

	private static boolean isAllowedByUserConfig(Block block) {
		Identifier id = Registries.BLOCK.getId(block);
		if (id == null) {
			return false;
		}

		RandomLayersConfig config = RandomLayersConfig.INSTANCE;
		String namespace = id.getNamespace();
		String fullId = id.toString();

		if (!config.includeModdedBlocks && !"minecraft".equals(namespace)) {
			return false;
		}

		if (config.namespaceBlacklist.contains(namespace)) {
			return false;
		}

		return !config.blockIdBlacklist.contains(fullId);
	}

	public static void clearCachedValidBlocks() {
		cachedValidBlocks = null;
		cachedValidBlocksByEnvironment.clear();
	}

	private static void clearCachedValidBlocksForEnvironment(RegistryKey<World> dimensionKey) {
		cachedValidBlocksByEnvironment.remove(dimensionKey);
	}

	private static boolean shouldBlacklistByType(Block block) {
		String translationKey = block.getTranslationKey();
		if (translationKey.endsWith("shulker_box")
			|| translationKey.endsWith("leaves")
			|| translationKey.endsWith("chest")
			|| translationKey.endsWith("glass")
			|| translationKey.endsWith("powder")) {
			return true;
		}

		Identifier id = Registries.BLOCK.getId(block);
		if (id == null || !"minecraft".equals(id.getNamespace())) {
			return false;
		}

		String path = id.getPath();
		return "sunflower".equals(path)
			|| "lilac".equals(path)
			|| "rose_bush".equals(path)
			|| "peony".equals(path)
			|| "tall_grass".equals(path)
			|| "large_fern".equals(path)
			|| "pink_petals".equals(path)
			|| "flower_pot".equals(path)
			|| path.startsWith("potted_");
	}

	private static void addOptionalBlacklist(String blockIdPath) {
		Registries.BLOCK.getOrEmpty(new Identifier("minecraft", blockIdPath)).ifPresent(BLACKLISTED_BLOCKS::add);
	}

	static {
		cachedValidBlocks = null;

		BLACKLISTED_BLOCKS.add(Blocks.AIR);
		BLACKLISTED_BLOCKS.add(Blocks.CAVE_AIR);
		BLACKLISTED_BLOCKS.add(Blocks.VOID_AIR);
		BLACKLISTED_BLOCKS.add(Blocks.BEDROCK);
		BLACKLISTED_BLOCKS.add(Blocks.BARRIER);
		BLACKLISTED_BLOCKS.add(Blocks.DIAMOND_ORE);
		BLACKLISTED_BLOCKS.add(Blocks.DIAMOND_BLOCK);
		BLACKLISTED_BLOCKS.add(Blocks.LIGHT);
		BLACKLISTED_BLOCKS.add(Blocks.STRUCTURE_VOID);
		BLACKLISTED_BLOCKS.add(Blocks.JIGSAW);
		BLACKLISTED_BLOCKS.add(Blocks.COMMAND_BLOCK);
		BLACKLISTED_BLOCKS.add(Blocks.CHAIN_COMMAND_BLOCK);
		BLACKLISTED_BLOCKS.add(Blocks.REPEATING_COMMAND_BLOCK);
		BLACKLISTED_BLOCKS.add(Blocks.STRUCTURE_BLOCK);
		BLACKLISTED_BLOCKS.add(Blocks.CHORUS_FLOWER);
		BLACKLISTED_BLOCKS.add(Blocks.CHORUS_PLANT);
		BLACKLISTED_BLOCKS.add(Blocks.END_PORTAL);
		BLACKLISTED_BLOCKS.add(Blocks.END_PORTAL_FRAME);
		BLACKLISTED_BLOCKS.add(Blocks.END_GATEWAY);
		BLACKLISTED_BLOCKS.add(Blocks.BEACON);
		BLACKLISTED_BLOCKS.add(Blocks.REINFORCED_DEEPSLATE);
		BLACKLISTED_BLOCKS.add(Blocks.DEEPSLATE_DIAMOND_ORE);
		BLACKLISTED_BLOCKS.add(Blocks.NETHER_PORTAL);
		BLACKLISTED_BLOCKS.add(Blocks.SPAWNER);
		BLACKLISTED_BLOCKS.add(Blocks.FIRE);
		BLACKLISTED_BLOCKS.add(Blocks.SOUL_FIRE);
		BLACKLISTED_BLOCKS.add(Blocks.BUBBLE_COLUMN);
		BLACKLISTED_BLOCKS.add(Blocks.WATER);
		BLACKLISTED_BLOCKS.add(Blocks.LAVA);
		BLACKLISTED_BLOCKS.add(Blocks.DRAGON_EGG);
		BLACKLISTED_BLOCKS.add(Blocks.ANVIL);
		BLACKLISTED_BLOCKS.add(Blocks.CHIPPED_ANVIL);
		BLACKLISTED_BLOCKS.add(Blocks.DAMAGED_ANVIL);
		BLACKLISTED_BLOCKS.add(Blocks.SCAFFOLDING);
		BLACKLISTED_BLOCKS.add(Blocks.MANGROVE_ROOTS);
		BLACKLISTED_BLOCKS.add(Blocks.FURNACE);
		BLACKLISTED_BLOCKS.add(Blocks.CRAFTING_TABLE);
		BLACKLISTED_BLOCKS.add(Blocks.BLAST_FURNACE);
		BLACKLISTED_BLOCKS.add(Blocks.SMOKER);
		BLACKLISTED_BLOCKS.add(Blocks.SMITHING_TABLE);
		BLACKLISTED_BLOCKS.add(Blocks.SUSPICIOUS_SAND);
		BLACKLISTED_BLOCKS.add(Blocks.SUSPICIOUS_GRAVEL);

		// Present in newer game versions, added dynamically for cross-version parity.
		addOptionalBlacklist("trial_spawner");
		addOptionalBlacklist("vault");
		addOptionalBlacklist("crafter");
		addOptionalBlacklist("test_block");
		addOptionalBlacklist("test_instance_block");

		Registries.BLOCK.stream()
			.filter(TerrainConfig::shouldBlacklistByType)
			.forEach(BLACKLISTED_BLOCKS::add);

		BLACKLISTED_BLOCKS.add(Blocks.SAND);
		BLACKLISTED_BLOCKS.add(Blocks.RED_SAND);
		BLACKLISTED_BLOCKS.add(Blocks.GRAVEL);
		BLACKLISTED_BLOCKS.add(Blocks.SUSPICIOUS_SAND);
		BLACKLISTED_BLOCKS.add(Blocks.SUSPICIOUS_GRAVEL);
		BLACKLISTED_BLOCKS.add(Blocks.ANVIL);
		BLACKLISTED_BLOCKS.add(Blocks.CHIPPED_ANVIL);
		BLACKLISTED_BLOCKS.add(Blocks.DAMAGED_ANVIL);
		BLACKLISTED_BLOCKS.add(Blocks.DRAGON_EGG);
		BLACKLISTED_BLOCKS.add(Blocks.SCAFFOLDING);

		initializeEnvironmentBlacklists();
	}
}
