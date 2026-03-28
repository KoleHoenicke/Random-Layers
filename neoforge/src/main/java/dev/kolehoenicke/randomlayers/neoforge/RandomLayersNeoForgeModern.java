package dev.kolehoenicke.randomlayers.neoforge;

import dev.kolehoenicke.randomlayers.RandomLayersCore;
import dev.kolehoenicke.randomlayers.platform.PlatformBridge;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

@Mod(RandomLayersCore.MOD_ID)
public final class RandomLayersNeoForgeModern {
	public RandomLayersNeoForgeModern() {
		PlatformBridge.bootstrap(
			() -> FMLPaths.CONFIGDIR.get(),
			modId -> ModList.get().isLoaded(modId)
		);
		RandomLayersCore.initialize();
	}
}
