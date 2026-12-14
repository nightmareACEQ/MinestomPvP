package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.ModeSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import com.pvpclient.util.EnchantUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.List;

/**
 * Weapon selection: picks the best sword/axe/mace in the hotbar by estimated
 * damage and switches to it when fighting. Optional shield in offhand.
 */
public class WeaponSelectModule extends Module {
    private final ModeSetting prefer = registerSetting(
            new ModeSetting("Prefer", "Weapon preference", "Highest damage", List.of("Highest damage", "Sword", "Axe", "Mace")));
    private final NumberSetting switchRange = registerSetting(
            new NumberSetting("Switch range", "Switch weapons within this distance", 4.5, 2.0, 8.0, 0.5));
    private final BooleanSetting onlyWhenFighting = registerSetting(
            new BooleanSetting("Only when fighting", "Only switch while a target is in range", true));

    public WeaponSelectModule() {
        super("WeaponSelect", "Automatic best-weapon selection", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        LivingEntity target = CombatState.get().getTarget();
        boolean fighting = target != null && target.distanceTo(player) <= switchRange.getValue();
        if (onlyWhenFighting.getValue() && !fighting) {
            return;
        }
        int bestSlot = findBestSlot(player);
        if (bestSlot >= 0 && bestSlot != player.getInventory().selectedSlot) {
            player.getInventory().selectedSlot = bestSlot;
        }
    }

    private int findBestSlot(ClientPlayerEntity player) {
        int bestSlot = -1;
        double bestDamage = -1.0;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isEmpty() || !isWeapon(stack)) {
                continue;
            }
            if (!prefer.is("Highest damage") && !matchesPreference(stack)) {
                continue;
            }
            double damage = estimateDamage(stack);
            if (damage > bestDamage) {
                bestDamage = damage;
                bestSlot = i;
            }
        }
        return bestSlot;
    }

    private boolean isWeapon(ItemStack stack) {
        var item = stack.getItem();
        return item == Items.NETHERITE_SWORD || item == Items.DIAMOND_SWORD || item == Items.IRON_SWORD
                || item == Items.STONE_SWORD || item == Items.NETHERITE_AXE || item == Items.DIAMOND_AXE
                || item == Items.IRON_AXE || item == Items.STONE_AXE || item == Items.MACE;
    }

    private boolean matchesPreference(ItemStack stack) {
        var item = stack.getItem();
        return switch (prefer.getValue()) {
            case "Sword" -> item.toString().contains("sword");
            case "Axe" -> item.toString().contains("axe");
            case "Mace" -> item == Items.MACE;
            default -> true;
        };
    }

    @Override public String getStatusText() {
        var player = MinecraftClient.getInstance().player;
        return player == null ? "Waiting for player" : "Held " + player.getMainHandStack().getName().getString() + " · " + prefer.getValue();
    }

    private double estimateDamage(ItemStack stack) {
        double base = switch (stack.getItem().toString()) {
            case "minecraft:netherite_sword" -> 8.0;
            case "minecraft:diamond_sword" -> 7.0;
            case "minecraft:iron_sword" -> 6.0;
            case "minecraft:stone_sword" -> 5.0;
            case "minecraft:netherite_axe" -> 10.0;
            case "minecraft:diamond_axe" -> 9.0;
            case "minecraft:iron_axe" -> 8.0;
            case "minecraft:stone_axe" -> 7.0;
            case "minecraft:mace" -> 7.0;
            default -> 1.0;
        };
        return base + 1.0 + 0.5 * EnchantUtil.sharpness(stack);
    }

}
