package com.example.pingmod.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Properties;

import com.example.pingmod.PingMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public final class VisibilityConfig {
    private static final String ENABLED_KEY = "hide-covered-blocks";
    private static final ThreadLocal<BlockPos.MutableBlockPos> NEIGHBOR_POS =
        ThreadLocal.withInitial(BlockPos.MutableBlockPos::new);
    private static final ThreadLocal<CompileCache> COMPILE_CACHE =
        ThreadLocal.withInitial(CompileCache::new);

    private static volatile boolean enabled = true;
    private static volatile boolean shouldFilterCoveredBlocks;
    private static volatile boolean playerPresent;
    private static volatile boolean spectator;
    private static volatile int playerSectionMinY;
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
        updateRenderFlag();
    }

    private static boolean read(Path path) {
        if (!Files.exists(path)) {
            return false;
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
            enabled = Boolean.parseBoolean(properties.getProperty(ENABLED_KEY, "true"));
            updateRenderFlag();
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
        return shouldFilterCoveredBlocks && playerPresent && !spectator;
    }

    public static boolean shouldFilterLowerSections() {
        return shouldFilterCoveredBlocks && playerPresent && !spectator;
    }

    public static boolean shouldHideSectionBelowPlayer(int sectionMinY) {
        return shouldFilterLowerSections() && sectionMinY < playerSectionMinY;
    }

    public static void updateRenderContext(boolean hasPlayer, boolean isSpectator, int sectionMinY) {
        playerPresent = hasPlayer;
        spectator = isSpectator;
        playerSectionMinY = sectionMinY;
        updateRenderFlag();
    }

    public static void setEnabled(boolean value) {
        if (enabled == value) {
            return;
        }

        enabled = value;
        updateRenderFlag();
        Minecraft client = Minecraft.getInstance();
        if (client.levelRenderer != null) {
            client.levelRenderer.allChanged();
        }
        save();
    }

    private static void updateRenderFlag() {
        shouldFilterCoveredBlocks = enabled;
    }

    public static void beginCompile(RenderSectionRegion region, SectionPos sectionPos, boolean active) {
        COMPILE_CACHE.get().begin(region, sectionPos, active);
    }

    public static void endCompile() {
        COMPILE_CACHE.get().end();
    }

    public static BlockState getCompileBlockState(RenderSectionRegion region, BlockPos pos) {
        CompileCache cache = COMPILE_CACHE.get();
        if (cache.active) {
            cache.currentPos.set(pos.getX(), pos.getY(), pos.getZ());
            cache.hasCurrentPos = true;
            cache.visibilityCheckDone = false;
        }
        if (cache.active && cache.region == region && cache.contains(pos)) {
            int index = cache.index(pos);
            if (cache.generations[index] == cache.generation) {
                cache.generations[index] = 0;
                BlockState prefetched = cache.states[index];
                cache.states[index] = null;
                return prefetched;
            }
        }

        return region.getBlockState(pos);
    }

    public static boolean isCurrentBlockCovered() {
        CompileCache cache = COMPILE_CACHE.get();
        return cache.active && cache.hasCurrentPos && cache.region != null && isFullyOccluded(cache.region, cache.currentPos);
    }

    public static boolean isFullyOccluded(BlockAndTintGetter level, BlockPos pos) {
        CompileCache cache = COMPILE_CACHE.get();
        boolean isCurrentCompileBlock = cache.active
            && cache.region == level
            && cache.hasCurrentPos
            && cache.currentPos.equals(pos);
        if (isCurrentCompileBlock && cache.visibilityCheckDone) {
            return cache.currentBlockFullyOccluded;
        }

        boolean fullyOccluded = checkFullyOccluded(level, pos, cache);
        if (isCurrentCompileBlock) {
            cache.currentBlockFullyOccluded = fullyOccluded;
            cache.visibilityCheckDone = true;
        }
        return fullyOccluded;
    }

    private static boolean checkFullyOccluded(BlockAndTintGetter level, BlockPos pos, CompileCache cache) {
        BlockPos.MutableBlockPos neighbor = NEIGHBOR_POS.get();

        neighbor.setWithOffset(pos, 0, 1, 0);
        BlockState aboveState = getNeighborState(level, neighbor, cache);
        if (!aboveState.isSolidRender()) {
            return false;
        }

        neighbor.setWithOffset(pos, 1, 0, 0);
        if (!getNeighborState(level, neighbor, cache).isSolidRender()) {
            return false;
        }
        neighbor.setWithOffset(pos, -1, 0, 0);
        if (!getNeighborState(level, neighbor, cache).isSolidRender()) {
            return false;
        }
        neighbor.setWithOffset(pos, 0, 0, 1);
        if (!getNeighborState(level, neighbor, cache).isSolidRender()) {
            return false;
        }
        neighbor.setWithOffset(pos, 0, 0, -1);
        if (!getNeighborState(level, neighbor, cache).isSolidRender()) {
            return false;
        }
        neighbor.setWithOffset(pos, 0, -1, 0);
        return getNeighborState(level, neighbor, cache).isSolidRender();
    }

    private static BlockState getNeighborState(BlockAndTintGetter level, BlockPos pos, CompileCache cache) {
        if (cache.active && cache.region == level && cache.contains(pos)) {
            int index = cache.index(pos);
            if (cache.generations[index] == cache.generation) {
                return cache.states[index];
            }
            BlockState state = level.getBlockState(pos);
            cache.states[index] = state;
            cache.generations[index] = cache.generation;
            return state;
        }
        return level.getBlockState(pos);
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

    private static final class CompileCache {
        private final BlockState[] states = new BlockState[4096];
        private final int[] generations = new int[4096];
        private RenderSectionRegion region;
        private int minX;
        private int minY;
        private int minZ;
        private int generation;
        private boolean active;
        private final BlockPos.MutableBlockPos currentPos = new BlockPos.MutableBlockPos();
        private boolean hasCurrentPos;
        private boolean visibilityCheckDone;
        private boolean currentBlockFullyOccluded;

        private void begin(RenderSectionRegion region, SectionPos sectionPos, boolean active) {
            this.region = region;
            this.active = active;
            if (!active) {
                return;
            }

            BlockPos origin = sectionPos.origin();
            minX = origin.getX();
            minY = origin.getY();
            minZ = origin.getZ();
            if (++generation == 0) {
                Arrays.fill(generations, 0);
                generation = 1;
            }
        }

        private void end() {
            active = false;
            region = null;
        }

        private boolean contains(BlockPos pos) {
            int x = pos.getX() - minX;
            int y = pos.getY() - minY;
            int z = pos.getZ() - minZ;
            return (x | y | z) >= 0 && x < 16 && y < 16 && z < 16;
        }

        private int index(BlockPos pos) {
            int x = pos.getX() - minX;
            int y = pos.getY() - minY;
            int z = pos.getZ() - minZ;
            return (y << 8) | (z << 4) | x;
        }
    }
}
