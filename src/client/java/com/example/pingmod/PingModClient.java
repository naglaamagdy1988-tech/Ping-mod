package com.example.pingmod;

import com.example.pingmod.client.CoveredBlockCache;
import com.example.pingmod.client.VisibilityConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class PingModClient implements ClientModInitializer {
    private Object previousLevel;
    private BlockPos previousPlayerBlock;
    private boolean previousSpectator;

    @Override
    public void onInitializeClient() {
        VisibilityConfig.load(net.minecraft.client.Minecraft.getInstance());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null || client.player == null) {
                if (previousLevel != null) {
                    CoveredBlockCache.clear();
                }
                previousLevel = null;
                previousPlayerBlock = null;
                return;
            }

            BlockPos playerBlock = BlockPos.containing(
                client.player.getX(),
                client.player.getY(),
                client.player.getZ()
            );
            boolean spectator = client.player.isSpectator();

            if (previousLevel != client.level
                || !playerBlock.equals(previousPlayerBlock)
                || spectator != previousSpectator) {
                CoveredBlockCache.clear();
            }

            previousLevel = client.level;
            previousPlayerBlock = playerBlock;
            previousSpectator = spectator;
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof VideoSettingsScreen)) {
                return;
            }

            Button toggle = Button.builder(toggleLabel(), button -> {
                VisibilityConfig.setEnabled(!VisibilityConfig.isEnabled());
                button.setMessage(toggleLabel());
                CoveredBlockCache.clear();
                if (client.level != null) {
                    client.levelExtractor.allChanged();
                }
            }).bounds(scaledWidth / 2 - 100, scaledHeight - 48, 200, 20).build();

            Screens.getWidgets(screen).add(toggle);
        });

        PingMod.LOGGER.info("Ping Mod client initialized");
    }

    private static Component toggleLabel() {
        return Component.literal("Hide covered blocks: " + (VisibilityConfig.isEnabled() ? "ON" : "OFF"));
    }
}
