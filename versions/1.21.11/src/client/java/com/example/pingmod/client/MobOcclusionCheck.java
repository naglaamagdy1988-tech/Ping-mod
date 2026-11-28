package com.example.pingmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class MobOcclusionCheck {
    private static final double[] SAMPLE_POINTS = {0.2, 0.5, 0.8};
    private static final int MAX_TRANSPARENT_BLOCKS = 32;

    private MobOcclusionCheck() {
    }

    public static boolean isFullyOccluded(Entity entity) {
        if (!(entity instanceof Mob mob)) {
            return false;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || mob == client.player || mob.level() != client.level) {
            return false;
        }

        Vec3 camera = client.player.getEyePosition();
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
            for (double ySample : SAMPLE_POINTS) {
                for (double zSample : SAMPLE_POINTS) {
                    Vec3 target = new Vec3(x, lerp(bounds.minY, bounds.maxY, ySample), lerp(bounds.minZ, bounds.maxZ, zSample));
                    if (!isRayBlocked(client.level, mob, camera, target)) {
                        return false;
                    }
                }
            }
        } else if (absY >= absZ) {
            double y = dy < 0 ? bounds.minY + 0.001 : bounds.maxY - 0.001;
            for (double xSample : SAMPLE_POINTS) {
                for (double zSample : SAMPLE_POINTS) {
                    Vec3 target = new Vec3(lerp(bounds.minX, bounds.maxX, xSample), y, lerp(bounds.minZ, bounds.maxZ, zSample));
                    if (!isRayBlocked(client.level, mob, camera, target)) {
                        return false;
                    }
                }
            }
        } else {
            double z = dz < 0 ? bounds.minZ + 0.001 : bounds.maxZ - 0.001;
            for (double xSample : SAMPLE_POINTS) {
                for (double ySample : SAMPLE_POINTS) {
                    Vec3 target = new Vec3(lerp(bounds.minX, bounds.maxX, xSample), lerp(bounds.minY, bounds.maxY, ySample), z);
                    if (!isRayBlocked(client.level, mob, camera, target)) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private static boolean isRayBlocked(Level level, Entity context, Vec3 start, Vec3 end) {
        Vec3 currentStart = start;
        for (int i = 0; i < MAX_TRANSPARENT_BLOCKS; i++) {
            BlockHitResult hit = level.clip(new ClipContext(
                currentStart,
                end,
                ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE,
                context
            ));
            if (hit.getType() == HitResult.Type.MISS) {
                return false;
            }

            if (level.getBlockState(hit.getBlockPos()).isSolidRender()) {
                return true;
            }

            Vec3 direction = end.subtract(currentStart);
            if (direction.lengthSqr() < 1.0E-6) {
                return false;
            }
            currentStart = hit.getLocation().add(direction.normalize().scale(0.01));
        }

        // Fail open if many transparent shapes are encountered, keeping entities visible.
        return false;
    }

    private static double lerp(double min, double max, double amount) {
        return min + (max - min) * amount;
    }
}
