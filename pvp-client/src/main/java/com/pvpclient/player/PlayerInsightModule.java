package com.pvpclient.player;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import com.pvpclient.util.CombatUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Player-category telemetry modules share sampling code but each reports a distinct data set. */
public class PlayerInsightModule extends Module {
    public enum Metric { PLAYER, TARGET, INVENTORY, COMBAT, EQUIPMENT, STATS }
    private final Metric metric;
    private final NumberSetting alertThreshold = registerSetting(new NumberSetting("Alert threshold", "Low-resource or health threshold", 6, 0, 40, 1));
    private final BooleanSetting includeOffhand = registerSetting(new BooleanSetting("Include offhand", "Include offhand in equipment and inventory information", true));
    private String summary = "Waiting for player";
    protected PlayerInsightModule(String name, String description, Metric metric) { super(name, description, ModuleCategory.PLAYER); this.metric = metric; }

    @Override protected void onTick(Minecraft client) {
        var player = client.player;
        if (player == null) { summary = "Waiting for player"; return; }
        var target = CombatState.get().getTarget();
        switch (metric) {
            case PLAYER -> summary = String.format("HP %.1f/%.1f · absorption %.1f · armor %.0f", player.getHealth(), player.getMaxHealth(), player.getAbsorptionAmount(), CombatUtil.armorPoints(player));
            case TARGET -> summary = target == null ? "No target" : String.format("%s · %.1f HP · %.1fm", target.getDisplayName().getString(), target.getHealth(), target.distanceTo(player));
            case INVENTORY -> {
                int empty = 0;
                for (int i = 0; i < player.getInventory().getContainerSize(); i++) if (player.getInventory().getItem(i).isEmpty()) empty++;
                summary = "Empty slots " + empty + " · selected " + player.getMainHandItem().getDisplayName().getString();
                if (empty <= alertThreshold.getInt()) summary += " · nearly full";
            }
            case COMBAT -> summary = target == null ? "Not in tracked combat" : String.format("Target %s · combo %d · hit %dms ago", target.getDisplayName().getString(), CombatState.get().getComboHits(), Math.max(0, System.currentTimeMillis() - CombatState.get().getLastHitMs()));
            case EQUIPMENT -> {
                int remaining = 0; int pieces = 0;
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                for (EquipmentSlot slot : slots) { ItemStack stack = player.getItemBySlot(slot); if (!stack.isEmpty()) { pieces++; if (stack.isDamageableItem()) remaining += stack.getMaxDamage() - stack.getDamageValue(); } }
                summary = "Armor " + pieces + "/4 · durability " + remaining + (includeOffhand.getValue() ? " · offhand " + player.getOffhandItem().getDisplayName().getString() : "");
            }
            case STATS -> summary = String.format("Hits %d · misses %d · best combo %d · accuracy %.0f%%", CombatState.get().getTotalHits(), CombatState.get().getTotalMisses(), CombatState.get().getBestCombo(), CombatState.get().getTotalHits() + CombatState.get().getTotalMisses() == 0 ? 0 : 100.0 * CombatState.get().getTotalHits() / (CombatState.get().getTotalHits() + CombatState.get().getTotalMisses()));
        }
    }
    @Override public String getStatusText() { return summary; }
    public String summary() { return summary; }
}
