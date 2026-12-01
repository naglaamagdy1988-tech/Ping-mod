package com.example.pingmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CoveredBlocksScreen extends Screen {
    private final Screen parent;

    public CoveredBlocksScreen(Screen parent) {
        super(Component.translatable("options.pingmod.menuTitle"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int buttonWidth = Math.min(250, panelWidth() - 40);

        this.addRenderableWidget(
            Button.builder(this.toggleLabel(), button -> {
                VisibilityConfig.setEnabled(!VisibilityConfig.isEnabled());
                Minecraft.getInstance().options.save();
                button.setMessage(this.toggleLabel());
            })
                .bounds(centerX - buttonWidth / 2, panelTop() + 78, buttonWidth, 22)
                .build()
        );

        this.addRenderableWidget(
            Button.builder(this.particleToggleLabel(), button -> {
                ParticleCullingConfig.setEnabled(!ParticleCullingConfig.isEnabled());
                button.setMessage(this.particleToggleLabel());
            })
                .bounds(centerX - buttonWidth / 2, panelTop() + 106, buttonWidth, 22)
                .build()
        );

        this.addRenderableWidget(
            Button.builder(Component.translatable("gui.done"),
                button -> Minecraft.getInstance().gui.setScreen(this.parent))
                .bounds(centerX - buttonWidth / 2, doneButtonY(), buttonWidth, 20)
                .build()
        );
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int centerX = this.width / 2;
        int left = centerX - panelWidth() / 2;
        int top = panelTop();
        int bottom = panelBottom();

        graphics.fill(left, top, left + panelWidth(), bottom, 0xE00D1016);
        graphics.fill(left + 2, top + 2, left + panelWidth() - 2, bottom - 2, 0xE01B1F28);
        graphics.fill(left + 2, top + 2, left + panelWidth() - 2, top + 5, 0xFF72DDB8);

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.centeredText(this.font,
            Component.translatable("options.pingmod.renderingDescription"),
            centerX, top + 19, 0xFFFFFFFF);
        graphics.centeredText(this.font,
            Component.translatable("options.pingmod.menuDescription1"),
            centerX, top + 43, 0xFFCFD5DF);
        graphics.centeredText(this.font,
            Component.translatable("options.pingmod.menuDescription2"),
            centerX, top + 56, 0xFFCFD5DF);
        graphics.centeredText(this.font,
            Component.translatable("options.pingmod.spectatorDescription"),
            centerX, top + 137, 0xFF91DABD);
    }

    private int panelWidth() {
        return Math.min(360, this.width - 24);
    }

    private int panelTop() {
        return Math.max(48, (this.height - 190) / 2 + 12);
    }

    private int panelBottom() {
        return Math.min(this.height - 16, panelTop() + 190);
    }

    private int doneButtonY() {
        return Math.min(this.height - 38, panelTop() + 158);
    }

    private Component particleToggleLabel() {
        return Component.translatable(
            ParticleCullingConfig.isEnabled()
                ? "options.pingmod.particleCulling.on"
                : "options.pingmod.particleCulling.off"
        );
    }

    private Component toggleLabel() {
        return Component.translatable(
            VisibilityConfig.isEnabled()
                ? "options.pingmod.hideCoveredBlocks.on"
                : "options.pingmod.hideCoveredBlocks.off"
        );
    }
}
