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
        if (player == null || client.level == null) {
            return null;
        }
        return client.level.players().stream()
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
        Vec3 look = player.getLookAngle();
        Vec3 to = candidate.getEyePosition().subtract(player.getEyePosition()).normalize();
        double dot = Mth.clamp(look.dot(to), -1.0, 1.0);
        double angle = Math.toDegrees(Math.acos(dot));
        return angle <= fovDegrees / 2.0;
    }

    public static double angleTo(LocalPlayer player, Entity candidate) {
        Vec3 look = player.getLookAngle();
        Vec3 to = candidate.getEyePosition().subtract(player.getEyePosition()).normalize();
        double dot = Mth.clamp(look.dot(to), -1.0, 1.0);
        return Math.toDegrees(Math.acos(dot));
    }

    public static boolean hasLineOfSight(LocalPlayer player, Entity candidate) {
        Vec3 eye = player.getEyePosition();
        Vec3 target = candidate.getEyePosition();
        var raycast = player.level.clip(new net.minecraft.world.level.ClipContext(
                eye, target, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, player));
        return raycast.getType() == net.minecraft.world.phys.HitResult.Type.MISS
                || raycast.getLocation().distanceTo(target) < 1.0;
    }

    public static LivingEntity crosshairTarget(Minecraft client) {
        if (client.crosshairTarget instanceof net.minecraft.world.phys.EntityHitResult entityHit) {
            if (entityHit.getEntity() instanceof LivingEntity living && CombatUtil.isValidTarget(client, living)) {
                return living;
            }
        }
        return null;
    }
}
