package com.example.pingmod.client;

import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public final class CoveredBlockCache {
    private static final long CACHE_LIFETIME_NANOS = 1_000_000_000L;
    private static final int MAX_ENTRIES = 65_536;
    private static final ConcurrentMap<Long, Entry> CACHE = new ConcurrentHashMap<>();

    private CoveredBlockCache() {
    }

    public static boolean isCovered(BlockAndTintGetter level, BlockPos pos) {
        long now = System.nanoTime();
        long key = pos.asLong();
        Entry cached = CACHE.get(key);
        if (cached != null && now - cached.checkedAtNanos() < CACHE_LIFETIME_NANOS) {
            return cached.covered();
        }

        if (cached != null) {
            CACHE.remove(key, cached);
        }

        BlockState aboveState = level.getBlockState(pos.above());
        boolean covered = aboveState.isSolidRender();
        if (CACHE.size() >= MAX_ENTRIES) {
            evictOneEntry();
        }
        CACHE.put(key, new Entry(covered, now));
        return covered;
    }

    private static void evictOneEntry() {
        Iterator<Long> iterator = CACHE.keySet().iterator();
        if (iterator.hasNext()) {
            CACHE.remove(iterator.next());
        }
    }

    public static void clear() {
        CACHE.clear();
    }

    private record Entry(boolean covered, long checkedAtNanos) {
    }
}
