package dev.kolehoenicke.randomlayers.integration;

import dev.kolehoenicke.randomlayers.config.RandomLayersConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public final class RandomLayersConfigScreen {
	private RandomLayersConfigScreen() {
	}

	public static Screen create(Screen parent) {
		RandomLayersConfig config = RandomLayersConfig.INSTANCE;

		ConfigBuilder builder = ConfigBuilder.create()
			.setParentScreen(parent)
			.setTitle(Text.literal("Random Layers Config"));

		ConfigEntryBuilder entries = builder.entryBuilder();
		ConfigCategory compatibility = builder.getOrCreateCategory(Text.literal("Compatibility"));
		ConfigCategory dimensions = builder.getOrCreateCategory(Text.literal("Dimensions"));
		ConfigCategory blockPool = builder.getOrCreateCategory(Text.literal("Block Pool"));

		compatibility.addEntry(
			entries.startBooleanToggle(
				Text.literal("Replace generated structure blocks"),
				config.replaceStructures
			)
				.setDefaultValue(true)
				.setSaveConsumer(value -> config.replaceStructures = value)
				.build()
		);

		compatibility.addEntry(
			entries.startBooleanToggle(
				Text.literal("Preserve all block entities in structures"),
				config.preserveAllBlockEntities
			)
				.setDefaultValue(true)
				.setSaveConsumer(value -> config.preserveAllBlockEntities = value)
				.build()
		);

		compatibility.addEntry(
			entries.startBooleanToggle(
				Text.literal("Skip replacing blocks that have block entities"),
				config.preserveBlockEntityBlocks
			)
				.setDefaultValue(true)
				.setSaveConsumer(value -> config.preserveBlockEntityBlocks = value)
				.build()
		);

		compatibility.addEntry(
			entries.startBooleanToggle(
				Text.literal("Always preserve vanilla critical blocks"),
				config.preserveVanillaCriticalBlocks
			)
				.setDefaultValue(true)
				.setSaveConsumer(value -> config.preserveVanillaCriticalBlocks = value)
				.build()
		);

		compatibility.addEntry(
			entries.startBooleanToggle(
				Text.literal("Preserve bottom bedrock layer only"),
				config.preserveBottomBedrockOnly
			)
				.setDefaultValue(true)
				.setSaveConsumer(value -> config.preserveBottomBedrockOnly = value)
				.build()
		);

		dimensions.addEntry(
			entries.startBooleanToggle(
				Text.literal("Enable in Overworld"),
				config.enableOverworld
			)
				.setDefaultValue(true)
				.setSaveConsumer(value -> config.enableOverworld = value)
				.build()
		);

		dimensions.addEntry(
			entries.startBooleanToggle(
				Text.literal("Enable in Nether"),
				config.enableNether
			)
				.setDefaultValue(true)
				.setSaveConsumer(value -> config.enableNether = value)
				.build()
		);

		dimensions.addEntry(
			entries.startBooleanToggle(
				Text.literal("Enable in End"),
				config.enableEnd
			)
				.setDefaultValue(true)
				.setSaveConsumer(value -> config.enableEnd = value)
				.build()
		);

		blockPool.addEntry(
			entries.startBooleanToggle(
				Text.literal("Include modded blocks in layer pool"),
				config.includeModdedBlocks
			)
				.setDefaultValue(true)
				.setSaveConsumer(value -> config.includeModdedBlocks = value)
				.build()
		);

		blockPool.addEntry(
			entries.startStrList(
				Text.literal("Namespace blacklist (example: create)"),
				new ArrayList<>(config.namespaceBlacklist)
			)
				.setSaveConsumer(value -> config.namespaceBlacklist = normalize(value))
				.build()
		);

		blockPool.addEntry(
			entries.startStrList(
				Text.literal("Block ID blacklist (example: minecraft:tnt)"),
				new ArrayList<>(config.blockIdBlacklist)
			)
				.setSaveConsumer(value -> config.blockIdBlacklist = normalize(value))
				.build()
		);

		builder.setSavingRunnable(RandomLayersConfig::save);
		return builder.build();
	}

	private static List<String> normalize(List<String> raw) {
		return raw.stream()
			.filter(value -> value != null && !value.isBlank())
			.map(value -> value.trim().toLowerCase(Locale.ROOT))
			.distinct()
			.collect(Collectors.toCollection(ArrayList::new));
	}
}
