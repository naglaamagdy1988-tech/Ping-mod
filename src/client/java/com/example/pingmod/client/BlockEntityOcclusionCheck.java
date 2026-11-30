package com.example.pingmod.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;

public final class BlockEntityOcclusionCheck {
    private static final ThreadLocal<BlockPos.MutableBlockPos> NEIGHBOR_POS =
        ThreadLocal.withInitial(BlockPos.MutableBlockPos::new);

    private BlockEntityOcclusionCheck() {
    }

    public static boolean isFullyOccluded(BlockEntity blockEntity) {
        Level level = blockEntity.getLevel();
        BlockPos pos = blockEntity.getBlockPos();
        if (level == null || pos == null) {
            return false;
        }

        BlockPos.MutableBlockPos neighbor = NEIGHBOR_POS.get();
        neighbor.setWithOffset(pos, 0, 1, 0);
        if (!level.getBlockState(neighbor).isSolidRender()) {
            return false;
        }
        neighbor.setWithOffset(pos, 1, 0, 0);
        if (!level.getBlockState(neighbor).isSolidRender()) {
            return false;
        }
        neighbor.setWithOffset(pos, -1, 0, 0);
        if (!level.getBlockState(neighbor).isSolidRender()) {
            return false;
        }
        neighbor.setWithOffset(pos, 0, 0, 1);
        if (!level.getBlockState(neighbor).isSolidRender()) {
            return false;
        }
        neighbor.setWithOffset(pos, 0, 0, -1);
        if (!level.getBlockState(neighbor).isSolidRender()) {
            return false;
        }
        neighbor.setWithOffset(pos, 0, -1, 0);
        return level.getBlockState(neighbor).isSolidRender();
    }
}

