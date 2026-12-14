package com.pvpclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem;

/**
 * Shared combat math: armor reduction, crit conditions, damage estimates.
 * All formulas follow vanilla 1.21 mechanics.
 */
public final class CombatUtil {
    private CombatUtil() {
    }

    /** Vanilla armor reduction: damage * (1 - min(20, max(armor/5, armor - damage/(2 + toughness/4))) / 25). */
    public static double applyArmor(double damage, double armor, double toughness) {
        double reduction = Math.min(20.0, Math.max(armor / 5.0, armor - damage / (2.0 + toughness / 4.0)));
        return damage * (1.0 - reduction / 25.0);
    }

    public static double armorPoints(LivingEntity entity) {
        double points = 0.0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = entity.getEquippedStack(slot);
            if (!stack.isEmpty()) {
                points += stack.getItem() instanceof ArmorItem ? armorValue(stack) : 0.0;
            }
        }
        return points;
    }

    private static double armorValue(ItemStack stack) {
        // Vanilla armor values by material tier (helmet/chest/legs/boots).
        String id = stack.getItem().toString();
        if (id.contains("netherite")) {
            return id.contains("helmet") ? 3 : id.contains("chestplate") ? 8 : id.contains("leggings") ? 6 : 3;
        }
        if (id.contains("diamond")) {
            return id.contains("helmet") ? 3 : id.contains("chestplate") ? 8 : id.contains("leggings") ? 6 : 3;
        }
        if (id.contains("iron")) {
            return id.contains("helmet") ? 2 : id.contains("chestplate") ? 6 : id.contains("leggings") ? 5 : 2;
        }
        if (id.contains("chainmail")) {
            return id.contains("helmet") ? 1 : id.contains("chestplate") ? 5 : id.contains("leggings") ? 4 : 1;
        }
        if (id.contains("golden")) {
            return id.contains("helmet") ? 2 : id.contains("chestplate") ? 5 : id.contains("leggings") ? 3 : 2;
        }
        if (id.contains("leather")) {
            return id.contains("helmet") ? 1 : id.contains("chestplate") ? 3 : id.contains("leggings") ? 2 : 1;
        }
        return 0.0;
    }

    public static double toughness(LivingEntity entity) {
        double toughness = 0.0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = entity.getEquippedStack(slot);
            if (!stack.isEmpty()) {
                String id = stack.getItem().toString();
                if (id.contains("netherite")) {
                    toughness += 2.0;
                } else if (id.contains("diamond")) {
                    toughness += 2.0;
                } else if (id.contains("iron")) {
                    toughness += 0.0;
                }
            }
        }
        return toughness;
    }

    /** Whether the player currently satisfies vanilla critical-hit conditions. */
    public static boolean canCrit(LocalPlayer player, float fallDistance) {
        if (player == null) {
            return false;
        }
        return !player.isOnGround()
                && fallDistance > 0.0f
                && !player.isTouchingWater()
                && !player.isInLava()
                && !player.hasVehicle()
                && !player.isClimbing()
                && !player.isSprinting();
    }

    public static boolean isValidTarget(Minecraft client, Entity entity) {
        if (entity == null || entity == client.player || entity.isRemoved()) {
            return false;
        }
        if (entity instanceof LivingEntity living) {
            return living.getHealth() > 0.0f && !living.isDead();
        }
        return false;
    }

    public static boolean isPlayerTarget(Minecraft client, Entity entity) {
        return entity instanceof Player player && player != client.player && isValidTarget(client, entity);
    }

    /** Estimated melee damage of the held item including Sharpness and Strength. */
    public static double estimateMeleeDamage(LocalPlayer player) {
        if (player == null) {
            return 0.0;
        }
        double damage = player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        int sharpness = EnchantUtil.getLevel(player.getMainHandItem(), net.minecraft.world.item.enchantment.Enchantments.SHARPNESS);
        damage += 1.0 + 0.5 * sharpness;
        return damage;
    }

    public static boolean isInCobweb(Level world, Entity entity) {
        return world != null && entity != null && world.getBlockState(entity.blockPosition()).isOf(Blocks.COBWEB);
    }

    public static double distanceTo(Entity from, Entity to) {
        if (from == null || to == null) {
            return Double.MAX_VALUE;
        }
        return from.getPos().distanceTo(to.getPos());
    }

    public static String formatTime(int ticks) {
        int totalSeconds = ticks / 20;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    public static String formatDurationMs(long ms) {
        if (ms < 1000) {
            return ms + "ms";
        }
        return String.format("%.1fs", ms / 1000.0);
    }
}
