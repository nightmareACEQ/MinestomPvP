package com.pvpclient.hud;

import com.pvpclient.PvPClient;
import com.pvpclient.config.Theme;
import com.pvpclient.player.PotionTimerModule;
import com.pvpclient.potion.PotionTracker;
import com.pvpclient.util.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.Comparator;
import java.util.List;

/**
 * Compact potion timer HUD: effect name, amplifier and remaining duration.
 * Position, size, color, sorting and visible effects are configurable.
 */
public class PotionTimerHud extends HudElement {
    public PotionTimerHud() {
        super("potion_timer", "Potion Timer", 10, 10);
    }

    @Override
    public boolean shouldRender() {
        PotionTimerModule module = module();
        return module != null && module.isEnabled() && !PotionTracker.get().getCurrentEffects().isEmpty();
    }

    @Override
    public void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer textRenderer = client.textRenderer;
        Theme theme = PvPClient.getInstance().getConfigManager().getTheme();
        PotionTimerModule module = module();
        if (module == null) {
            return;
        }

        List<PotionTracker.EffectInfo> effects = PotionTracker.get().getCurrentEffects().stream()
                .filter(effect -> module.isEffectVisible(effect.key()))
                .filter(effect -> effect.harmful() ? module.showHarmful() : module.showBeneficial())
                .sorted(comparator(module))
                .toList();

        int lineHeight = (int) (9 * getScale()) + 2;
        int width = 0;
        for (PotionTracker.EffectInfo effect : effects) {
            String label = label(effect);
            width = Math.max(width, textRenderer.getWidth(label) + 10);
        }
        int height = effects.size() * lineHeight + 4;
        setSize(width, height);

        RenderUtil.drawRoundedRect(context, getX(), getY(), width, height, 5.0f, theme.getPanelBackground());
        int cursorY = getY() + 3;
        for (PotionTracker.EffectInfo effect : effects) {
            int color = effect.durationSeconds() <= module.getWarningThresholdSeconds(effect.key())
                    ? 0xFFF87171 : theme.getTextPrimary();
            RenderUtil.drawText(context, textRenderer, label(effect), getX() + 5, cursorY, color);
            cursorY += lineHeight;
        }
    }

    private Comparator<PotionTracker.EffectInfo> comparator(PotionTimerModule module) {
        return switch (module.getSortMode()) {
            case "Longest" -> Comparator.comparingInt(effect -> -effect.durationTicks());
            case "Alphabetical" -> Comparator.comparing(PotionTracker.EffectInfo::displayName);
            default -> Comparator.comparingInt(PotionTracker.EffectInfo::durationTicks);
        };
    }

    private String label(PotionTracker.EffectInfo effect) {
        String amplifier = effect.amplifier() > 0 ? " " + (effect.amplifier() + 1) : "";
        return effect.displayName() + amplifier + " " + effect.formattedDuration();
    }

    private PotionTimerModule module() {
        var module = PvPClient.getInstance().getModuleManager().getByName("PotionTimer");
        return module instanceof PotionTimerModule potionTimer ? potionTimer : null;
    }
}
