package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/**
 * Auto shield disable: when the target is blocking, switches to an axe in the
 * hotbar so the next hit disables their shield (axe hits disable shields).
 */
public class AutoShieldDisableModule extends Module {
    private final NumberSetting range = registerSetting(
            new NumberSetting("Range", "Only switch within this distance", 4.5, 2.0, 8.0, 0.5));
    private final BooleanSetting requireCooldown = registerSetting(
            new BooleanSetting("Require cooldown", "Only switch when attack cooldown is ready", true));
    private final BooleanSetting switchBack = registerSetting(
            new BooleanSetting("Switch back", "Switch back to the previous slot after disabling", true));

    private int previousSlot = -1;
    private boolean switched;

    public AutoShieldDisableModule() {
        super("AutoShieldDisable", "Switches to an axe to disable blocking shields", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        LivingEntity target = CombatState.get().getTarget();
        if (target == null || target.distanceTo(player) > range.getValue()) {
            if (switched && switchBack.getValue() && previousSlot >= 0) {
                player.getInventory().selectedSlot = previousSlot;
                switched = false;
            }
            return;
        }
        if (!target.isBlocking()) {
            if (switched && switchBack.getValue() && previousSlot >= 0) {
                player.getInventory().selectedSlot = previousSlot;
                switched = false;
            }
            return;
        }
        if (requireCooldown.getValue() && player.getAttackCooldownProgress(0.5f) < 0.9f) {
            return;
        }
        if (isAxe(player.getMainHandStack())) {
            return;
        }
        int axeSlot = findAxe(player);
        if (axeSlot >= 0) {
            previousSlot = player.getInventory().selectedSlot;
            player.getInventory().selectedSlot = axeSlot;
            switched = true;
        }
    }

    private boolean isAxe(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem().toString().contains("axe");
    }

    private int findAxe(ClientPlayerEntity player) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(Items.NETHERITE_AXE) || stack.isOf(Items.DIAMOND_AXE)
                    || stack.isOf(Items.IRON_AXE) || stack.isOf(Items.STONE_AXE)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    protected void onDisable() {
        var player = MinecraftClient.getInstance().player;
        if (switched && player != null && previousSlot >= 0) player.getInventory().selectedSlot = previousSlot;
        switched = false;
        previousSlot = -1;
    }

    @Override public String getStatusText() {
        return switched ? "Axe selected · waiting for your attack" : CombatState.get().getTarget() != null && CombatState.get().isTargetBlocking() ? "Target blocking · ready" : "Waiting for blocking target";
    }
}
