package com.pvpclient.misc;

import com.pvpclient.PvPClient;
import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.StringSetting;
import net.minecraft.client.MinecraftClient;

/** Search index for all registered modules, reusable by the ClickGUI. */
public final class ModuleSearchModule extends Module {
    private final StringSetting query = registerSetting(new StringSetting("Query", "Search module names and descriptions", "", 64));
    private int resultCount;
    public ModuleSearchModule() { super("ModuleSearch", "Search registered module names and descriptions", ModuleCategory.MISC); }
    @Override protected void onTick(MinecraftClient client) {
        var instance = PvPClient.getInstance();
        resultCount = instance == null ? 0 : instance.getModuleManager().search(query.getValue()).size();
    }
    public StringSetting getQuery() { return query; }
    public int getResultCount() { return resultCount; }
}
