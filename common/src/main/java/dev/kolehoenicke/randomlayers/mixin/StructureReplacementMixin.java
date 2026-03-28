package dev.kolehoenicke.randomlayers.mixin;

import dev.kolehoenicke.randomlayers.config.RandomLayersConfig;
import dev.kolehoenicke.randomlayers.worldgen.YLevelBlockSelector;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkGenerator.class)
public class StructureReplacementMixin {
	@Inject(method = "generateFeatures", at = @At("TAIL"))
	private void randomlayers$replaceStructures(
		StructureWorldAccess world,
		Chunk chunk,
		StructureAccessor structureAccessor,
		CallbackInfo ci
	) {
		long worldSeed = world.toServerWorld().getSeed();
		RegistryKey<World> dimensionKey = world.toServerWorld().getRegistryKey();
		replaceBlocksByYLevel(chunk, worldSeed, dimensionKey);
	}

	private static void replaceBlocksByYLevel(
		Chunk chunk,
		long worldSeed,
		RegistryKey<World> dimensionKey
	) {
		RandomLayersConfig config = RandomLayersConfig.INSTANCE;
		if (!config.replaceStructures) {
			return;
		}
		if (!config.isDimensionEnabled(dimensionKey)) {
			return;
		}

		ChunkSection[] sections = chunk.getSectionArray();
		ChunkPos chunkPos = chunk.getPos();
		int startX = chunkPos.getStartX();
		int startZ = chunkPos.getStartZ();

		for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
			ChunkSection section = sections[sectionIndex];
			if (section == null || section.isEmpty()) {
				continue;
			}

			int sectionY = chunk.sectionIndexToCoord(sectionIndex);
			int minYInSection = sectionY * 16;

			for (int localY = 0; localY < 16; localY++) {
				int actualY = minYInSection + localY;
				if (actualY < chunk.getBottomY() || actualY >= chunk.getTopY()) {
					continue;
				}

				BlockState selectedState = YLevelBlockSelector
					.selectBlockForYLevel(actualY, worldSeed, dimensionKey)
					.getDefaultState();

				for (int localX = 0; localX < 16; localX++) {
					for (int localZ = 0; localZ < 16; localZ++) {
						BlockState currentState = section.getBlockState(localX, localY, localZ);
						boolean hasBlockEntity = currentState.hasBlockEntity();

						if (currentState.isAir()) {
							continue;
						}

						if (hasBlockEntity && (config.preserveAllBlockEntities || config.preserveBlockEntityBlocks)) {
							continue;
						}

						if (config.preserveVanillaCriticalBlocks && isVanillaCriticalState(currentState)) {
							continue;
						}

						if (config.preserveBottomBedrockOnly
							&& currentState.isOf(Blocks.BEDROCK)
							&& actualY <= chunk.getBottomY() + 4) {
							continue;
						}

						if (isShortGrass(currentState) && World.END.equals(dimensionKey)) {
							continue;
						}

						if (isTallFlowerLike(currentState)
							|| isShortGrass(currentState)
							|| isShortDryGrass(currentState)
							|| currentState.isOf(Blocks.DEAD_BUSH)) {
							if (hasBlockEntity) {
								BlockPos worldPos = new BlockPos(startX + localX, actualY, startZ + localZ);
								chunk.removeBlockEntity(worldPos);
							}
							section.setBlockState(localX, localY, localZ, Blocks.AIR.getDefaultState(), false);
							continue;
						}

						BlockPos worldPos = new BlockPos(startX + localX, actualY, startZ + localZ);
						BlockState replacementState = selectedState;
						if (selectedState.isOf(Blocks.COBWEB) && isAdjacentToWater(chunk, worldPos)) {
							replacementState = Blocks.STONE.getDefaultState();
						}

						if (hasBlockEntity) {
							chunk.removeBlockEntity(worldPos);
						}
						section.setBlockState(localX, localY, localZ, replacementState, false);
					}
				}
			}
		}
	}

	private static boolean isAdjacentToWater(Chunk chunk, BlockPos pos) {
		for (Direction direction : Direction.values()) {
			BlockPos adjacentPos = pos.offset(direction);
			BlockState adjacentState = chunk.getBlockState(adjacentPos);
			if (adjacentState.isOf(Blocks.WATER)) {
				return true;
			}
		}
		return false;
	}

	private static boolean isShortDryGrass(BlockState state) {
		Identifier id = Registries.BLOCK.getId(state.getBlock());
		return id != null && "minecraft".equals(id.getNamespace()) && "short_dry_grass".equals(id.getPath());
	}

	private static boolean isShortGrass(BlockState state) {
		Identifier id = Registries.BLOCK.getId(state.getBlock());
		if (id == null || !"minecraft".equals(id.getNamespace())) {
			return false;
		}
		return "short_grass".equals(id.getPath()) || "grass".equals(id.getPath());
	}

	private static boolean isTallFlowerLike(BlockState state) {
		Identifier id = Registries.BLOCK.getId(state.getBlock());
		if (id == null || !"minecraft".equals(id.getNamespace())) {
			return false;
		}
		String path = id.getPath();
		return "sunflower".equals(path)
			|| "lilac".equals(path)
			|| "rose_bush".equals(path)
			|| "peony".equals(path)
			|| "tall_grass".equals(path)
			|| "large_fern".equals(path);
	}

	private static boolean isVanillaCriticalState(BlockState state) {
		return state.isOf(Blocks.CHEST)
			|| state.isOf(Blocks.TRAPPED_CHEST)
			|| state.isOf(Blocks.END_PORTAL_FRAME)
			|| state.isOf(Blocks.WATER)
			|| state.isOf(Blocks.LAVA)
			|| state.isOf(Blocks.SPAWNER)
			|| state.isOf(Blocks.BEDROCK)
			|| state.isOf(Blocks.AIR);
	}
}
