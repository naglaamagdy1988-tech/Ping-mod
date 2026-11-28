package com.example.pingmod;

import com.example.pingmod.client.VisibilityConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class PingModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        VisibilityConfig.load(net.minecraft.client.Minecraft.getInstance());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean hasPlayer = client.player != null;
            boolean spectator = hasPlayer && client.player.isSpectator();
            VisibilityConfig.updateRenderContext(hasPlayer, spectator);
        });

        PingMod.LOGGER.info("Ping Mod client initialized");
    }
}
