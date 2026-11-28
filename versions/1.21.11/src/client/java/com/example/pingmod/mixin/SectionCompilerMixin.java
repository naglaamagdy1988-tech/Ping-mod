package com.example.pingmod.mixin;

import java.util.concurrent.atomic.AtomicBoolean;

import com.example.pingmod.PingMod;
import com.example.pingmod.client.VisibilityConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.util.List;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockAndTintGetter;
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
        VisibilityConfig.beginCompile(region, sectionPos, VisibilityConfig.shouldFilterCoveredBlocks());
    }

    @Inject(method = "compile", at = @At("RETURN"))
    private void pingmod$endCompile(
        SectionPos sectionPos,
        RenderSectionRegion region,
        VertexSorting vertexSorting,
        SectionBufferBuilderPack builders,
        CallbackInfoReturnable<SectionCompiler.Results> cir
    ) {
        VisibilityConfig.endCompile();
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
            if (VisibilityConfig.isCurrentBlockCovered()) {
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
            target = "Lnet/minecraft/client/renderer/chunk/RenderSectionRegion;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
        )
    )
    private BlockState pingmod$reusePrefetchedBlockState(RenderSectionRegion region, BlockPos pos) {
        if (!VisibilityConfig.shouldFilterCoveredBlocks()) {
            return region.getBlockState(pos);
        }
        return VisibilityConfig.getCompileBlockState(region, pos);
    }

    @Redirect(
        method = "compile",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/block/BlockRenderDispatcher;renderBatched(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/BlockAndTintGetter;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLjava/util/List;)V"
        )
    )
    private void pingmod$skipCoveredBlocks(
        BlockRenderDispatcher renderer,
        BlockState state,
        BlockPos pos,
        BlockAndTintGetter level,
        PoseStack poseStack,
        VertexConsumer consumer,
        boolean cull,
        List<BlockModelPart> parts
    ) {
        if (VisibilityConfig.shouldFilterCoveredBlocks()) {
            try {
                if (VisibilityConfig.isFullyOccluded(level, pos)) {
                    return;
                }
            } catch (RuntimeException exception) {
                if (WARNED_ABOUT_VISIBILITY_FAILURE.compareAndSet(false, true)) {
                    PingMod.LOGGER.warn("Covered-block check failed; rendering blocks normally as a fallback.", exception);
                }
            }
        }

        renderer.renderBatched(state, pos, level, poseStack, consumer, cull, parts);
    }
}
