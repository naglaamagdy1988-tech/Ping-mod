package com.example.pingmod.client;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.state.BlockState;

public final class CoveredBlockCheck {
    private static final ThreadLocal<BlockPos.MutableBlockPos> NEIGHBOR_POS =
        ThreadLocal.withInitial(BlockPos.MutableBlockPos::new);
    private static final ThreadLocal<CompileCache> COMPILE_CACHE =
        ThreadLocal.withInitial(CompileCache::new);

    private CoveredBlockCheck() {
    }

    public static void beginCompile(RenderSectionRegion region, SectionPos sectionPos, boolean enabled) {
        COMPILE_CACHE.get().begin(region, sectionPos, enabled);
    }

    public static void endCompile() {
        COMPILE_CACHE.get().end();
    }

    public static BlockState getCompileBlockState(RenderSectionRegion region, BlockPos pos) {
        CompileCache cache = COMPILE_CACHE.get();
        if (cache.active) {
            cache.currentPos.set(pos.getX(), pos.getY(), pos.getZ());
            cache.hasCurrentPos = true;
            cache.visibilityCheckDone = false;
        }
        if (cache.active && cache.region == region && cache.contains(pos)) {
            int index = cache.index(pos);
            if (cache.generations[index] == cache.generation) {
                cache.generations[index] = 0;
                BlockState prefetched = cache.states[index];
                cache.states[index] = null;
                return prefetched;
            }
        }

        return region.getBlockState(pos);
    }

    public static boolean isCurrentBlockCovered() {
        CompileCache cache = COMPILE_CACHE.get();
        return cache.active && cache.hasCurrentPos && cache.region != null && isFullyOccluded(cache.region, cache.currentPos);
    }

    public static boolean isFullyOccluded(BlockAndTintGetter level, BlockPos pos) {
        CompileCache cache = COMPILE_CACHE.get();
        boolean isCurrentCompileBlock = cache.active
            && cache.region == level
            && cache.hasCurrentPos
            && cache.currentPos.equals(pos);
        if (isCurrentCompileBlock && cache.visibilityCheckDone) {
            return cache.currentBlockFullyOccluded;
        }

        boolean fullyOccluded = checkFullyOccluded(level, pos, cache);
        if (isCurrentCompileBlock) {
            cache.currentBlockFullyOccluded = fullyOccluded;
            cache.visibilityCheckDone = true;
        }
        return fullyOccluded;
    }

    private static boolean checkFullyOccluded(BlockAndTintGetter level, BlockPos pos, CompileCache cache) {
        BlockPos.MutableBlockPos neighbor = NEIGHBOR_POS.get();

        neighbor.setWithOffset(pos, 0, 1, 0);
        BlockState aboveState = getNeighborState(level, neighbor, cache);
        if (!aboveState.isSolidRender()) {
            return false;
        }

        neighbor.setWithOffset(pos, 1, 0, 0);
        if (!getNeighborState(level, neighbor, cache).isSolidRender()) {
            return false;
        }
        neighbor.setWithOffset(pos, -1, 0, 0);
        if (!getNeighborState(level, neighbor, cache).isSolidRender()) {
            return false;
        }
        neighbor.setWithOffset(pos, 0, 0, 1);
        if (!getNeighborState(level, neighbor, cache).isSolidRender()) {
            return false;
        }
        neighbor.setWithOffset(pos, 0, 0, -1);
        if (!getNeighborState(level, neighbor, cache).isSolidRender()) {
            return false;
        }
        neighbor.setWithOffset(pos, 0, -1, 0);
        return getNeighborState(level, neighbor, cache).isSolidRender();
    }

    private static BlockState getNeighborState(BlockAndTintGetter level, BlockPos pos, CompileCache cache) {
        if (cache.active && cache.region == level && cache.contains(pos)) {
            int index = cache.index(pos);
            if (cache.generations[index] == cache.generation) {
                return cache.states[index];
            }
            BlockState state = level.getBlockState(pos);
            cache.states[index] = state;
            cache.generations[index] = cache.generation;
            return state;
        }
        return level.getBlockState(pos);
    }

    private static final class CompileCache {
        private final BlockState[] states = new BlockState[4096];
        private final int[] generations = new int[4096];
        private RenderSectionRegion region;
        private int minX;
        private int minY;
        private int minZ;
        private int generation;
        private boolean active;
        private final BlockPos.MutableBlockPos currentPos = new BlockPos.MutableBlockPos();
        private boolean hasCurrentPos;
        private boolean visibilityCheckDone;
        private boolean currentBlockFullyOccluded;

        private void begin(RenderSectionRegion region, SectionPos sectionPos, boolean enabled) {
            this.region = region;
            this.active = enabled;
            this.hasCurrentPos = false;
            this.visibilityCheckDone = false;
            if (!enabled) {
                return;
            }

            BlockPos origin = sectionPos.origin();
            this.minX = origin.getX();
            this.minY = origin.getY();
            this.minZ = origin.getZ();
            if (++this.generation == 0) {
                java.util.Arrays.fill(this.generations, 0);
                this.generation = 1;
            }
        }

        private void end() {
            this.active = false;
            this.hasCurrentPos = false;
            this.region = null;
        }

        private boolean contains(BlockPos pos) {
            int x = pos.getX() - this.minX;
            int y = pos.getY() - this.minY;
            int z = pos.getZ() - this.minZ;
            return (x | y | z) >= 0 && x < 16 && y < 16 && z < 16;
        }

        private int index(BlockPos pos) {
            int x = pos.getX() - this.minX;
            int y = pos.getY() - this.minY;
            int z = pos.getZ() - this.minZ;
            return (y << 8) | (z << 4) | x;
        }
    }
}
