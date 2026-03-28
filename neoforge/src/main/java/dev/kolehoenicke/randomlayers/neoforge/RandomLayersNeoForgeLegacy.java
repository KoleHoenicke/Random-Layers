package dev.kolehoenicke.randomlayers.neoforge;

import dev.kolehoenicke.randomlayers.RandomLayersCore;
import dev.kolehoenicke.randomlayers.platform.PlatformBridge;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod(RandomLayersCore.MOD_ID)
public final class RandomLayersNeoForgeLegacy {
	public RandomLayersNeoForgeLegacy() {
		PlatformBridge.bootstrap(
			() -> FMLPaths.CONFIGDIR.get(),
			modId -> ModList.get().isLoaded(modId)
		);
		RandomLayersCore.initialize();
	}
}
