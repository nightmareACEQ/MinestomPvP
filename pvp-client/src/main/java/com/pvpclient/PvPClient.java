package com.pvpclient;

import com.pvpclient.combat.AutoCritModule;
import com.pvpclient.config.ConfigManager;
import com.pvpclient.gui.ClickGuiScreen;
import com.pvpclient.hud.HudManager;
import com.pvpclient.hud.PotionTimerHud;
import com.pvpclient.hud.TargetHud;
import com.pvpclient.hud.PlayerHealthHud;
import com.pvpclient.hud.ArmorHud;
import com.pvpclient.hud.CooldownHud;
import com.pvpclient.hud.CombatStatsHud;
import com.pvpclient.hud.ModuleIndicatorsHud;
import com.pvpclient.hud.NotificationsHud;
import com.pvpclient.hud.CustomCrosshairHud;
import com.pvpclient.knowledge.KnowledgeManager;
import com.pvpclient.kits.KitManager;
import com.pvpclient.module.ModuleManager;
import com.pvpclient.potion.PotionTracker;
import com.pvpclient.util.CombatState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PvPClient entrypoint. Wires together modules, config, HUD, knowledge and kits.
 * Target: Minecraft 1.21.1, Fabric Loader 0.16.x, Fabric API 0.102.x, Java 21.
 */
public class PvPClient implements ClientModInitializer {
    public static final String MOD_ID = "pvpclient";
    public static final Logger LOGGER = LoggerFactory.getLogger("PvPClient");

    private static PvPClient instance;

    private ModuleManager moduleManager;
    private ConfigManager configManager;
    private KnowledgeManager knowledgeManager;
    private KitManager kitManager;
    private KeyMapping clickGuiKey;

    @Override
    public void onInitializeClient() {
        instance = this;
        moduleManager = new ModuleManager();
        registerHudElements();
        configManager = new ConfigManager();
        knowledgeManager = new KnowledgeManager();
        kitManager = new KitManager();

        configManager.init();
        knowledgeManager.init();
        kitManager.init();

        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.pvpclient.clickgui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.pvpclient"));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (player == Minecraft.getInstance().player) {
                if (entity instanceof LivingEntity living) {
                    var autoCrit = moduleManager.getByName("AutoCrit");
                    if (autoCrit instanceof AutoCritModule crit && crit.onAttackAttempt(Minecraft.getInstance(), living)) {
                        return InteractionResult.FAIL;
                    }
                    CombatState.get().setTarget(living);
                    CombatState.get().onAttack(living, player.getMainHandStack());
                }
            }
            return InteractionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> HudManager.render(drawContext, tickCounter.getTickDelta(false)));

        LOGGER.info("PvPClient initialized ({} modules)", moduleManager.getModules().size());
    }

    private void registerHudElements() {
        HudManager.register(new PotionTimerHud());
        HudManager.register(new TargetHud());
        HudManager.register(new PlayerHealthHud());
        HudManager.register(new ArmorHud());
        HudManager.register(new CooldownHud());
        HudManager.register(new CombatStatsHud());
        HudManager.register(new ModuleIndicatorsHud());
        HudManager.register(new NotificationsHud());
        HudManager.register(new CustomCrosshairHud());
    }

    private void onTick(Minecraft client) {
        if (clickGuiKey.wasPressed()) {
            if (client.currentScreen == null) {
                client.setScreen(new ClickGuiScreen());
            } else if (client.currentScreen instanceof ClickGuiScreen) {
                client.setScreen(null);
            }
        }
        CombatState.get().tick(client);
        PotionTracker.get().tick(client);
        moduleManager.tick(client);
        moduleManager.tickKeybinds(client);
        configManager.tick();
    }

    public static PvPClient getInstance() {
        return instance;
    }

    public ModuleManager getModuleManager() {
        return moduleManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public KnowledgeManager getKnowledgeManager() {
        return knowledgeManager;
    }

    public KitManager getKitManager() {
        return kitManager;
    }
}
