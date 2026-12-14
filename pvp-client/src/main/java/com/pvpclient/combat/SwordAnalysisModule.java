package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.util.EnchantUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;

/**
 * Sword combat analysis: attack damage, attack speed, DPS, Sharpness,
 * Fire Aspect, Sweeping Edge and cooldown time for the held sword.
 */
public class SwordAnalysisModule extends Module {
    private final BooleanSetting showDps = registerSetting(
            new BooleanSetting("Show DPS", "Include damage-per-second in the summary", true));

    private double damage;
    private double speed;
    private double dps;
    private int sharpness;
    private int fireAspect;
    private int sweepingEdge;
    private boolean holdingSword;

    public SwordAnalysisModule() {
        super("SwordAnalysis", "Sword damage, speed, DPS and enchantments", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        ItemStack held = player.getMainHandStack();
        holdingSword = !held.isEmpty() && held.getItem().toString().contains("sword");
        if (!holdingSword) {
            return;
        }
        damage = player.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE);
        speed = player.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_SPEED);
        sharpness = EnchantUtil.sharpness(held);
        fireAspect = EnchantUtil.fireAspect(held);
        sweepingEdge = EnchantUtil.getLevel(held, net.minecraft.enchantment.Enchantments.SWEEPING_EDGE);
        double effectiveDamage = damage + 1.0 + 0.5 * sharpness;
        double attacksPerSecond = (speed + 4.0) / 20.0;
        dps = effectiveDamage * attacksPerSecond;
    }

    public boolean isHoldingSword() {
        return holdingSword;
    }

    public String summary() {
        if (!holdingSword) {
            return "No sword held";
        }
        StringBuilder builder = new StringBuilder(String.format("DMG %.1f SPD %.1f", damage, speed));
        if (showDps.getValue()) {
            builder.append(String.format(" DPS %.1f", dps));
        }
        if (sharpness > 0) {
            builder.append(" Sharp " + sharpness);
        }
        if (fireAspect > 0) {
            builder.append(" Fire " + fireAspect);
        }
        if (sweepingEdge > 0) {
            builder.append(" Sweep " + sweepingEdge);
        }
        return builder.toString();
    }
    @Override public String getStatusText() { return summary(); }
}
