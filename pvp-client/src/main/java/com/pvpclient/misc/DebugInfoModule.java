package com.pvpclient.misc;

import com.pvpclient.PvPClient;
import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;

/** Compact client, world and PvPClient state diagnostics. */
public final class DebugInfoModule extends Module {
    private final BooleanSetting showCoordinates = registerSetting(new BooleanSetting("Coordinates", "Include local coordinates in diagnostic output", false));
    private String summary = "No world";
    public DebugInfoModule() { super("DebugInfo", "Compact diagnostics for client and module state", ModuleCategory.MISC); }
    @Override protected void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null) { summary = "No world"; return; }
        int count = PvPClient.getInstance() == null ? 0 : PvPClient.getInstance().getModuleManager().getModules().size();
        summary = "Dimension " + client.world.getRegistryKey().getValue() + " · modules " + count;
        if (showCoordinates.getValue()) summary += String.format(" · %.1f %.1f %.1f", client.player.getX(), client.player.getY(), client.player.getZ());
    }
    public String summary() { return summary; }
    @Override public String getStatusText() { return summary(); }
}
