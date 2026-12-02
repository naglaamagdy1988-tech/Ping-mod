package com.example.pingmod.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.minecraft.client.Minecraft;

/** User-configurable adaptive render-distance response to heap pressure. */
public final class AdaptiveMemoryConfig {
    private static final String ENABLED = "adaptive-render-distance";
    private static final String HIGH = "high-heap-percent";
    private static final String LOW = "low-heap-percent";
    private static final int SAMPLE_INTERVAL_TICKS = 200; // 10 seconds at 20 TPS

    private static boolean enabled = true;
    private static int highPressurePercent = 85;
    private static int lowPressurePercent = 65;
    private static Path path;

    private AdaptiveMemoryConfig() {}

    public static void load(Minecraft client) {
        path = client.gameDirectory.toPath().resolve("config").resolve("pingmod-memory.properties");
        if (!Files.exists(path)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            p.load(in);
            enabled = Boolean.parseBoolean(p.getProperty(ENABLED, "true"));
            highPressurePercent = clamp(parse(p.getProperty(HIGH), 85), 70, 95);
            lowPressurePercent = clamp(parse(p.getProperty(LOW), 65), 40, highPressurePercent - 5);
        } catch (IOException | IllegalArgumentException ignored) {
            enabled = true;
            highPressurePercent = 85;
            lowPressurePercent = 65;
        }
    }

    private static int parse(String value, int fallback) {
        try { return Integer.parseInt(value); } catch (NumberFormatException ignored) { return fallback; }
    }
    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }

    public static boolean isEnabled() { return enabled; }
    public static int highPressurePercent() { return highPressurePercent; }
    public static int lowPressurePercent() { return lowPressurePercent; }
    public static int sampleIntervalTicks() { return SAMPLE_INTERVAL_TICKS; }

    public static void toggleEnabled() { enabled = !enabled; save(); }
    public static void cycleHighPressure() {
        highPressurePercent = highPressurePercent >= 95 ? 70 : highPressurePercent + 5;
        if (lowPressurePercent >= highPressurePercent) lowPressurePercent = highPressurePercent - 5;
        save();
    }
    public static void cycleLowPressure() {
        lowPressurePercent = lowPressurePercent >= highPressurePercent - 5 ? 40 : lowPressurePercent + 5;
        save();
    }

    private static void save() {
        if (path == null) return;
        Properties p = new Properties();
        p.setProperty(ENABLED, Boolean.toString(enabled));
        p.setProperty(HIGH, Integer.toString(highPressurePercent));
        p.setProperty(LOW, Integer.toString(lowPressurePercent));
        try {
            Files.createDirectories(path.getParent());
            try (OutputStream out = Files.newOutputStream(path)) {
                p.store(out, "Ping Mod adaptive memory settings");
            }
        } catch (IOException ignored) {
            // Keep the selected values active for this session if saving fails.
        }
    }
}
