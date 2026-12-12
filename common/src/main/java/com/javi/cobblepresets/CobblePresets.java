package com.javi.cobblepresets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

/** Punto de entrada comun. Cada loader llama a {@link #init(Path)} con su carpeta config. */
public final class CobblePresets {
	public static final String MOD_ID = "sf_cobblepresets";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static Path configDir;

	private CobblePresets() {
	}

	public static void init(Path loaderConfigDir) {
		configDir = loaderConfigDir;
		LOGGER.info("CobblePresets cargado (config: {})", configDir);
	}

	public static Path configDir() {
		return configDir;
	}
}
