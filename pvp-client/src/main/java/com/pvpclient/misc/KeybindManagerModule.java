package com.pvpclient.misc;

import com.pvpclient.PvPClient;
import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import net.minecraft.client.MinecraftClient;

/** Reports configured module hotkeys; per-module bindings are persisted by ConfigManager. */
public final class KeybindManagerModule extends Module {
    private int boundCount;
    public KeybindManagerModule() { super("KeybindManager", "Audit and manage module keybinds in the ClickGUI", ModuleCategory.MISC); }
    @Override protected void onTick(MinecraftClient client) {
        if (PvPClient.getInstance() == null || PvPClient.getInstance().getModuleManager() == null) return;
        boundCount = (int) PvPClient.getInstance().getModuleManager().getModules().stream().filter(m -> m.getKeybind().isBound()).count();
    }
    public int getBoundCount() { return boundCount; }
    public String summary() { return boundCount + " module keybinds assigned"; }
    @Override public String getStatusText() { return summary(); }
}
