package com.example.pingmod;

import net.fabricmc.api.ClientModInitializer;

public class PingModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PingMod.LOGGER.info("Ping Mod client initialized");
    }
}
