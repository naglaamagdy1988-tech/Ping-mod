package com.example.pingmod.mixin;

import com.example.pingmod.client.SectionVisibilityFilter;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LevelRenderer.class)
abstract class SectionVisibilityMixin {
    @Redirect(
        method = "extractSectionDrawGroups",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;visibleSections:Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"
        )
    )
    private ObjectArrayList<SectionRenderDispatcher.RenderSection> pingmod$skipLowerSections(
        LevelRenderer renderer
    ) {
        return SectionVisibilityFilter.visibleSections(renderer.visibleSections());
    }
}
