package com.example.pingmod.client;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.Util;

public final class CoveredBlockCache {
    private static final long CACHE_LIFETIME_MS = 1_000L;
    private static final int MAX_ENTRIES = 65_536;
    private static final ConcurrentMap<Long, Entry> CACHE = new ConcurrentHashMap<>();

    private CoveredBlockCache() {
    }

    public static boolean isCovered(BlockAndTintGetter level, BlockPos pos) {
        long now = Util.getMillis();
        long key = pos.asLong();
        Entry cached = CACHE.get(key);
        if (cached != null && now - cached.checkedAt() < CACHE_LIFETIME_MS) {
            return cached.covered();
        }

        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        boolean covered = aboveState.isSolidRender(level, above);
        if (CACHE.size() >= MAX_ENTRIES) {
            CACHE.clear();
        }
        CACHE.put(key, new Entry(covered, now));
        return covered;
    }

    public static void clear() {
        CACHE.clear();
    }

    private record Entry(boolean covered, long checkedAt) {
    }
}
