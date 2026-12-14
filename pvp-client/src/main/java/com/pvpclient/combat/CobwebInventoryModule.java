package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Cobweb inventory awareness: total cobweb count, hotbar count and low-stock
 * warnings. It reports inventory state but does not move items automatically.
 */
public class CobwebInventoryModule extends Module {
    private final NumberSetting lowStock = registerSetting(
            new NumberSetting("Low stock", "Warn when cobwebs drop below this", 8, 0, 64, 1));
    private int totalCobwebs;
    private int hotbarCobwebs;
    private boolean low;

    public CobwebInventoryModule() {
        super("CobwebInventory", "Cobweb stock count, hotbar count and low-stock warning", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) {
            return;
        }
        var inventory = player.getInventory();
        totalCobwebs = 0;
        hotbarCobwebs = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(Items.COBWEB)) {
                totalCobwebs += stack.getCount();
                if (i < 9) {
                    hotbarCobwebs += stack.getCount();
                }
            }
        }
        low = totalCobwebs < lowStock.getValue();
    }

    public int getTotalCobwebs() {
        return totalCobwebs;
    }

    public boolean isLow() {
        return low;
    }

    public String summary() {
        return "Cobwebs " + totalCobwebs + " (hotbar " + hotbarCobwebs + ")" + (low ? " LOW" : "");
    }
    @Override public String getStatusText() { return summary(); }
}
