package com.example.pingmod.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.client.Minecraft;

/** Controls Lithium's documented AI optimization group; restart required. */
public final class LithiumToggle {
    private static final String KEY = "mixin.ai";
    private LithiumToggle() {}

    private static Path configPath() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("lithium.properties");
    }

    public static boolean isEnabled() {
        return Boolean.parseBoolean(load().getProperty(KEY, "true"));
    }

    public static boolean toggle() {
        Properties properties = load();
        boolean enabled = !Boolean.parseBoolean(properties.getProperty(KEY, "true"));
        properties.setProperty(KEY, Boolean.toString(enabled));
        Path path = configPath();
        try {
            Files.createDirectories(path.getParent());
            try (OutputStream output = Files.newOutputStream(path)) {
                properties.store(output, "Ping Mod: Lithium AI optimization setting; restart Minecraft to apply");
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save Lithium configuration", exception);
        }
        return enabled;
    }

    private static Properties load() {
        Properties properties = new Properties();
        Path path = configPath();
        if (Files.isRegularFile(path)) {
            try (InputStream input = Files.newInputStream(path)) {
                properties.load(input);
            } catch (IOException exception) {
                throw new IllegalStateException("Could not read Lithium configuration", exception);
            }
        }
        return properties;
    }
}
