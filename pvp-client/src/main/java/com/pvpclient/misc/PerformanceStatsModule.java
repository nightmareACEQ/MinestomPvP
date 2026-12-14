package com.pvpclient.misc;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;

/** Runtime memory and FPS sampler; no profiling hooks or packet inspection. */
public final class PerformanceStatsModule extends Module {
    private final BooleanSetting showMemory = registerSetting(new BooleanSetting("Show memory", "Include JVM used and allocated memory", true));
    private String summary = "Waiting for client";
    public PerformanceStatsModule() { super("PerformanceStats", "Client FPS and JVM memory diagnostics", ModuleCategory.MISC); }
    @Override protected void onTick(MinecraftClient client) {
        Runtime runtime = Runtime.getRuntime();
        long used = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
        long allocated = runtime.totalMemory() / (1024 * 1024);
        summary = "FPS " + client.getCurrentFps();
        if (showMemory.getValue()) summary += " · heap " + used + "/" + allocated + " MiB";
    }
    public String summary() { return summary; }
    @Override public String getStatusText() { return summary(); }
}
