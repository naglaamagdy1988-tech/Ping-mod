package com.example.pingmod.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.minecraft.client.Minecraft;

/**
 * Conservatively reduces client chunk demand when Java heap pressure is high.
 * This cannot resize the JVM heap; it manages the render-distance demand instead.
 */
public final class AdaptiveMemoryManager {
    private static final int MIN_RENDER_DISTANCE = 6;
    private static final int REDUCE_BY = 2;
    private static final int SAMPLE_INTERVAL_TICKS = 200; // 10 seconds at 20 TPS
    private static final int ADJUSTMENT_COOLDOWN_TICKS = 200;
    private static final int DEFAULT_HIGH_PRESSURE_PERCENT = 85;
    private static final int DEFAULT_LOW_PRESSURE_PERCENT = 65;

    private static boolean initialized;
    private static boolean enabled = true;
    private static int highPressurePercent = DEFAULT_HIGH_PRESSURE_PERCENT;
    private static int lowPressurePercent = DEFAULT_LOW_PRESSURE_PERCENT;
    private static int preferredRenderDistance;
    private static int lastAppliedRenderDistance;
    private static int ticksUntilSample;
    private static int cooldownTicks;
    private static Path configPath;

    private AdaptiveMemoryManager() {
    }

    public static void load(Minecraft client) {
        configPath = client.gameDirectory.toPath().resolve("config").resolve("pingmod-memory.properties");
        if (!Files.exists(configPath)) {
            save();
            return;
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(configPath)) {
            properties.load(input);
            enabled = Boolean.parseBoolean(properties.getProperty("adaptive-render-distance", "true"));
            highPressurePercent = clamp(parseInt(properties, "high-heap-percent", DEFAULT_HIGH_PRESSURE_PERCENT), 50, 95);
            lowPressurePercent = clamp(parseInt(properties, "low-heap-percent", DEFAULT_LOW_PRESSURE_PERCENT), 30, highPressurePercent - 5);
        } catch (IOException | IllegalArgumentException exception) {
            enabled = true;
            highPressurePercent = DEFAULT_HIGH_PRESSURE_PERCENT;
            lowPressurePercent = DEFAULT_LOW_PRESSURE_PERCENT;
        }
        save();
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static int getHighPressurePercent() {
        return highPressurePercent;
    }

    public static int getLowPressurePercent() {
        return lowPressurePercent;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        if (!enabled) {
            restoreAndReset(Minecraft.getInstance());
        }
        save();
    }

    public static void setHighPressurePercent(int value) {
        highPressurePercent = clamp(value, 50, 95);
        if (lowPressurePercent >= highPressurePercent) {
            lowPressurePercent = Math.max(30, highPressurePercent - 5);
        }
        save();
    }

    public static void setLowPressurePercent(int value) {
        lowPressurePercent = clamp(value, 30, highPressurePercent - 5);
        save();
    }

    public static void tick(Minecraft client) {
        if (!enabled || client.player == null || client.level == null) {
            restoreAndReset(client);
            return;
        }

        int currentDistance = client.options.renderDistance().get();
        if (!initialized) {
            preferredRenderDistance = currentDistance;
            lastAppliedRenderDistance = currentDistance;
            initialized = true;
        } else if (currentDistance != lastAppliedRenderDistance) {
            // Respect manual changes made by the player while the manager is active.
            preferredRenderDistance = currentDistance;
            lastAppliedRenderDistance = currentDistance;
        }

        if (cooldownTicks > 0) {
            cooldownTicks--;
        }
        if (++ticksUntilSample < SAMPLE_INTERVAL_TICKS || cooldownTicks > 0) {
            return;
        }
        ticksUntilSample = 0;

        Runtime runtime = Runtime.getRuntime();
        long maxHeap = runtime.maxMemory();
        if (maxHeap <= 0L) {
            return;
        }
        long usedHeap = runtime.totalMemory() - runtime.freeMemory();
        long usagePercent = usedHeap * 100L / maxHeap;

        if (usagePercent >= highPressurePercent && currentDistance > MIN_RENDER_DISTANCE) {
            int reducedDistance = Math.max(MIN_RENDER_DISTANCE, currentDistance - REDUCE_BY);
            client.options.renderDistance().set(reducedDistance);
            lastAppliedRenderDistance = reducedDistance;
            cooldownTicks = ADJUSTMENT_COOLDOWN_TICKS;
        } else if (usagePercent <= lowPressurePercent && currentDistance < preferredRenderDistance) {
            int restoredDistance = Math.min(preferredRenderDistance, currentDistance + 1);
            client.options.renderDistance().set(restoredDistance);
            lastAppliedRenderDistance = restoredDistance;
            cooldownTicks = ADJUSTMENT_COOLDOWN_TICKS;
        }
    }

    private static int parseInt(Properties properties, String key, int fallback) {
        try {
            return Integer.parseInt(properties.getProperty(key, Integer.toString(fallback)).trim());
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static void restoreAndReset(Minecraft client) {
        if (initialized && client.options.renderDistance().get() == lastAppliedRenderDistance) {
            client.options.renderDistance().set(preferredRenderDistance);
        }
        initialized = false;
        ticksUntilSample = 0;
        cooldownTicks = 0;
    }

    private static void save() {
        if (configPath == null) {
            return;
        }
        Properties properties = new Properties();
        properties.setProperty("adaptive-render-distance", Boolean.toString(enabled));
        properties.setProperty("high-heap-percent", Integer.toString(highPressurePercent));
        properties.setProperty("low-heap-percent", Integer.toString(lowPressurePercent));
        try {
            Files.createDirectories(configPath.getParent());
            try (OutputStream output = Files.newOutputStream(configPath)) {
                properties.store(output, "Ping Mod adaptive memory settings");
            }
        } catch (IOException ignored) {
            // Settings remain active for this session if the file cannot be written.
        }
    }
}
