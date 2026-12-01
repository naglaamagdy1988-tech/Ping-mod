package com.example.pingmod.mixin;

import com.example.pingmod.client.ParticleCullingConfig;
import net.minecraft.client.particle.SingleQuadParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SingleQuadParticle.class)
abstract class ParticleCullingMixin {
    @Inject(method = "extract", at = @At("HEAD"), cancellable = true)
    private void pingmod$cullDistantParticles(CallbackInfo ci) {
        if (ParticleCullingConfig.shouldCull((SingleQuadParticle) (Object) this)) {
            ci.cancel();
        }
    }
}
