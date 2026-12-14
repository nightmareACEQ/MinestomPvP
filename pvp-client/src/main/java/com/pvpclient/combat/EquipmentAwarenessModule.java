package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.util.CombatState;
import com.pvpclient.util.EnchantUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Target equipment awareness: armor pieces, durability, Protection levels and
 * held weapon. Feeds the Target Info HUD.
 */
public class EquipmentAwarenessModule extends Module {
    private final BooleanSetting showEnchantments = registerSetting(
            new BooleanSetting("Show enchantments", "Include Protection levels in the summary", true));

    private String summary = "No target";

    public EquipmentAwarenessModule() {
        super("EquipmentAwareness", "Target armor, durability and enchantments", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(Minecraft client) {
        LivingEntity target = CombatState.get().getTarget();
        if (target == null) {
            summary = "No target";
            return;
        }
        StringBuilder builder = new StringBuilder();
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int totalProtection = 0;
        int totalDurability = 0;
        int pieces = 0;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = target.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                pieces++;
                totalProtection += EnchantUtil.protection(stack);
                if (stack.isDamageableItem()) {
                    totalDurability += stack.getMaxDamage() - stack.getDamageValue();
                }
            }
        }
        builder.append("Armor ").append(pieces).append("/4");
        if (showEnchantments.getValue()) {
            builder.append(" Prot ").append(totalProtection);
        }
        builder.append(" Dur ").append(totalDurability);
        ItemStack held = target.getMainHandItem();
        if (!held.isEmpty()) {
            builder.append(" | ").append(held.getDisplayName().getString());
        }
        summary = builder.toString();
    }

    public String summary() {
        return summary;
    }
    @Override public String getStatusText() { return summary(); }
}
