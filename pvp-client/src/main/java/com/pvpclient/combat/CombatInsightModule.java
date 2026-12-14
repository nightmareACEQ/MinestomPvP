package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.ModeSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import com.pvpclient.util.CombatUtil;
import com.pvpclient.util.EnchantUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/** Shared implementation for focused, data-backed combat indicators. */
public class CombatInsightModule extends Module {
    public enum Metric {
        WIND_CHARGE_AWARE, WIND_CHARGE_TIMING, LAUNCH_ANALYSIS, WIND_CHARGE_INVENTORY,
        STUN_SLAM, STUN_SLAM_TIMING, STUN_SLAM_ANALYSIS, WIND_CHARGE_INDICATORS,
        MACE_MECHANICS, FALL_DISTANCE, MACE_CRIT, SMASH_INFO, DAMAGE_CALC,
        MACE_EQUIPMENT, MACE_TRAINING, MACE_INDICATORS, PEARL_ASSIST, POTION_ASSIST,
        KNOCKBACK_INFO, ARMOR_INFO, PROJECTILE_INFO, TARGET_MOVEMENT, POSITIONING,
        WEAPON_ATTRIBUTES, REACH_INSPECTOR, ATTRIBUTE_INSPECT, RANGE_INFO
    }

    private final Metric metric;
    private final NumberSetting threshold = registerSetting(new NumberSetting(
            "Threshold", "Feature-specific alert or timing threshold", 3.0, 0.0, 20.0, 0.5));
    private final NumberSetting scanRange = registerSetting(new NumberSetting(
            "Scan range", "Distance used for target and inventory awareness", 6.0, 1.0, 24.0, 0.5));
    private final ModeSetting detail = registerSetting(new ModeSetting(
            "Detail", "Information density", "Compact", List.of("Compact", "Detailed")));
    private final BooleanSetting showEstimate = registerSetting(new BooleanSetting(
            "Show estimate", "Show vanilla-derived estimates where applicable", true));
    private String summary = "Waiting for world";

    public CombatInsightModule(String name, String description, Metric metric) {
        super(name, description, ModuleCategory.COMBAT);
        this.metric = metric;
    }

