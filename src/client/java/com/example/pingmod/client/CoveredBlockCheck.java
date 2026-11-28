package com.example.pingmod.client;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public final class CoveredBlockCheck {
    private static final ThreadLocal<BlockPos.MutableBlockPos> ABOVE_POS =
        ThreadLocal.withInitial(BlockPos.MutableBlockPos::new);

    private CoveredBlockCheck() {
    }

    public static boolean isCovered(BlockAndTintGetter level, BlockPos pos) {
        BlockPos.MutableBlockPos above = ABOVE_POS.get();
        above.setWithOffset(pos, 0, 1, 0);
        BlockState aboveState = level.getBlockState(above);
        return aboveState.isSolidRender();
    }
}
