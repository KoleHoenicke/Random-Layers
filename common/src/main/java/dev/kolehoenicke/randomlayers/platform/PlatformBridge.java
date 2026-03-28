package dev.kolehoenicke.randomlayers.platform;

import java.nio.file.Path;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class PlatformBridge {
	private static Supplier<Path> configDirSupplier = () -> Path.of("config");
	private static Predicate<String> modLoadedPredicate = modId -> false;

	private PlatformBridge() {
	}

	public static synchronized void bootstrap(
		Supplier<Path> configDirResolver,
		Predicate<String> modLoadedResolver
	) {
		configDirSupplier = configDirResolver;
		modLoadedPredicate = modLoadedResolver;
	}

	public static Path getConfigDir() {
		return configDirSupplier.get();
	}

	public static boolean isModLoaded(String modId) {
		return modLoadedPredicate.test(modId);
	}
}
