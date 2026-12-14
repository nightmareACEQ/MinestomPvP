package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.KeybindSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * Weapon switching helper: dedicated keybinds for sword / axe / mace / shield
 * hotbar slots. Pressing a key switches to the first matching item.
 */
public class WeaponSwitchModule extends Module {
    private final KeybindSetting swordKey = registerSetting(
            new KeybindSetting("Sword key", "Switch to sword", -1));
    private final KeybindSetting axeKey = registerSetting(
            new KeybindSetting("Axe key", "Switch to axe", -1));
    private final KeybindSetting maceKey = registerSetting(
            new KeybindSetting("Mace key", "Switch to mace", -1));
    private final KeybindSetting shieldKey = registerSetting(
            new KeybindSetting("Shield key", "Switch to shield", -1));
    private final Map<Integer, Boolean> actionKeyDown = new HashMap<>();

    public WeaponSwitchModule() {
        super("WeaponSwitch", "Keybind weapon switching (sword/axe/mace/shield)", ModuleCategory.COMBAT);
    }

    public boolean handleKey(int keyCode) {
        if (!isEnabled()) {
            return false;
        }
        if (swordKey.matches(keyCode)) {
            switchTo("sword");
            return true;
        }
        if (axeKey.matches(keyCode)) {
            switchTo("axe");
            return true;
        }
        if (maceKey.matches(keyCode)) {
            switchTo("mace");
            return true;
        }
        if (shieldKey.matches(keyCode)) {
            switchTo("shield");
            return true;
        }
        return false;
    }

    public void pollKeys(Minecraft client) {
        // Key mappings are polled by Fabric's client key mapping API.
    }

    @Override public String getStatusText() {
        return "Sword/axe/mace/shield binds configured";
    }

    private void switchTo(String keyword) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem().toString().contains(keyword)) {
                player.getInventory().setSelectedSlot(i);
                return;
            }
        }
    }
}
