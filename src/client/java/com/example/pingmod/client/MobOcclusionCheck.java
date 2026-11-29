package com.example.pingmod.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class MobOcclusionCheck {
    private static final double[] EDGE_SAMPLE_POINTS = {0.15, 0.85};
    private static final Map<Integer, CachedResult> OCCLUSION_CACHE = new HashMap<>();
    private static Level cachedLevel;
    private static long cachedGameTime = Long.MIN_VALUE;
    private static double cachedCameraX = Double.NaN;
    private static double cachedCameraY = Double.NaN;
    private static double cachedCameraZ = Double.NaN;

    private MobOcclusionCheck() {
    }

    public static void clearCache() {
        OCCLUSION_CACHE.clear();
        cachedLevel = null;
        cachedGameTime = Long.MIN_VALUE;
        cachedCameraX = Double.NaN;
        cachedCameraY = Double.NaN;
        cachedCameraZ = Double.NaN;
    }

    public static boolean isFullyOccluded(Entity entity, double cameraX, double cameraY, double cameraZ) {
        if (!(entity instanceof Mob mob)) {
            return false;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || mob.level() != client.level) {
            return false;
        }

        Level level = client.level;
        long gameTime = level.getGameTime();
        if (cachedLevel != level || cachedGameTime != gameTime
            || cachedCameraX != cameraX || cachedCameraY != cameraY || cachedCameraZ != cameraZ) {
            OCCLUSION_CACHE.clear();
            cachedLevel = level;
            cachedGameTime = gameTime;
            cachedCameraX = cameraX;
            cachedCameraY = cameraY;
            cachedCameraZ = cameraZ;
        }

        CachedResult cached = OCCLUSION_CACHE.get(entity.getId());
        if (cached != null && cached.entity == entity) {
            return cached.fullyOccluded;
        }

        boolean fullyOccluded = checkFullyOccluded(mob, level, new Vec3(cameraX, cameraY, cameraZ));
        OCCLUSION_CACHE.put(entity.getId(), new CachedResult(entity, fullyOccluded));
        return fullyOccluded;
    }

    private static boolean checkFullyOccluded(Mob mob, Level level, Vec3 camera) {
        AABB bounds = mob.getBoundingBox();
        if (bounds.contains(camera)) {
            return false;
        }

        double centerX = (bounds.minX + bounds.maxX) * 0.5;
        double centerY = (bounds.minY + bounds.maxY) * 0.5;
        double centerZ = (bounds.minZ + bounds.maxZ) * 0.5;
        double dx = camera.x - centerX;
        double dy = camera.y - centerY;
        double dz = camera.z - centerZ;
        double absX = Math.abs(dx);
        double absY = Math.abs(dy);
        double absZ = Math.abs(dz);

        if (absX >= absY && absX >= absZ) {
            double x = dx < 0 ? bounds.minX + 0.001 : bounds.maxX - 0.001;
            if (!isRayBlocked(level, mob, camera,
                new Vec3(x, (bounds.minY + bounds.maxY) * 0.5, (bounds.minZ + bounds.maxZ) * 0.5))) {
                return false;
            }
            for (double ySample : EDGE_SAMPLE_POINTS) {
                for (double zSample : EDGE_SAMPLE_POINTS) {
                    Vec3 target = new Vec3(x, lerp(bounds.minY, bounds.maxY, ySample), lerp(bounds.minZ, bounds.maxZ, zSample));
                    if (!isRayBlocked(level, mob, camera, target)) {
                        return false;
                    }
                }
            }
        } else if (absY >= absZ) {
            double y = dy < 0 ? bounds.minY + 0.001 : bounds.maxY - 0.001;
            if (!isRayBlocked(level, mob, camera,
                new Vec3((bounds.minX + bounds.maxX) * 0.5, y, (bounds.minZ + bounds.maxZ) * 0.5))) {
                return false;
            }
            for (double xSample : EDGE_SAMPLE_POINTS) {
                for (double zSample : EDGE_SAMPLE_POINTS) {
                    Vec3 target = new Vec3(lerp(bounds.minX, bounds.maxX, xSample), y, lerp(bounds.minZ, bounds.maxZ, zSample));
                    if (!isRayBlocked(level, mob, camera, target)) {
                        return false;
                    }
                }
            }
        } else {
            double z = dz < 0 ? bounds.minZ + 0.001 : bounds.maxZ - 0.001;
            if (!isRayBlocked(level, mob, camera,
                new Vec3((bounds.minX + bounds.maxX) * 0.5, (bounds.minY + bounds.maxY) * 0.5, z))) {
                return false;
            }
            for (double xSample : EDGE_SAMPLE_POINTS) {
                for (double ySample : EDGE_SAMPLE_POINTS) {
                    Vec3 target = new Vec3(lerp(bounds.minX, bounds.maxX, xSample), lerp(bounds.minY, bounds.maxY, ySample), z);
                    if (!isRayBlocked(level, mob, camera, target)) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private static boolean isRayBlocked(Level level, Entity context, Vec3 start, Vec3 end) {
        BlockHitResult hit = level.clip(new ClipContext(
            start,
            end,
            ClipContext.Block.VISUAL,
            ClipContext.Fluid.NONE,
            context
        ));
        return hit.getType() != HitResult.Type.MISS && level.getBlockState(hit.getBlockPos()).isSolidRender();
    }

    private static double lerp(double min, double max, double amount) {
        return min + (max - min) * amount;
    }

    private static final class CachedResult {
        private final Entity entity;
        private final boolean fullyOccluded;

        private CachedResult(Entity entity, boolean fullyOccluded) {
            this.entity = entity;
            this.fullyOccluded = fullyOccluded;
        }
    }
}
