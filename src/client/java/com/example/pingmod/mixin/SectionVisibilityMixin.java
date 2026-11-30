package com.example.pingmod.mixin;

import com.example.pingmod.client.SectionVisibilityFilter;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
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
            value = "INVOKE",
            target = "Lit/unimi/dsi/fastutil/objects/ObjectArrayList;iterator()Lit/unimi/dsi/fastutil/objects/ObjectIterator;"
        )
    )
    private ObjectIterator<SectionRenderDispatcher.RenderSection> pingmod$skipLowerSections(
        ObjectArrayList<SectionRenderDispatcher.RenderSection> sections
    ) {
        return SectionVisibilityFilter.iterator(sections);
    }
}
