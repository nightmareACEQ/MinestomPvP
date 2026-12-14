package com.pvpclient.hud;

import com.pvpclient.PvPClient;
import com.pvpclient.config.Theme;
import com.pvpclient.render.TargetHudModule;
import com.pvpclient.util.CombatState;
import com.pvpclient.util.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

/**
 * Compact, customizable target HUD: name, health bar, absorption, armor items,
 * distance and status. Position/size/colors come from the TargetHud module.
 */
public class TargetHud extends HudElement {
    public TargetHud() {
        super("target_hud", "Target HUD", 300, 200);
    }

    @Override
    public boolean shouldRender() {
        TargetHudModule module = module();
        return module != null && module.isEnabled() && CombatState.get().getTarget() != null;
    }

    @Override
    public void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer textRenderer = client.textRenderer;
        Theme theme = PvPClient.getInstance().getConfigManager().getTheme();
        TargetHudModule module = module();
        LivingEntity target = CombatState.get().getTarget();
        if (module == null || target == null) {
            return;
        }

        int width = (int) (module.getWidth().getValue() * getScale());
        int height = (int) (module.getHeight().getValue() * getScale());
        setSize(width, height);

        RenderUtil.drawShadow(context, getX(), getY(), width, height, 6.0f);
        RenderUtil.drawRoundedRect(context, getX(), getY(), width, height, 6.0f, theme.getPanelBackground());
        RenderUtil.drawRoundedBorder(context, getX(), getY(), width, height, 6.0f, theme.getPanelBorder());

        String name = target.getName().getString();
        RenderUtil.drawText(context, textRenderer, name, getX() + 6, getY() + 5, theme.getTextPrimary());

        float healthFraction = target.getMaxHealth() > 0 ? target.getHealth() / target.getMaxHealth() : 0.0f;
        int barX = getX() + 6;
        int barY = getY() + 16;
        int barWidth = width - 12;
        int barHeight = 5;
        context.fill(barX, barY, barX + barWidth, barY + barHeight, 0xFF2A2A36);
        int fillWidth = (int) (barWidth * healthFraction);
        int healthColor = healthFraction > 0.25f ? module.getAccent().getValue() : 0xFFF87171;
        if (fillWidth > 0) {
            context.fill(barX, barY, barX + fillWidth, barY + barHeight, healthColor);
        }
        String healthText = String.format("%.1f", target.getHealth());
        RenderUtil.drawText(context, textRenderer, healthText, barX + barWidth - textRenderer.getWidth(healthText), barY - 8, theme.getTextSecondary());

        int armorY = barY + barHeight + 5;
        if (module.showArmor()) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
            int armorX = getX() + 6;
            for (EquipmentSlot slot : slots) {
                ItemStack stack = target.getEquippedStack(slot);
                if (!stack.isEmpty()) context.drawItem(stack, armorX, armorY);
                armorX += 18;
            }
        }
        if (module.showDistance()) {
            String info = String.format("%.1fm", target.distanceTo(client.player));
            if (target.isBlocking()) info += "  Blocking";
            else if (CombatState.get().isTargetTrapped()) info += "  Trapped";
            else if (target.isSprinting()) info += "  Sprinting";
            RenderUtil.drawText(context, textRenderer, info, getX() + 6, armorY + (module.showArmor() ? 18 : 7), theme.getTextSecondary());
        }
    }

    private TargetHudModule module() {
        var module = PvPClient.getInstance().getModuleManager().getByName("TargetHud");
        return module instanceof TargetHudModule targetHud ? targetHud : null;
    }
}