    @Override
    protected void onTick(Minecraft client) {
        if (client.player == null || client.level == null) {
            summary = "Waiting for world";
            return;
        }
        var player = client.player;
        LivingEntity target = CombatState.get().getTarget();
        double distance = target == null ? -1 : target.distanceTo(player);
        ItemStack hand = player.getMainHandItem();
        switch (metric) {
            case WIND_CHARGE_AWARE -> summary = "Wind charges " + count(player, Items.WIND_CHARGE) + (target != null && target.getDeltaMovement().y > threshold.getValue() ? " · target launched" : "");
            case WIND_CHARGE_TIMING -> summary = target == null ? "No target" : String.format("Target %.1fm · vertical %.2f", distance, target.getDeltaMovement().y);
            case LAUNCH_ANALYSIS -> summary = target == null ? "No target" : String.format("Launch velocity %.2f / %.2f / %.2f", target.getDeltaMovement().x, target.getDeltaMovement().y, target.getDeltaMovement().z);
            case WIND_CHARGE_INVENTORY -> summary = "Charges " + count(player, Items.WIND_CHARGE) + " · hotbar " + countHotbar(player, Items.WIND_CHARGE);
            case STUN_SLAM -> summary = String.format("Axe window %dms · fall %.1fm", CombatState.get().stunSlamWindowRemainingMs((long) (threshold.getValue() * 1000)), CombatState.get().getFallDistance());
            case STUN_SLAM_TIMING -> summary = target == null ? "No target" : String.format("Window %dms · target %.1fm", CombatState.get().stunSlamWindowRemainingMs((long) (threshold.getValue() * 1000)), distance);
            case STUN_SLAM_ANALYSIS -> summary = String.format("Slam %d/%d", CombatState.get().getStunSlamSuccesses(), CombatState.get().getStunSlamAttempts());
            case WIND_CHARGE_INDICATORS -> summary = String.format("Charges %d · fall %.1fm", count(player, Items.WIND_CHARGE), CombatState.get().getFallDistance());
            case MACE_MECHANICS -> summary = hand.is(Items.MACE) ? "Mace · Density " + EnchantUtil.density(hand) + " · Breach " + EnchantUtil.breach(hand) + " · Wind Burst " + EnchantUtil.windBurst(hand) : "Hold mace for analysis";
            case FALL_DISTANCE -> summary = String.format("Fall %.2fm · crit %s", CombatState.get().getFallDistance(), CombatState.get().getFallDistance() > 0 ? "possible" : "no");
            case MACE_CRIT -> summary = hand.is(Items.MACE) ? String.format("Mace ready · fall %.1fm", CombatState.get().getFallDistance()) : "Mace not held";
            case SMASH_INFO -> summary = hand.is(Items.MACE) ? String.format("Smash window · fall %.1fm · Density %d", CombatState.get().getFallDistance(), EnchantUtil.density(hand)) : "Mace not held";
            case DAMAGE_CALC -> {
                double damage = CombatUtil.estimateMeleeDamage(player);
                summary = showEstimate.getValue() ? String.format("Base melee estimate %.1f", damage) : "Damage estimate hidden";
            }
            case MACE_EQUIPMENT -> summary = "Mace " + count(player, Items.MACE) + " · Density " + EnchantUtil.density(hand) + " · Breach " + EnchantUtil.breach(hand);
            case MACE_TRAINING -> summary = String.format("Mace practice · hits %d · best combo %d", CombatState.get().getTotalHits(), CombatState.get().getBestCombo());
            case MACE_INDICATORS -> summary = String.format("Fall %.1fm · mace %s", CombatState.get().getFallDistance(), hand.is(Items.MACE) ? "ready" : "not held");
            case PEARL_ASSIST -> summary = "Pearls " + count(player, Items.ENDER_PEARL) + " · target " + (target == null ? "none" : String.format("%.1fm", distance));
            case POTION_ASSIST -> summary = client.player.getActiveEffects().size() + " active effects · health " + String.format("%.1f", player.getHealth());
            case KNOCKBACK_INFO -> summary = target == null ? "No target" : String.format("Target velocity %.2f blocks/tick", target.getDeltaMovement().length());
            case ARMOR_INFO -> summary = String.format("Armor %.0f · toughness %.1f", CombatUtil.armorPoints(player), CombatUtil.toughness(player));
            case PROJECTILE_INFO -> summary = "Pearls " + count(player, Items.ENDER_PEARL) + " · charges " + count(player, Items.WIND_CHARGE);
            case TARGET_MOVEMENT -> summary = target == null ? "No target" : String.format("Speed %.2f · horizontal %.2f", target.getDeltaMovement().length(), Math.sqrt(target.getDeltaMovement().x * target.getDeltaMovement().x + target.getDeltaMovement().z * target.getDeltaMovement().z));
            case POSITIONING -> summary = target == null ? "No target" : String.format("Range %.1fm · vertical delta %.1fm", distance, target.getY() - player.getY());
            case WEAPON_ATTRIBUTES -> summary = String.format("Attack %.1f · held %s", player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE), hand.isEmpty() ? "empty" : hand.getDisplayName().getString());
            case REACH_INSPECTOR -> summary = target == null ? "No target · client melee reach is server-dependent" : String.format("Target %.2fm · vanilla hitbox checks apply", distance);
            case ATTRIBUTE_INSPECT -> summary = String.format("Attack %.1f · armor %.0f · toughness %.1f", player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE), CombatUtil.armorPoints(player), CombatUtil.toughness(player));
            case RANGE_INFO -> summary = target == null ? "No target" : String.format("%.2fm / %.1fm configured", distance, scanRange.getValue());
        }
        if (target != null && distance > scanRange.getValue() && detail.is("Detailed")) {
            summary += " · outside scan range";
        }
    }

    private static int count(net.minecraft.client.player.LocalPlayer player, net.minecraft.world.item.Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    private static int countHotbar(net.minecraft.client.player.LocalPlayer player, net.minecraft.world.item.Item item) {
        int total = 0;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    @Override public String getStatusText() { return summary; }
    public String summary() { return summary; }
}
