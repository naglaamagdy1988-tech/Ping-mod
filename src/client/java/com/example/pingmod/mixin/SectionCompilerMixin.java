package com.example.pingmod.mixin;

import java.util.concurrent.atomic.AtomicBoolean;

import com.example.pingmod.PingMod;
import com.example.pingmod.client.CoveredBlockCheck;
import com.example.pingmod.client.VisibilityConfig;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SectionCompiler.class)
abstract class SectionCompilerMixin {
    private static final AtomicBoolean WARNED_ABOUT_VISIBILITY_FAILURE = new AtomicBoolean();

    @Inject(method = "compile", at = @At("HEAD"))
    private void pingmod$beginCompile(
        SectionPos sectionPos,
        RenderSectionRegion region,
        VertexSorting vertexSorting,
        SectionBufferBuilderPack builders,
        CallbackInfoReturnable<SectionCompiler.Results> cir
    ) {
        CoveredBlockCheck.beginCompile(region, sectionPos, VisibilityConfig.shouldFilterCoveredBlocks());
    }

    @Inject(method = "compile", at = @At("RETURN"))
    private void pingmod$endCompile(
        SectionPos sectionPos,
        RenderSectionRegion region,
        VertexSorting vertexSorting,
        SectionBufferBuilderPack builders,
        CallbackInfoReturnable<SectionCompiler.Results> cir
    ) {
        CoveredBlockCheck.endCompile();
    }

    @Redirect(
        method = "compile",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;getRenderShape()Lnet/minecraft/world/level/block/RenderShape;"
        ),
        require = 0
    )
    private RenderShape pingmod$avoidCoveredModelCollection(BlockState state) {
        RenderShape renderShape = state.getRenderShape();
        if (renderShape != RenderShape.MODEL || !VisibilityConfig.shouldFilterCoveredBlocks()) {
            return renderShape;
        }

        try {
            if (CoveredBlockCheck.isCurrentBlockCovered()) {
                return RenderShape.INVISIBLE;
            }
        } catch (RuntimeException exception) {
            if (WARNED_ABOUT_VISIBILITY_FAILURE.compareAndSet(false, true)) {
                PingMod.LOGGER.warn("Covered-block check failed; rendering blocks normally as a fallback.", exception);
            }
        }
        return renderShape;
    }

    @Redirect(
        method = "compile",
        at = @At(
            value = "INVOKE",
            target = "net/minecraft/client/renderer/chunk/RenderSectionRegion.getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
        )
    )
    private BlockState pingmod$reusePrefetchedBlockState(RenderSectionRegion region, BlockPos pos) {
        if (!VisibilityConfig.shouldFilterCoveredBlocks()) {
            return region.getBlockState(pos);
        }
        return CoveredBlockCheck.getCompileBlockState(region, pos);
    }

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
        if (VisibilityConfig.shouldFilterCoveredBlocks()) {
            try {
                if (CoveredBlockCheck.isFullyOccluded(level, pos)) {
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
