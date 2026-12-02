package com.example.pingmod.client;

import net.minecraft.client.Minecraft;

/**
 * Reduces the number of loaded/rendered chunks when the Java heap is under
 * sustained pressure, then restores the user's preferred distance gradually.
 *
 * The mod cannot resize the JVM heap after startup; this manages one of the
 * largest controllable sources of client-side world memory instead.
 */
public final class AdaptiveMemoryManager {
    private static final int MIN_RENDER_DISTANCE = 6;
    private static final int REDUCE_BY = 2;
    private static final int SAMPLE_INTERVAL_TICKS = 100;
    private static final int ADJUSTMENT_COOLDOWN_TICKS = 200;
    private static final long HIGH_PRESSURE_PERCENT = 85;
    private static final long LOW_PRESSURE_PERCENT = 65;

    private static boolean initialized;
    private static int preferredRenderDistance;
    private static int lastAppliedRenderDistance;
    private static int ticksUntilSample;
    private static int cooldownTicks;

    private AdaptiveMemoryManager() {
    }

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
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

        if (usagePercent >= HIGH_PRESSURE_PERCENT && currentDistance > MIN_RENDER_DISTANCE) {
            int reducedDistance = Math.max(MIN_RENDER_DISTANCE, currentDistance - REDUCE_BY);
            client.options.renderDistance().set(reducedDistance);
            lastAppliedRenderDistance = reducedDistance;
            cooldownTicks = ADJUSTMENT_COOLDOWN_TICKS;
        } else if (usagePercent <= LOW_PRESSURE_PERCENT && currentDistance < preferredRenderDistance) {
            int restoredDistance = Math.min(preferredRenderDistance, currentDistance + 1);
            client.options.renderDistance().set(restoredDistance);
            lastAppliedRenderDistance = restoredDistance;
            cooldownTicks = ADJUSTMENT_COOLDOWN_TICKS;
        }
    }

    private static void restoreAndReset(Minecraft client) {
        if (initialized && client.options.renderDistance().get() == lastAppliedRenderDistance) {
            client.options.renderDistance().set(preferredRenderDistance);
        }
        initialized = false;
        ticksUntilSample = 0;
        cooldownTicks = 0;
    }
}
