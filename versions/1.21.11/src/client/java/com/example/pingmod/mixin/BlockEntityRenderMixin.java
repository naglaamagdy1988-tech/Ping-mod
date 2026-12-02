package com.example.pingmod.mixin;

import java.util.concurrent.atomic.AtomicBoolean;

import com.example.pingmod.PingMod;
import com.example.pingmod.client.BlockEntityOcclusionCheck;
import com.example.pingmod.client.VisibilityConfig;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderDispatcher.class)
abstract class BlockEntityRenderMixin {
    private static final AtomicBoolean WARNED_ABOUT_BLOCK_ENTITY_VISIBILITY_FAILURE = new AtomicBoolean();

    @Inject(method = "tryExtractRenderState", at = @At("HEAD"), cancellable = true)
    private void pingmod$hideCoveredBlockEntities(
        BlockEntity blockEntity,
        float tickProgress,
        ModelFeatureRenderer.CrumblingOverlay breakProgress,
        CallbackInfoReturnable<BlockEntityRenderState> cir
    ) {
        if (!VisibilityConfig.isBlockEntityCullingEnabled()) {
            return;
        }

        try {
            if (BlockEntityOcclusionCheck.isFullyOccluded(blockEntity)) {
                cir.setReturnValue(null);
            }
        } catch (RuntimeException exception) {
            if (WARNED_ABOUT_BLOCK_ENTITY_VISIBILITY_FAILURE.compareAndSet(false, true)) {
                PingMod.LOGGER.warn("Covered block-entity check failed; rendering block entities normally as a fallback.", exception);
            }
        }
    }
}

