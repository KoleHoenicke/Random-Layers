package dev.kolehoenicke.randomlayers;

import dev.kolehoenicke.randomlayers.platform.PlatformBridge;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class RandomLayers implements ModInitializer {
	@Override
	public void onInitialize() {
		PlatformBridge.bootstrap(
			() -> FabricLoader.getInstance().getConfigDir(),
			modId -> FabricLoader.getInstance().isModLoaded(modId)
		);
		RandomLayersCore.initialize();
	}
}
