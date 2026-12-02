package com.example.pingmod.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CoveredBlocksScreen extends Screen {
    private final Screen parent;
    private int selectedSetting;
    private int panelX, panelY, panelWidth, panelHeight, leftWidth, rightX, rightWidth;
    private int buttonX, buttonWidth, firstY, rowHeight, rowGap, doneY;
    private boolean stacked;
    private boolean expanded;
    private float expandProgress;
    private Button headerButton;
    private final List<Button> settingButtons = new ArrayList<>();
    private Button doneButton;

    public CoveredBlocksScreen(Screen parent) {
        super(Component.translatable("options.pingmod.menuTitle"));
        this.parent = parent;
    }

    private void calculateLayout() {
        int margin = Math.max(6, Math.min(24, this.width / 30));
        int availableWidth = Math.max(1, this.width - margin * 2);
        int availableHeight = Math.max(1, this.height - margin * 2);
        stacked = availableWidth < 620;
        panelWidth = Math.min(700, availableWidth);
        panelHeight = Math.min(stacked ? 430 : 360, availableHeight);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        if (stacked) {
            leftWidth = panelWidth;
            rightX = panelX;
            rightWidth = panelWidth;
            buttonX = panelX + 12;
            buttonWidth = Math.max(1, panelWidth - 24);
            rowHeight = Math.max(20, Math.min(28, panelHeight / 15));
            rowGap = 5;
            firstY = panelY + 54;
            doneY = panelY + panelHeight - rowHeight - 14;
        } else {
            leftWidth = (panelWidth - 18) / 2;
            rightX = panelX + leftWidth + 18;
            rightWidth = panelWidth - leftWidth - 18;
            buttonX = panelX + 16;
            buttonWidth = Math.max(1, leftWidth - 32);
            rowHeight = Math.max(22, Math.min(30, panelHeight / 12));
            rowGap = 7;
            firstY = panelY + 96;
            doneY = panelY + panelHeight - rowHeight - 16;
        }
    }

    @Override
    protected void init() {
        calculateLayout();
        headerButton = Button.builder(Component.empty(), b -> expanded = !expanded)
            .bounds(buttonX, panelY + 42, buttonWidth, rowHeight + 8).build();
        headerButton.setAlpha(0.0F);
        addRenderableWidget(headerButton);

        settingButtons.clear();
        for (int i = 0; i < 5; i++) {
            final int index = i;
            Button control = Button.builder(label(index), b -> {
                selectedSetting = index;
                setValue(index, !getValue(index));
                b.setMessage(label(index));
            }).bounds(buttonX, firstY + i * (rowHeight + rowGap), buttonWidth, rowHeight).build();
            control.setAlpha(0.0F);
            control.active = false;
            settingButtons.add(control);
            addRenderableWidget(control);
        }
        doneButton = Button.builder(Component.translatable("gui.done"), b -> Minecraft.getInstance().gui.setScreen(this.parent))
            .bounds(buttonX, doneY, buttonWidth, rowHeight).build();
        doneButton.setAlpha(0.0F);
        addRenderableWidget(doneButton);
    }

    @Override
    public void tick() {
        super.tick();
        float target = expanded ? 1.0F : 0.0F;
        float difference = target - expandProgress;
        if (Math.abs(difference) < 0.025F) expandProgress = target;
        else expandProgress += difference * 0.28F;
    }

    private boolean getValue(int i) {
        return switch (i) {
            case 0 -> VisibilityConfig.isSectionRenderCacheEnabled();
            case 1 -> VisibilityConfig.isSixFaceBlockCheckEnabled();
            case 2 -> VisibilityConfig.isBlockEntityCullingEnabled();
            case 3 -> VisibilityConfig.isMobOcclusionEnabled();
            default -> ParticleCullingConfig.isEnabled();
        };
    }

    private void setValue(int i, boolean value) {
        switch (i) {
            case 0 -> VisibilityConfig.setSectionRenderCacheEnabled(value);
            case 1 -> VisibilityConfig.setSixFaceBlockCheckEnabled(value);
            case 2 -> VisibilityConfig.setBlockEntityCullingEnabled(value);
            case 3 -> VisibilityConfig.setMobOcclusionEnabled(value);
            default -> ParticleCullingConfig.setEnabled(value);
        }
    }

    private Component label(int i) {
        String key = switch (i) {
            case 0 -> "options.pingmod.sectionRenderCache";
            case 1 -> "options.pingmod.sixFaceBlockCheck";
            case 2 -> "options.pingmod.blockEntityCulling";
            case 3 -> "options.pingmod.mobOcclusion";
            default -> "options.pingmod.particleCulling";
        };
        return Component.translatable(key + (getValue(i) ? ".on" : ".off"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        calculateLayout();
        int headerY = panelY + 42;
        headerButton.setX(buttonX);
        headerButton.setY(headerY);
        headerButton.setWidth(buttonWidth);
        headerButton.setHeight(rowHeight + 8);

        for (int i = 0; i < settingButtons.size(); i++) {
            Button control = settingButtons.get(i);
            int targetY = firstY + i * (rowHeight + rowGap);
            int animatedY = headerY + rowHeight + 10
                + Math.round((targetY - (headerY + rowHeight + 10)) * expandProgress);
            control.setX(buttonX);
            control.setY(animatedY);
            control.setWidth(buttonWidth);
            control.setHeight(rowHeight);
            control.setMessage(label(i));
            control.active = expandProgress > 0.92F;
        }
        doneButton.setX(buttonX);
        doneButton.setY(doneY);
        doneButton.setWidth(buttonWidth);
        doneButton.setHeight(rowHeight);

        roundedPanel(graphics, panelX, panelY, leftWidth, panelHeight, 0xB8202020);
        if (!stacked) roundedPanel(graphics, rightX, panelY, rightWidth, panelHeight, 0xD0181818);
        else {
            int gap = 8;
            int top = panelHeight * 66 / 100;
            roundedPanel(graphics, panelX, panelY + top + gap, panelWidth, Math.max(1, panelHeight - top - gap), 0xD0181818);
        }
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, Component.literal("BLOCK RENDER FIX"),
            panelX + leftWidth / 2, panelY + 16, 0xFFFF6666);

        boolean headerHover = inside(mouseX, mouseY, buttonX, headerY, buttonWidth, rowHeight + 8);
        roundedPanel(graphics, buttonX, headerY, buttonWidth, rowHeight + 8,
            headerHover ? 0xFFFF5555 : 0xFFEA3030);
        graphics.centeredText(this.font, Component.literal("SETTINGS"),
            buttonX + buttonWidth / 2 - 8, headerY + (rowHeight + 8 - 8) / 2, 0xFFFFFFFF);
        drawArrow(graphics, buttonX + buttonWidth - 22, headerY + (rowHeight + 8) / 2,
            expandProgress, 0xFFFFFFFF);

        if (expandProgress > 0.015F) {
            for (int i = 0; i < 5; i++) {
                int targetY = firstY + i * (rowHeight + rowGap);
                int y = headerY + rowHeight + 10
                    + Math.round((targetY - (headerY + rowHeight + 10)) * expandProgress);
                int alpha = Math.min(255, Math.round(255 * expandProgress));
                int color = (alpha << 24) | 0x00EA3030;
                roundedPanel(graphics, buttonX, y, buttonWidth, rowHeight, color);
                Component text = label(i);
                graphics.centeredText(this.font, text, buttonX + buttonWidth / 2, y + (rowHeight - 8) / 2,
                    (alpha << 24) | 0x00FFFFFF);
            }
        }

        drawControl(graphics, buttonX, doneY, buttonWidth, rowHeight,
            Component.translatable("gui.done"), mouseX, mouseY, 5);

        int cx = rightX + rightWidth / 2;
        String[] headings = {"SECTION RENDER CACHE", "SIX-FACE BLOCK CHECK", "BLOCK ENTITY CULLING", "MOB OCCLUSION", "PARTICLE CULLING"};
        String[] bodies = {
            "Caches block states while a chunk section is compiled.",
            "Skips a block only when all six neighboring sides are covered by solid-rendering blocks.",
            "Independently controls whether covered block entities are skipped during rendering.",
            "Controls occlusion checks for mobs hidden behind solid blocks. Spectator safety rules remain active.",
            "Skips supported single-quad particles farther than 96 blocks. Particle simulation continues."
        };
        int textTop = panelY + (stacked ? panelHeight * 66 / 100 + 24 : panelHeight / 3);
        graphics.centeredText(this.font, Component.literal(expandProgress > 0.5F ? headings[selectedSetting] : "SETTINGS"),
            cx, textTop, 0xFFFFFFFF);
        int lineY = textTop + this.font.lineHeight + 12;
        String description = expandProgress > 0.5F ? bodies[selectedSetting] : "Press the arrow to show the available settings.";
        for (net.minecraft.util.FormattedCharSequence line : this.font.split(Component.literal(description), Math.max(1, rightWidth - 28))) {
            graphics.centeredText(this.font, line, cx, lineY, 0xFFE5E5E5);
            lineY += this.font.lineHeight + 4;
        }
    }

    private static void drawArrow(GuiGraphicsExtractor graphics, int centerX, int centerY, float progress, int color) {
        // The triangle morphs from a right-facing arrow to a down-facing arrow as the panel opens.
        int size = 5;
        if (progress < 0.5F) {
            graphics.fill(centerX - 2, centerY - size, centerX, centerY + size + 1, color);
            graphics.fill(centerX, centerY - size + 2, centerX + 3, centerY + size - 1, color);
            graphics.fill(centerX + 3, centerY - size + 4, centerX + 5, centerY + size - 3, color);
        } else {
            graphics.fill(centerX - size, centerY - 2, centerX + size + 1, centerY, color);
            graphics.fill(centerX - size + 2, centerY, centerX + size - 1, centerY + 3, color);
            graphics.fill(centerX - size + 4, centerY + 3, centerX + size - 3, centerY + 5, color);
        }
    }

    private void drawControl(GuiGraphicsExtractor graphics, int x, int y, int w, int h, Component text,
                             int mouseX, int mouseY, int index) {
        boolean hovered = inside(mouseX, mouseY, x, y, w, h);
        roundedPanel(graphics, x, y, w, h, hovered ? 0xFF383838 : 0xFF292929);
        graphics.centeredText(this.font, text, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void roundedPanel(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int color) {
        int radius = Math.min(9, Math.min(w / 2, h / 2));
        graphics.fill(x + radius, y, x + w - radius, y + h, color);
        graphics.fill(x, y + radius, x + w, y + h - radius, color);
        for (int row = 0; row < radius; row++) {
            double dy = radius - row - 0.5D;
            int inset = (int) Math.ceil(radius - Math.sqrt(radius * radius - dy * dy));
            graphics.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
            graphics.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, color);
        }
    }
}
