package dev.kolehoenicke.randomlayers;

import dev.kolehoenicke.randomlayers.config.RandomLayersConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RandomLayersCore {
	public static final String MOD_ID = "randomlayers";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private RandomLayersCore() {
	}

	public static void initialize() {
		LOGGER.info("Random Layers mod initialized! Each Y-level will have its own block type.");
		RandomLayersConfig.load();
		LOGGER.info("Environment-based blacklists and forced blocks system ready!");
	}
}
