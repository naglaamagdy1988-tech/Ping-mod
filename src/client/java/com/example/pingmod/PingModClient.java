package com.example.pingmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.core.BlockPos;

import com.example.pingmod.client.CoveredBlockCache;

public class PingModClient implements ClientModInitializer {
    private Object previousLevel;
    private BlockPos previousPlayerBlock;
    private boolean previousSpectator;

    @Override
    public void onInitializeClient() {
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

        PingMod.LOGGER.info("Ping Mod client initialized");
    }
}
