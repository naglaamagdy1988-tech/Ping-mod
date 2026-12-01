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

        this.addRenderableWidget(Button.builder(this.toggleLabel(), button -> {
            this.selectedSetting = 0;
            VisibilityConfig.setEnabled(!VisibilityConfig.isEnabled());
            Minecraft.getInstance().options.save();
            button.setMessage(this.toggleLabel());
        }).bounds(buttonX, top + 42, buttonWidth, 34).build());

        this.addRenderableWidget(Button.builder(this.particleToggleLabel(), button -> {
            this.selectedSetting = 1;
            ParticleCullingConfig.setEnabled(!ParticleCullingConfig.isEnabled());
            button.setMessage(this.particleToggleLabel());
        }).bounds(buttonX, top + 94, buttonWidth, 34).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"),
            button -> Minecraft.getInstance().gui.setScreen(this.parent))
            .bounds(buttonX, top + 238, buttonWidth, 28).build());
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
        roundedPanel(graphics, rightX, top, rightWidth, 128, 0xD0101010);
        roundedPanel(graphics, rightX, top + 140, rightWidth, 146, 0xD0181818);

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        // Paint the controls after vanilla widgets so the red rounded design replaces
        // the default button skin while retaining Minecraft's normal hit targets.
        drawControl(graphics, buttonX, top + 42, buttonWidth, 34, this.toggleLabel(), mouseX, mouseY, 0);
        drawControl(graphics, buttonX, top + 94, buttonWidth, 34, this.particleToggleLabel(), mouseX, mouseY, 1);
        drawControl(graphics, buttonX, top + 238, buttonWidth, 28,
            Component.translatable("gui.done"), mouseX, mouseY, 2);

        // Rounded preview tile with a small pixel-art scene, matching the mockup's picture card.
        roundedPanel(graphics, rightX + 16, top + 14, rightWidth - 32, 100, 0xFFFF3535);
        int cx = rightX + rightWidth / 2;
        graphics.fill(cx - 44, top + 48, cx - 12, top + 80, 0xFF7D2929);
        graphics.fill(cx - 12, top + 48, cx + 20, top + 80, 0xFFB63A32);
        graphics.fill(cx + 20, top + 48, cx + 36, top + 80, 0xFF7D2929);
        graphics.fill(cx - 44, top + 44, cx + 36, top + 49, 0xFFFFB2A8);
        graphics.fill(cx - 28, top + 32, cx - 20, top + 40, 0xFFFFFFFF);
        graphics.fill(cx + 4, top + 28, cx + 12, top + 36, 0xFFFFFFFF);
        graphics.fill(cx + 28, top + 38, cx + 36, top + 46, 0xFFFFFFFF);

        Component heading = Component.literal(this.selectedSetting == 0 ? "COVERED BLOCKS & MOBS" : "DISTANT PARTICLES");
        Component line1 = Component.literal(this.selectedSetting == 0
            ? "Hides fully enclosed blocks and hidden mobs."
            : "Skips rendering single-quad particles beyond 96 blocks.");
        Component line2 = Component.literal(this.selectedSetting == 0
            ? "Open sides remain visible. Spectator mode is supported."
            : "Particle simulation continues normally.");
        graphics.centeredText(this.font, heading, cx, top + 158, 0xFFFFFFFF);
        graphics.centeredText(this.font, line1, cx, top + 188, 0xFFE5E5E5);
        graphics.centeredText(this.font, line2, cx, top + 207, 0xFFE5E5E5);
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
        int radius = Math.min(10, Math.min(width / 2, height / 2));
        for (int row = 0; row < radius; row++) {
            int inset = radius - row;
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
