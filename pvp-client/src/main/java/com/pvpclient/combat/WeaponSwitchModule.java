package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.KeybindSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

/**
 * Weapon switching helper: dedicated keybinds for sword / axe / mace / shield
 * hotbar slots. Pressing a key switches to the first matching item.
 */
public class WeaponSwitchModule extends Module {
    private final KeybindSetting swordKey = registerSetting(
            new KeybindSetting("Sword key", "Switch to sword", GLFW.GLFW_KEY_UNKNOWN));
    private final KeybindSetting axeKey = registerSetting(
            new KeybindSetting("Axe key", "Switch to axe", GLFW.GLFW_KEY_UNKNOWN));
    private final KeybindSetting maceKey = registerSetting(
            new KeybindSetting("Mace key", "Switch to mace", GLFW.GLFW_KEY_UNKNOWN));
    private final KeybindSetting shieldKey = registerSetting(
            new KeybindSetting("Shield key", "Switch to shield", GLFW.GLFW_KEY_UNKNOWN));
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
        if (client.player == null || !isEnabled()) return;
        int[] keys = {swordKey.getValue(), axeKey.getValue(), maceKey.getValue(), shieldKey.getValue()};
        for (int key : keys) {
            if (key == GLFW.GLFW_KEY_UNKNOWN) continue;
            boolean down = GLFW.glfwGetKey(client.getWindow().getHandle(), key) == GLFW.GLFW_PRESS;
            boolean wasDown = actionKeyDown.getOrDefault(key, false);
            if (down && !wasDown) handleKey(key);
            actionKeyDown.put(key, down);
        }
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
            ItemStack stack = player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem().toString().contains(keyword)) {
                player.getInventory().selectedSlot = i;
                return;
            }
        }
    }
}
