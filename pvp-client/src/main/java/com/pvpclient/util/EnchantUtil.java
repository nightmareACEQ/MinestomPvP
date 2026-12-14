package com.pvpclient.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;

/**
 * Enchantment lookup helper for 1.21 component-based enchantments.
 */
public final class EnchantUtil {
    private EnchantUtil() {
    }

    public static int getLevel(ItemStack stack, RegistryKey<Enchantment> key) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return 0;
        }
        var entry = client.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(key);
        if (entry.isEmpty()) {
            return 0;
        }
        ItemEnchantmentsComponent enchantments = stack.get(DataComponentTypes.ENCHANTMENTS);
        if (enchantments == null) {
            enchantments = ItemEnchantmentsComponent.DEFAULT;
        }
        return enchantments.getLevel(entry.get());
    }

    public static boolean has(ItemStack stack, RegistryKey<Enchantment> key) {
        return getLevel(stack, key) > 0;
    }

    public static int sharpness(ItemStack stack) {
        return getLevel(stack, Enchantments.SHARPNESS);
    }

    public static int protection(ItemStack stack) {
        return getLevel(stack, Enchantments.PROTECTION);
    }

    public static int density(ItemStack stack) {
        return getLevel(stack, Enchantments.DENSITY);
    }

    public static int breach(ItemStack stack) {
        return getLevel(stack, Enchantments.BREACH);
    }

    public static int windBurst(ItemStack stack) {
        return getLevel(stack, Enchantments.WIND_BURST);
    }

    public static int knockback(ItemStack stack) {
        return getLevel(stack, Enchantments.KNOCKBACK);
    }

    public static int fireAspect(ItemStack stack) {
        return getLevel(stack, Enchantments.FIRE_ASPECT);
    }

    public static int unbreaking(ItemStack stack) {
        return getLevel(stack, Enchantments.UNBREAKING);
    }

    public static int mending(ItemStack stack) {
        return getLevel(stack, Enchantments.MENDING);
    }

    public static RegistryEntry<Enchantment> entry(RegistryKey<Enchantment> key) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return null;
        }
        return client.world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(key).orElse(null);
    }
}
