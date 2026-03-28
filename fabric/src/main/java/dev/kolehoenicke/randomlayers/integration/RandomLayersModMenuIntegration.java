package dev.kolehoenicke.randomlayers.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.kolehoenicke.randomlayers.platform.PlatformBridge;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RandomLayersModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		if (!PlatformBridge.isModLoaded("cloth-config")) {
			return parent -> null;
		}
		return RandomLayersConfigScreen::create;
	}
}
