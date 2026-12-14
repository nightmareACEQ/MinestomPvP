package com.pvpclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

/**
 * Target selection shared by every combat module. Supports nearest, lowest-health,
 * crosshair and manual-lock modes with range / FOV / line-of-sight filters.
 */
public final class TargetUtil {
    private TargetUtil() {
    }

    public static LivingEntity findTarget(Minecraft client, String mode, double range, double fovDegrees, boolean requireLineOfSight) {
        LocalPlayer player = client.player;
        if (player == null || client.world == null) {
            return null;
        }
        return client.world.getPlayers().stream()
                .filter(candidate -> candidate != player)
                .filter(candidate -> CombatUtil.isValidTarget(client, candidate))
                .filter(candidate -> candidate.distanceTo(player) <= range)
                .filter(candidate -> withinFov(player, candidate, fovDegrees))
                .filter(candidate -> !requireLineOfSight || hasLineOfSight(player, candidate))
                .min(comparatorFor(mode, player))
                .orElse(null);
    }

    private static Comparator<Player> comparatorFor(String mode, LocalPlayer player) {
        return switch (mode) {
            case "Lowest Health" -> Comparator.comparingDouble((Player candidate) -> candidate.getHealth())
                    .thenComparingDouble(candidate -> candidate.distanceTo(player));
            case "Crosshair" -> Comparator.comparingDouble(candidate -> angleTo(player, candidate));
            default -> Comparator.comparingDouble(candidate -> candidate.distanceTo(player));
        };
    }

    public static boolean withinFov(LocalPlayer player, Entity candidate, double fovDegrees) {
        if (fovDegrees >= 180.0) {
            return true;
        }
        Vec3 look = player.getRotationVec(1.0f);
        Vec3 to = candidate.getEyePos().subtract(player.getEyePos()).normalize();
        double dot = Mth.clamp(look.dotProduct(to), -1.0, 1.0);
        double angle = Math.toDegrees(Math.acos(dot));
        return angle <= fovDegrees / 2.0;
    }

    public static double angleTo(LocalPlayer player, Entity candidate) {
        Vec3 look = player.getRotationVec(1.0f);
        Vec3 to = candidate.getEyePos().subtract(player.getEyePos()).normalize();
        double dot = Mth.clamp(look.dotProduct(to), -1.0, 1.0);
        return Math.toDegrees(Math.acos(dot));
    }

    public static boolean hasLineOfSight(LocalPlayer player, Entity candidate) {
        Vec3 eye = player.getEyePos();
        Vec3 target = candidate.getEyePos();
        var raycast = player.getWorld().raycast(new net.minecraft.world.RaycastContext(
                eye, target, net.minecraft.world.RaycastContext.ShapeType.COLLIDER,
                net.minecraft.world.RaycastContext.FluidHandling.NONE, player));
        return raycast.getType() == net.minecraft.util.hit.HitResult.Type.MISS
                || raycast.getPos().distanceTo(target) < 1.0;
    }

    public static LivingEntity crosshairTarget(Minecraft client) {
        if (client.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult entityHit) {
            if (entityHit.getEntity() instanceof LivingEntity living && CombatUtil.isValidTarget(client, living)) {
                return living;
            }
        }
        return null;
    }
}
