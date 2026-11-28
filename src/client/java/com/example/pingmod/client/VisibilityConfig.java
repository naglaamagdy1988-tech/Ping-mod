package com.example.pingmod.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.minecraft.client.Minecraft;

public final class VisibilityConfig {
    private static final String ENABLED_KEY = "hide-covered-blocks";
    private static boolean enabled = true;
    private static Path configPath;

    private VisibilityConfig() {
    }

    public static void load(Minecraft client) {
        configPath = client.gameDirectory.toPath().resolve("config").resolve("pingmod.properties");
        Properties properties = new Properties();
        if (Files.exists(configPath)) {
            try (InputStream input = Files.newInputStream(configPath)) {
                properties.load(input);
                enabled = Boolean.parseBoolean(properties.getProperty(ENABLED_KEY, "true"));
            } catch (IOException exception) {
                enabled = true;
            }
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        CoveredBlockCache.clear();
        save();
    }

    private static void save() {
        if (configPath == null) {
            return;
        }

        Properties properties = new Properties();
        properties.setProperty(ENABLED_KEY, Boolean.toString(enabled));
        try {
            Files.createDirectories(configPath.getParent());
            try (OutputStream output = Files.newOutputStream(configPath)) {
                properties.store(output, "Ping Mod client settings");
            }
        } catch (IOException exception) {
            // Keep the in-game setting active for this session even if saving fails.
        }
    }
}
