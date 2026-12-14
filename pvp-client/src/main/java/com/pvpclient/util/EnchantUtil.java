package com.pvpclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;

/**
 * Enchantment lookup helper for 1.21 component-based enchantments.
 */
public final class EnchantUtil {
    private EnchantUtil() {
    }

    public static int getLevel(ItemStack stack, ResourceKey<Enchantment> key) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) {
            return 0;
        }
        var entry = client.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getHolder(key);
        if (entry.isEmpty()) {
            return 0;
        }
        ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null) {
            enchantments = ItemEnchantments.EMPTY;
        }
        return enchantments.getLevel(entry.get());
    }

    public static boolean has(ItemStack stack, ResourceKey<Enchantment> key) {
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

    public static Holder<Enchantment> entry(ResourceKey<Enchantment> key) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) {
            return null;
        }
        return client.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getHolder(key).orElse(null);
    }
}
