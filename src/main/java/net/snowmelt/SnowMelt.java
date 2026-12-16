package net.snowmelt;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SnowMelt implements ModInitializer {
	private static final Logger LOGGER = LoggerFactory.getLogger("snow-real-magic-mixins");
	private static final String KEY = "daytimeMeltMultiplier";
	private static final float DEFAULT = 2.0f;

	/**
	 * How much faster snow melts in clear daylight. 1 = Snow! Real Magic! Default
	 * value used.
	 */
	public static float daytimeMeltMultiplier = DEFAULT;

	@Override
	public void onInitialize() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("snow-real-magic-mixins.properties");
		try {
			if (Files.notExists(file)) {
				Files.writeString(file, """
						# How much faster snow melts in clear daylight under open sky. 1 = normal speed.
						# 0 to 8 (8 is the maximum). Restart the server after changing it.
						%s=%s
						""".formatted(KEY, DEFAULT));
			}
			Properties properties = new Properties();
			try (var reader = Files.newBufferedReader(file)) {
				properties.load(reader);
			}
			float value = Float.parseFloat(properties.getProperty(KEY, String.valueOf(DEFAULT)).trim());
			if (!Float.isFinite(value)) {
				throw new NumberFormatException("not a finite number: " + value);
			}
			daytimeMeltMultiplier = Math.clamp(value, 0.0f, 8.0f);
		} catch (IOException | IllegalArgumentException e) {
			LOGGER.warn("Could not read {}, using {}", file, DEFAULT, e);
		}
		LOGGER.info("Daytime snow melt multiplier: {}", daytimeMeltMultiplier);
	}
}
