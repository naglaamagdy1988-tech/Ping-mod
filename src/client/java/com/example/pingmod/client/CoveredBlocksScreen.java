package com.example.pingmod.client;

import net.minecraft.client.Minecraft;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class CoveredBlocksScreen extends Screen {
    private final Screen parent;
    private int selectedSetting;
    private int panelX, panelY, panelWidth, panelHeight, leftWidth, rightX, rightWidth;
    private int buttonX, buttonWidth, firstY, rowHeight, rowGap, doneY;
    private boolean stacked;
    private final List<Button> settingButtons = new ArrayList<>();
    private Button doneButton;

    public CoveredBlocksScreen(Screen parent) {
        super(Component.translatable("options.pingmod.menuTitle"));
        this.parent = parent;
    }

    private void calculateLayout() {
        int margin = Math.max(6, Math.min(24, this.width / 30));
        int aw = Math.max(1, this.width - margin * 2);
        int ah = Math.max(1, this.height - margin * 2);
        stacked = aw < 620;
        panelWidth = Math.min(700, aw);
        panelHeight = Math.min(stacked ? 430 : 360, ah);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        if (stacked) {
            leftWidth = panelWidth;
            rightX = panelX;
            rightWidth = panelWidth;
            int gap = Math.max(5, Math.min(12, panelHeight / 35));
            int controlsHeight = Math.max(1, (panelHeight - gap) * 72 / 100);
            rowGap = Math.max(2, Math.min(7, controlsHeight / 35));
            rowHeight = Math.max(16, Math.min(28, (controlsHeight - 38 - rowGap * 5) / 6));
            buttonX = panelX + 10;
            buttonWidth = Math.max(1, panelWidth - 20);
            firstY = panelY + 27;
            doneY = firstY + 5 * (rowHeight + rowGap) + 5;
        } else {
            leftWidth = (panelWidth - 18) / 2;
            rightX = panelX + leftWidth + 18;
            rightWidth = panelWidth - leftWidth - 18;
            buttonX = panelX + 16;
            buttonWidth = Math.max(1, leftWidth - 32);
            rowGap = 8;
            rowHeight = Math.max(22, Math.min(30, panelHeight / 12));
            firstY = panelY + 56;
            doneY = panelY + panelHeight - 42;
        }
    }

    @Override
    protected void init() {
        calculateLayout();
        for (int i = 0; i < settingButtons.size(); i++) {
            Button control = settingButtons.get(i);
            control.setX(buttonX);
            control.setY(firstY + i * (rowHeight + rowGap));
            control.setWidth(buttonWidth);
            control.setHeight(rowHeight);
            control.setMessage(label(i));
        }
        if (doneButton != null) {
            doneButton.setX(buttonX);
            doneButton.setY(doneY);
            doneButton.setWidth(buttonWidth);
            doneButton.setHeight(rowHeight);
        }
        settingButtons.clear();
        for (int i = 0; i < 5; i++) {
            final int index = i;
            Button control = Button.builder(label(index), b -> {
                selectedSetting = index;
                setValue(index, !getValue(index));
                b.setMessage(label(index));
            }).bounds(buttonX, firstY + i * (rowHeight + rowGap), buttonWidth, rowHeight).build();
            control.setAlpha(0.0F);
            settingButtons.add(control);
            addRenderableWidget(control);
        }
        doneButton = Button.builder(Component.translatable("gui.done"),
            b -> Minecraft.getInstance().gui.setScreen(this.parent))
            .bounds(buttonX, doneY, buttonWidth, rowHeight).build();
        doneButton.setAlpha(0.0F);
        addRenderableWidget(doneButton);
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
        roundedPanel(graphics, panelX, panelY, leftWidth, panelHeight, 0xB8202020);
        if (!stacked) roundedPanel(graphics, rightX, panelY, rightWidth, panelHeight, 0xD0181818);
        else {
            int gap = Math.max(5, Math.min(12, panelHeight / 35));
            int top = Math.max(1, (panelHeight - gap) * 72 / 100);
            roundedPanel(graphics, panelX, panelY + top + gap, panelWidth, panelHeight - top - gap, 0xD0181818);
        }
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, Component.literal("BLOCK RENDER FIX"),
            panelX + leftWidth / 2, panelY + 14, 0xFFFF5555);
        for (int i = 0; i < 5; i++) {
            int y = firstY + i * (rowHeight + rowGap);
            drawControl(graphics, buttonX, y, buttonWidth, rowHeight, label(i), mouseX, mouseY, i);
        }
        drawControl(graphics, buttonX, doneY, buttonWidth, rowHeight,
            Component.translatable("gui.done"), mouseX, mouseY, 5);
        int cx = rightX + rightWidth / 2;
        String[] headings = {"SECTION RENDER CACHE", "SIX-FACE BLOCK CHECK", "BLOCK ENTITY CULLING", "MOB OCCLUSION", "PARTICLE CULLING"};
        String[] bodies = {
            "Caches block states while a chunk section is compiled. Disable this if you want to turn off the section cache.",
            "Skips a block only when all six neighboring sides are covered by solid-rendering blocks.",
            "Independently controls whether covered block entities are skipped during rendering.",
            "Independently controls occlusion checks for mobs hidden behind solid blocks. Spectator safety rules remain active.",
            "Skips rendering supported single-quad particles farther than 96 blocks. Particle simulation continues."
        };
        int textTop = panelY + (stacked ? panelHeight * 72 / 100 + 18 : panelHeight / 3);
        graphics.centeredText(this.font, Component.literal(headings[selectedSetting]), cx, textTop, 0xFFFFFFFF);
        int wrapWidth = Math.max(1, rightWidth - 24);
        int lineY = textTop + this.font.lineHeight + 12;
        for (net.minecraft.util.FormattedCharSequence line : this.font.split(Component.literal(bodies[selectedSetting]), wrapWidth)) {
            graphics.centeredText(this.font, line, cx, lineY, 0xFFE5E5E5);
            lineY += this.font.lineHeight + 4;
        }
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void drawControl(GuiGraphicsExtractor graphics, int x, int y, int w, int h, Component text,
                             int mouseX, int mouseY, int index) {
        boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        int color = index == 5 ? (hovered ? 0xFF383838 : 0xFF292929)
            : (hovered ? 0xFFFF6666 : 0xFFDB2525);
        roundedPanel(graphics, x, y, w, h, color);
        graphics.centeredText(this.font, text, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    private static void roundedPanel(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int color) {
        int radius = Math.min(6, Math.min(w / 2, h / 2));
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