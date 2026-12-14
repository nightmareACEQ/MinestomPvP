package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.util.CombatState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Shield status detection: is the target blocking, how long have they been
 * blocking, shield durability, and whether their shield is disabled.
 */
public class ShieldStatusModule extends Module {
    private final BooleanSetting showDurability = registerSetting(
            new BooleanSetting("Show durability", "Include shield durability in the summary", true));

    private boolean targetBlocking;
    private long blockDurationMs;
    private int shieldDurability = -1;
    private boolean shieldDisabled;

    public ShieldStatusModule() {
        super("ShieldStatus", "Target shield blocking/disable detection", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(Minecraft client) {
        LivingEntity target = CombatState.get().getTarget();
        if (target == null) {
            targetBlocking = false;
            shieldDisabled = false;
            shieldDurability = -1;
            return;
        }
        targetBlocking = target.isBlocking();
        blockDurationMs = CombatState.get().getTargetBlockDurationMs();
        ItemStack offhand = target.getItemBySlot(EquipmentSlot.OFFHAND);
        if (offhand.is(Items.SHIELD)) {
            shieldDurability = offhand.getMaxDamage() - offhand.getDamageValue();
        } else {
            shieldDurability = -1;
        }
        shieldDisabled = !targetBlocking && CombatState.get().getLastAxeHitMs() > 0
                && System.currentTimeMillis() - CombatState.get().getLastAxeHitMs() < 1600;
    }

    public boolean isTargetBlocking() {
        return targetBlocking;
    }

    public boolean isShieldDisabled() {
        return shieldDisabled;
    }

    public String summary() {
        if (shieldDisabled) {
            return "Shield DISABLED";
        }
        if (targetBlocking) {
            StringBuilder builder = new StringBuilder("Blocking " + blockDurationMs + "ms");
            if (showDurability.getValue() && shieldDurability >= 0) {
                builder.append(" dur " + shieldDurability);
            }
            return builder.toString();
        }
        return "No shield block";
    }
    @Override public String getStatusText() { return summary(); }
}
