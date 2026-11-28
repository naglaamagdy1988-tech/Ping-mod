package com.example.pingmod;

import com.example.pingmod.client.CoveredBlockCache;
import com.example.pingmod.client.VisibilityConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class PingModClient implements ClientModInitializer {
    private Object previousLevel;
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
                return;
            }

            boolean spectator = client.player.isSpectator();

            if (previousLevel != client.level || spectator != previousSpectator) {
                CoveredBlockCache.clear();
            }

            previousLevel = client.level;
            previousSpectator = spectator;
        });

        PingMod.LOGGER.info("Ping Mod client initialized");
    }
}
