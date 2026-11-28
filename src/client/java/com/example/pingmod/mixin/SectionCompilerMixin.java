package com.example.pingmod.mixin;

import java.util.concurrent.atomic.AtomicBoolean;

import com.example.pingmod.PingMod;
import com.example.pingmod.client.CoveredBlockCache;
import com.example.pingmod.client.VisibilityConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SectionCompiler.class)
abstract class SectionCompilerMixin {
    private static final AtomicBoolean WARNED_ABOUT_VISIBILITY_FAILURE = new AtomicBoolean();

    @Redirect(
        method = "compile",
        at = @At(
            value = "INVOKE",
            target = "net/minecraft/client/renderer/block/ModelBlockRenderer.tesselateBlock(Lnet/minecraft/client/renderer/block/BlockQuadOutput;FFFLnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;J)V"
        ),
        require = 0
    )
    private void pingmod$skipCoveredBlocks(
        ModelBlockRenderer renderer,
        BlockQuadOutput output,
        float x,
        float y,
        float z,
        BlockAndTintGetter level,
        BlockPos pos,
        BlockState state,
        BlockStateModel model,
        long seed
    ) {
        var player = Minecraft.getInstance().player;
        if (VisibilityConfig.isEnabled() && player != null && !player.isSpectator()) {
            try {
                if (CoveredBlockCache.isCovered(level, pos)) {
                    return;
                }
            } catch (RuntimeException exception) {
                if (WARNED_ABOUT_VISIBILITY_FAILURE.compareAndSet(false, true)) {
                    PingMod.LOGGER.warn("Covered-block check failed; rendering blocks normally as a fallback.", exception);
                }
            }
        }

        renderer.tesselateBlock(output, x, y, z, level, pos, state, model, seed);
    }
}
