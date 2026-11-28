package com.example.pingmod;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PingMod implements ModInitializer {
    public static final String MOD_ID = "pingmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Ping Mod initialized for Minecraft 1.21.11");
    }
}
