package dev.patpatpolymer;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Server-side settings, loaded at startup and on command. */
public final class PatSettings {
    public static int holdTimeout = 5;
    public static int firstBeat = 5;
    public static int beatInterval = 5;
    public static int shrinkCycle = 3;
    public static int frameStep = 2;
    public static float handInset = 0.5f;
    public static float handMultiplier = 1.15f;
    public static float minHandSize = 1.1f;
    public static float maxHandSize = 3.0f;
    public static double maxShrink = 0.3;

    private PatSettings() {}

    public static boolean load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("patpatpolymer.properties");
        Properties properties = new Properties();
        try {
            if (Files.notExists(path)) {
                properties.setProperty("holdTimeoutTicks", "5");
                properties.setProperty("firstBeatTicks", "5");
                properties.setProperty("beatIntervalTicks", "5");
                properties.setProperty("shrinkCycleTicks", "3");
                properties.setProperty("frameStep", "2");
                properties.setProperty("handInset", "0.5");
                properties.setProperty("handMultiplier", "1.15");
                properties.setProperty("minHandSize", "1.1");
                properties.setProperty("maxHandSize", "3.0");
                properties.setProperty("maxShrink", "0.3");
                try (var writer = Files.newBufferedWriter(path)) {
                    properties.store(writer, "PatPat Polymer server settings");
                }
            } else {
                try (var reader = Files.newBufferedReader(path)) {
                    properties.load(reader);
                }
            }
            holdTimeout = integer(properties, "holdTimeoutTicks", 5, 1, 200);
            firstBeat = integer(properties, "firstBeatTicks", 5, 1, 100);
            beatInterval = integer(properties, "beatIntervalTicks", 5, 1, 100);
            shrinkCycle = integer(properties, "shrinkCycleTicks", 3, 2, 100);
            frameStep = integer(properties, "frameStep", 2, 1, PatPolymerMod.FRAMES);
            handInset = (float) number(properties, "handInset", 0.5, -2, 3);
            handMultiplier = (float) number(properties, "handMultiplier", 1.15, 0.1, 4);
            minHandSize = (float) number(properties, "minHandSize", 1.1, 0.1, 10);
            maxHandSize = (float) number(properties, "maxHandSize", Math.max(3, minHandSize), minHandSize, 10);
            maxShrink = number(properties, "maxShrink", 0.3, 0, 0.75);
            return true;
        } catch (IOException | IllegalArgumentException e) {
            PatPolymerMod.LOGGER.warn("Could not read or create {}", path, e);
            return false;
        }
    }

    private static int integer(Properties properties, String key, int fallback, int min, int max) {
        try {
            return Math.clamp(Integer.parseInt(properties.getProperty(key)), min, max);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static double number(Properties properties, String key, double fallback, double min, double max) {
        try {
            double value = Double.parseDouble(properties.getProperty(key));
            return Double.isFinite(value) ? Math.clamp(value, min, max) : fallback;
        } catch (NullPointerException | NumberFormatException e) {
            return fallback;
        }
    }
}
