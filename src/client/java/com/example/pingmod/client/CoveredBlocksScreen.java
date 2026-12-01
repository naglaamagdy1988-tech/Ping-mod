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
        int left = this.width / 2 - 270;
        int buttonWidth = Math.min(330, this.width / 2 - 40);
        int top = Math.max(48, (this.height - 150) / 2);

        this.addRenderableWidget(Button.builder(this.toggleLabel(), button -> {
            this.selectedSetting = 0;
            VisibilityConfig.setEnabled(!VisibilityConfig.isEnabled());
            Minecraft.getInstance().options.save();
            button.setMessage(this.toggleLabel());
        }).bounds(left, top, buttonWidth, 28).build());

        this.addRenderableWidget(Button.builder(this.particleToggleLabel(), button -> {
            this.selectedSetting = 1;
            ParticleCullingConfig.setEnabled(!ParticleCullingConfig.isEnabled());
            button.setMessage(this.particleToggleLabel());
        }).bounds(left, top + 42, buttonWidth, 28).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"),
            button -> Minecraft.getInstance().gui.setScreen(this.parent))
            .bounds(left, Math.min(this.height - 36, top + 100), buttonWidth, 24).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int left = this.width / 2 - 290;
        int top = Math.max(36, (this.height - 300) / 2);
        int right = this.width / 2 + 18;
        int panelW = Math.min(260, this.width / 2 - 42);

        // Rounded charcoal panels, built from inset horizontal bands.
        roundedPanel(graphics, left - 12, top - 12, Math.min(360, this.width / 2 - 20), 190, 0xB8202020);
        roundedPanel(graphics, right, top - 12, panelW, 126, 0xD0101010);
        roundedPanel(graphics, right, top + 126, panelW, 162, 0xD0181818);

        // Red preview tile and simple Ping Mod mark.
        roundedPanel(graphics, right + 18, top + 6, panelW - 36, 88, 0xFFFF3535);
        graphics.centeredText(this.font, Component.literal("PING MOD"), right + panelW / 2, top + 42, 0xFFFFFFFF);

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        Component heading = Component.literal(this.selectedSetting == 0 ? "COVERED BLOCKS & MOBS" : "DISTANT PARTICLES");
        Component line1 = Component.literal(this.selectedSetting == 0
            ? "Hides fully enclosed blocks and hidden mobs."
            : "Skips rendering single-quad particles beyond 96 blocks.");
        Component line2 = Component.literal(this.selectedSetting == 0
            ? "Open sides remain visible. Spectator mode is supported."
            : "Particle simulation continues normally.");
        graphics.centeredText(this.font, heading, right + panelW / 2, top + 148, 0xFFFFFFFF);
        graphics.centeredText(this.font, line1, right + panelW / 2, top + 180, 0xFFE5E5E5);
        graphics.centeredText(this.font, line2, right + panelW / 2, top + 198, 0xFFE5E5E5);
    }

    private static void roundedPanel(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        int radius = 9;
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
