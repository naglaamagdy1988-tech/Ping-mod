package com.example.pingmod.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

import com.example.pingmod.PingMod;
import net.minecraft.client.Minecraft;

public final class VisibilityConfig {
    private static final String ENABLED_KEY = "hide-covered-blocks";
    private static volatile boolean enabled = true;
    private static volatile boolean shouldFilterCoveredBlocks;
    private static boolean playerPresent;
    private static boolean spectator;
    private static Path configPath;

    private VisibilityConfig() {
    }

    public static void load(Minecraft client) {
        configPath = client.gameDirectory.toPath().resolve("config").resolve("pingmod.properties");
        if (read(configPath)) {
            return;
        }

        Path backupPath = backupPath();
        if (Files.exists(backupPath) && read(backupPath)) {
            PingMod.LOGGER.warn("Loaded Ping Mod settings from backup file.");
        } else {
            enabled = true;
        }
    }

    private static boolean read(Path path) {
        if (!Files.exists(path)) {
            return false;
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
            enabled = Boolean.parseBoolean(properties.getProperty(ENABLED_KEY, "true"));
            return true;
        } catch (IOException | IllegalArgumentException exception) {
            PingMod.LOGGER.warn("Could not read Ping Mod settings from {}.", path, exception);
            return false;
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static boolean shouldFilterCoveredBlocks() {
        return shouldFilterCoveredBlocks;
    }

    public static boolean shouldFilterCoveredMobs() {
        return shouldFilterCoveredBlocks && !spectator;
    }

    public static void updateRenderContext(boolean hasPlayer, boolean isSpectator) {
        boolean wasFiltering = shouldFilterCoveredBlocks;
        playerPresent = hasPlayer;
        spectator = isSpectator;
        updateRenderFlag();
        if (wasFiltering != shouldFilterCoveredBlocks) {
            Minecraft client = Minecraft.getInstance();
            if (client.level != null) {
                client.levelExtractor.allChanged();
            }
        }
    }

    public static void setEnabled(boolean value) {
        if (enabled == value) {
            return;
        }

        enabled = value;
        updateRenderFlag();
        Minecraft client = Minecraft.getInstance();
        if (client.level != null) {
            client.levelExtractor.allChanged();
        }
        save();
    }

    private static void updateRenderFlag() {
        shouldFilterCoveredBlocks = enabled && playerPresent;
    }

    private static Path backupPath() {
        return configPath.resolveSibling(configPath.getFileName() + ".bak");
    }

    private static void save() {
        if (configPath == null) {
            return;
        }

        Path temporaryPath = configPath.resolveSibling(configPath.getFileName() + ".tmp");
        Properties properties = new Properties();
        properties.setProperty(ENABLED_KEY, Boolean.toString(enabled));

        try {
            Files.createDirectories(configPath.getParent());
            if (Files.exists(configPath)) {
                Files.copy(configPath, backupPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            try (OutputStream output = Files.newOutputStream(temporaryPath)) {
                properties.store(output, "Ping Mod client settings");
            }

            try {
                Files.move(temporaryPath, configPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryPath, configPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            PingMod.LOGGER.warn("Could not save Ping Mod settings; the selection remains active for this session.", exception);
            try {
                Files.deleteIfExists(temporaryPath);
            } catch (IOException ignored) {
                // A leftover temporary file is safe and will be replaced on the next save.
            }
        }
    }
}
