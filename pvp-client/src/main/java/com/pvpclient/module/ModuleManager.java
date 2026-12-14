package com.pvpclient.module;

import com.pvpclient.combat.*;
import com.pvpclient.misc.*;
import com.pvpclient.movement.*;
import com.pvpclient.player.*;
import com.pvpclient.render.*;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import org.lwjgl.glfw.GLFW;

/**
 * Registers every module. Keep this list in sync with docs/MODULES.md.
 */
public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private final Map<ModuleCategory, List<Module>> byCategory = new EnumMap<>(ModuleCategory.class);
    private final Map<Module, Boolean> keyWasDown = new HashMap<>();

    public ModuleManager() {
        for (ModuleCategory category : ModuleCategory.values()) {
            byCategory.put(category, new ArrayList<>());
        }
        registerAll();
    }

    private void register(Module module) {
        modules.add(module);
        byCategory.get(module.getCategory()).add(module);
    }

    private void registerAll() {
        // Combat (priority category — see docs/MODULES.md)
        register(new AutoCritModule());
        register(new CritInfoModule());
        register(new AttackCooldownModule());
        register(new ComboAssistModule());
        register(new HitTimingModule());
        register(new TargetSelectModule());
        register(new WeaponSelectModule());
        register(new SwordAnalysisModule());
        register(new AutoShieldDisableModule());
        register(new ShieldStatusModule());
        register(new AxeTimingModule());
        register(new ShieldAnalysisModule());
        register(new WeaponSwitchModule());
        register(new CooldownTrackModule());
        register(new ShieldIndicatorModule());
        register(new EquipmentAwarenessModule());
        register(new AutoStunwebModule());
        register(new StunwebTimingModule());
        register(new CobwebAssistModule());
        register(new CobwebDetectModule());
        register(new CobwebInventoryModule());
        register(new StunwebAnalysisModule());
        register(new CobwebVisualizeModule());
        register(new WindChargeAwareModule());
        register(new WindChargeTimingModule());
        register(new LaunchAnalysisModule());
        register(new WindChargeInventoryModule());
        register(new StunSlamModule());
        register(new StunSlamTimingModule());
        register(new StunSlamAnalysisModule());
        register(new WindChargeIndicatorsModule());
        register(new MaceMechanicsModule());
        register(new FallDistanceModule());
        register(new MaceCritModule());
        register(new SmashInfoModule());
        register(new DamageCalcModule());
        register(new MaceEquipmentModule());
        register(new MaceTrainingModule());
        register(new MaceIndicatorsModule());
        register(new PearlAssistModule());
        register(new PotionAssistModule());
        register(new KnockbackInfoModule());
        register(new ArmorInfoModule());
        register(new ProjectileInfoModule());
        register(new TargetMovementModule());
        register(new PositioningModule());
        register(new WeaponAttributesModule());
        register(new ReachInspectorModule());
        register(new AttributeInspectModule());
        register(new RangeInfoModule());

        // Movement
        register(new AutoSprintModule());
        register(new SprintStatusModule());
        register(new WTappingModule());
        register(new STappingModule());
        register(new SprintResetModule());
        register(new SpeedDisplayModule());
        register(new JumpInfoModule());
        register(new MovementStatsModule());

        // Render
        register(new TargetHudModule());
        register(new CustomCrosshairModule());
        register(new PotionTimerModule());
        register(new ModuleIndicatorsModule());
        register(new CombatIndicatorsModule());
        register(new ThemeColorsModule());
        register(new HudEditorModule());
        register(new GuiScaleModule());

        // Player
        register(new PlayerInfoModule());
        register(new TargetInfoModule());
        register(new PotionWarningsModule());
        register(new InventoryAwarenessModule());
        register(new CombatStatusModule());
        register(new EquipmentInfoModule());
        register(new PlayerStatsModule());
        register(new EffectTrackerModule());

        // Misc
        register(new ConfigManagerModule());
        register(new ThemeManagerModule());
        register(new KeybindManagerModule());
        register(new ModuleSearchModule());
        register(new ProfileManagerModule());
        register(new NotificationsModule());
        register(new DebugInfoModule());
        register(new PerformanceStatsModule());
    }

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getByCategory(ModuleCategory category) {
        return byCategory.get(category);
    }

    public Module getByName(String name) {
        for (Module module : modules) {
            if (module.getName().equalsIgnoreCase(name)) {
                return module;
            }
        }
        return null;
    }

    public List<Module> search(String query) {
        if (query == null || query.isBlank()) {
            return modules;
        }
        String lower = query.toLowerCase();
        List<Module> results = new ArrayList<>();
        for (Module module : modules) {
            if (module.getName().toLowerCase().contains(lower)
                    || module.getDescription().toLowerCase().contains(lower)
                    || module.getCategory().getDisplayName().toLowerCase().contains(lower)) {
                results.add(module);
            }
        }
        return results;
    }

    public void tick(MinecraftClient client) {
        for (Module module : modules) {
            module.tick(client);
        }
    }

    /** Edge-triggered custom module hotkeys, polled once per client tick. */
    public void tickKeybinds(MinecraftClient client) {
        if (client.getWindow() == null) return;
        for (Module module : modules) {
            int key = module.getKeybind().getValue();
            boolean down = key != GLFW.GLFW_KEY_UNKNOWN
                    && GLFW.glfwGetKey(client.getWindow().getHandle(), key) == GLFW.GLFW_PRESS;
            boolean wasDown = keyWasDown.getOrDefault(module, false);
            if (down && !wasDown && client.currentScreen == null) module.toggle();
            keyWasDown.put(module, down);
            if (client.currentScreen == null && module instanceof WeaponSwitchModule weaponSwitch) weaponSwitch.pollKeys(client);
        }
    }

    /** Retained for callers that receive discrete key events. */
    public void handleKeyPress(int keyCode) {
        for (Module module : modules) {
            if (module.getKeybind().matches(keyCode)) module.toggle();
        }
    }
}
