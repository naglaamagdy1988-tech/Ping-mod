package com.example.pingmod.mixin;

import com.example.pingmod.client.SectionVisibilityFilter;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LevelRenderer.class)
abstract class SectionVisibilityMixin {
    @Redirect(
        method = "prepareChunkRenders",
        at = @At(
            value = "INVOKE",
            target = "Lit/unimi/dsi/fastutil/objects/ObjectArrayList;listIterator(I)Lit/unimi/dsi/fastutil/objects/ObjectListIterator;"
        )
    )
    private ObjectListIterator<SectionRenderDispatcher.RenderSection> pingmod$skipLowerSections(
        ObjectArrayList<SectionRenderDispatcher.RenderSection> sections,
        int startIndex
    ) {
        return SectionVisibilityFilter.listIterator(sections, startIndex);
    }
}
