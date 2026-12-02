package com.example.pingmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CoveredBlocksScreen extends Screen {
    private final Screen parent;
    private int selectedSetting;

    public CoveredBlocksScreen(Screen parent) {
        super(Component.translatable("options.pingmod.menuTitle"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int layout = Math.min(700, this.width - 24);
        int start = (this.width - layout) / 2;
        int leftWidth = Math.min(350, layout / 2);
        int top = Math.max(24, (this.height - 300) / 2);
        int buttonWidth = leftWidth - 34;
        int buttonX = start + 17;

        Button blocks = Button.builder(this.toggleLabel(), button -> {
            this.selectedSetting = 0;
            VisibilityConfig.setEnabled(!VisibilityConfig.isEnabled());
            button.setMessage(this.toggleLabel());
        }).bounds(buttonX, top + 42, buttonWidth, 34).build();
        blocks.setAlpha(0.0F);
        this.addRenderableWidget(blocks);

        Button particles = Button.builder(this.particleToggleLabel(), button -> {
            this.selectedSetting = 1;
            ParticleCullingConfig.setEnabled(!ParticleCullingConfig.isEnabled());
            button.setMessage(this.particleToggleLabel());
        }).bounds(buttonX, top + 94, buttonWidth, 34).build();
        particles.setAlpha(0.0F);
        this.addRenderableWidget(particles);

        Button done = Button.builder(Component.translatable("gui.done"),
            button -> Minecraft.getInstance().gui.setScreen(this.parent))
            .bounds(buttonX, top + 238, buttonWidth, 28).build();
        done.setAlpha(0.0F);
        this.addRenderableWidget(done);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int layout = Math.min(700, this.width - 24);
        int start = (this.width - layout) / 2;
        int leftWidth = Math.min(350, layout / 2);
        int rightX = start + leftWidth + 18;
        int rightWidth = Math.max(180, layout - leftWidth - 18);
        int top = Math.max(24, (this.height - 300) / 2);
        int buttonX = start + 17;
        int buttonWidth = leftWidth - 34;

        roundedPanel(graphics, start, top, leftWidth, 286, 0xB8202020);
        roundedPanel(graphics, rightX, top, rightWidth, 286, 0xD0181818);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        drawControl(graphics, buttonX, top + 42, buttonWidth, 34, this.toggleLabel(), mouseX, mouseY, 0);
        drawControl(graphics, buttonX, top + 94, buttonWidth, 34, this.particleToggleLabel(), mouseX, mouseY, 1);
        drawControl(graphics, buttonX, top + 238, buttonWidth, 28,
            Component.translatable("gui.done"), mouseX, mouseY, 2);

        int cx = rightX + rightWidth / 2;
        Component heading = Component.literal(this.selectedSetting == 0 ? "SIX-FACE BLOCK CULLING" : "DISTANT PARTICLE CULLING");
        Component line1 = Component.literal(this.selectedSetting == 0
            ? "Hides a block only when all six neighboring sides"
            : "Skips rendering supported single-quad particles");
        Component line2 = Component.literal(this.selectedSetting == 0
            ? "are covered by solid-rendering blocks."
            : "when they are more than 96 blocks away.");
        Component line3 = Component.literal(this.selectedSetting == 0
            ? "If even one side is open, the block stays visible."
            : "Particle simulation and ticking continue normally.");
        graphics.centeredText(this.font, heading, cx, top + 82, 0xFFFFFFFF);
        graphics.centeredText(this.font, line1, cx, top + 116, 0xFFE5E5E5);
        graphics.centeredText(this.font, line2, cx, top + 134, 0xFFE5E5E5);
        graphics.centeredText(this.font, line3, cx, top + 170, 0xFFE5E5E5);
    }

    private void drawCenteredLine(GuiGraphicsExtractor graphics, net.minecraft.util.FormattedCharSequence line, int x, int y, int color) {
        graphics.centeredText(this.font, line, x, y, color);
    }

    private void drawControl(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
                             Component label, int mouseX, int mouseY, int index) {
        boolean hovered = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        int color = index == 2 ? (hovered ? 0xFF383838 : 0xFF292929)
            : (hovered ? 0xFFFF5555 : 0xFFFF3535);
        roundedPanel(graphics, x, y, width, height, color);
        graphics.centeredText(this.font, label, x + width / 2, y + (height - 8) / 2, 0xFFFFFFFF);
    }

    private static void roundedPanel(GuiGraphicsExtractor graphics,
                                     int x, int y, int width, int height, int color) {
        int radius = Math.min(28, Math.min(width / 2, height / 2));
        // Scanline approximation of a true circular quarter-arc, rather than
        // the small diagonal chamfer used by the previous version.
        for (int row = 0; row < radius; row++) {
            double dy = radius - row - 0.5D;
            int inset = (int) Math.ceil(radius - Math.sqrt(radius * radius - dy * dy));
            graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
            graphics.fill(x + inset, y + height - row - 1, x + width - inset, y + height - row, color);
        }
        graphics.fill(x, y + radius, x + width, y + height - radius, color);
    }

    private Component particleToggleLabel() {
        return Component.translatable(ParticleCullingConfig.isEnabled()
            ? "options.pingmod.particleCulling.on" : "options.pingmod.particleCulling.off");
    }

    private Component toggleLabel() {
        return Component.translatable(VisibilityConfig.isEnabled()
            ? "options.pingmod.hideCoveredBlocks.on" : "options.pingmod.hideCoveredBlocks.off");
    }
}