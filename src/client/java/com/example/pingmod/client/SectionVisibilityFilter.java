package com.example.pingmod.client;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;

/** Builds a reusable per-frame list so lower sections can be skipped without rebuilding chunk meshes. */
public final class SectionVisibilityFilter {
    private static final ThreadLocal<ObjectArrayList<SectionRenderDispatcher.RenderSection>> FILTERED_SECTIONS =
        ThreadLocal.withInitial(ObjectArrayList::new);

    private SectionVisibilityFilter() {
    }

    public static ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections(
        ObjectArrayList<SectionRenderDispatcher.RenderSection> sections
    ) {
        if (!VisibilityConfig.shouldFilterLowerSections()) {
            return sections;
        }

        ObjectArrayList<SectionRenderDispatcher.RenderSection> filtered = FILTERED_SECTIONS.get();
        filtered.clear();
        for (int i = 0; i < sections.size(); i++) {
            SectionRenderDispatcher.RenderSection section = sections.get(i);
            if (!VisibilityConfig.shouldHideSectionBelowPlayer(section.getRenderOrigin().getY())) {
                filtered.add(section);
            }
        }
        return filtered;
    }
}
