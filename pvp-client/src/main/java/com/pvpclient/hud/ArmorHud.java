package com.pvpclient.hud;

import com.pvpclient.PvPClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Worn armor + held items with durability bars.
 */
public class ArmorHud extends HudElement {
    public ArmorHud() {
        super("armor", "Armor", 10, 330);
    }

    @Override
    public boolean shouldRender() {
        var client = PvPClient.getInstance();
        return Minecraft.getInstance().player != null && client != null
                && client.getModuleManager().getByName("EquipmentInfo").isEnabled();
    }

    @Override
    public void render(GuiGraphicsExtractor context) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null) {
            return;
        }
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int width = slots.length * 18 + 4;
        int height = 24;
        setSize(width, height);
        int x = getX() + 2;
        int y = getY() + 2;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                context.drawItem(stack, x, y);
                if (stack.isDamageableItem()) {
                    float fraction = 1.0f - (float) stack.getDamageValue() / stack.getMaxDamage();
                    int barWidth = 16;
                    int barX = x;
                    int barY = y + 17;
                    context.fill(barX, barY, barX + barWidth, barY + 2, 0xFF2A2A36);
                    int fill = (int) (barWidth * fraction);
                    if (fill > 0) {
                        context.fill(barX, barY, barX + fill, barY + 2, fraction > 0.5f ? 0xFF4ADE80 : 0xFFFBBF24);
                    }
                }
            }
            x += 18;
        }
    }
}
