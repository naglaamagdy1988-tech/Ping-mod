package com.example.pingmod.client;

import net.minecraft.client.Minecraft;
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
        int centerY = this.height / 2;

        this.addRenderableWidget(
            Button.builder(Component.translatable("options.pingmod.renderingDescription"), button -> {})
                .bounds(centerX - 100, centerY - 48, 200, 20)
                .build()
        ).active = false;

        this.addRenderableWidget(
            Button.builder(this.toggleLabel(), button -> {
                VisibilityConfig.setEnabled(!VisibilityConfig.isEnabled());
                Minecraft.getInstance().options.save();
                button.setMessage(this.toggleLabel());
            })
                .bounds(centerX - 100, centerY - 20, 200, 20)
                .build()
        );

        this.addRenderableWidget(
            Button.builder(Component.translatable("options.pingmod.spectatorDescription"), button -> {})
                .bounds(centerX - 100, centerY + 8, 200, 20)
                .build()
        ).active = false;

        this.addRenderableWidget(
            Button.builder(Component.translatable("gui.done"), button -> Minecraft.getInstance().gui.setScreen(this.parent))
                .bounds(centerX - 100, centerY + 40, 200, 20)
                .build()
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
