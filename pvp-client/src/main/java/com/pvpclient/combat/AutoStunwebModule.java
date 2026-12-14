package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import com.pvpclient.util.CombatUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * Auto stunweb: places a cobweb at the target's feet when the target is in
 * range, moving predictably and not already trapped. Uses the vanilla block
 * placement interaction (no packets beyond normal use).
 */
public class AutoStunwebModule extends Module {
    private final NumberSetting range = registerSetting(
            new NumberSetting("Range", "Place when the target is within this distance", 4.0, 2.0, 6.0, 0.5));
    private final NumberSetting cooldownMs = registerSetting(
            new NumberSetting("Cooldown", "Minimum ms between placements", 800, 200, 5000, 100));
    private final BooleanSetting onlyWhenTargetMoving = registerSetting(
            new BooleanSetting("Only when moving", "Only place while the target is moving", false));
    private final BooleanSetting autoSelectCobweb = registerSetting(
            new BooleanSetting("Auto-select", "Switch to a cobweb in the hotbar automatically", true));

    private long lastPlaceMs;
    private int previousSlot = -1;

    public AutoStunwebModule() {
        super("AutoStunweb", "Places a cobweb at the target's feet to stun them", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null || client.interactionManager == null) {
            return;
        }
        if (System.currentTimeMillis() - lastPlaceMs < cooldownMs.getValue()) {
            return;
        }
        LivingEntity target = CombatState.get().getTarget();
        if (target == null || target.distanceTo(player) > range.getValue()) {
            return;
        }
        if (CombatUtil.isInCobweb(client.level, target)) {
            return;
        }
        if (onlyWhenTargetMoving.getValue() && target.getDeltaMovement().lengthSquared() < 0.001) {
            return;
        }
        BlockPos feet = target.blockPosition();
        if (!client.level.getBlockState(feet).isAir()) {
            return;
        }
        int cobwebSlot = findCobweb(player);
        if (cobwebSlot < 0) {
            return;
        }
        if (!autoSelectCobweb.getValue() && !player.getMainHandItem().isOf(Items.COBWEB)) return;
        if (autoSelectCobweb.getValue() && cobwebSlot != player.getInventory().selectedSlot) {
            previousSlot = player.getInventory().selectedSlot;
            player.getInventory().selectedSlot = cobwebSlot;
            player.networkHandler.sendPacket(new ServerboundSetCarriedItemPacket(cobwebSlot));
        }
        BlockPos below = feet.down();
        if (!client.level.getBlockState(below).isSolidBlock(client.level, below)) {
            restoreSlot(player);
            return;
        }
        BlockHitResult hit = new BlockHitResult(feet.toCenterPos(), Direction.UP, below, false);
        client.interactionManager.interactBlock(player, InteractionHand.MAIN_HAND, hit);
        player.swingHand(InteractionHand.MAIN_HAND);
        lastPlaceMs = System.currentTimeMillis();
        CombatState.get().onStunwebAttempt();
        restoreSlot(player);
    }

    private void restoreSlot(LocalPlayer player) {
        if (autoSelectCobweb.getValue() && previousSlot >= 0) {
            player.getInventory().selectedSlot = previousSlot;
            player.networkHandler.sendPacket(new ServerboundSetCarriedItemPacket(previousSlot));
            previousSlot = -1;
        }
    }

    private int findCobweb(LocalPlayer player) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.isOf(Items.COBWEB)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    protected void onDisable() {
        previousSlot = -1;
    }

    @Override public String getStatusText() {
        return "Cooldown " + Math.max(0, cooldownMs.getInt() - (int) (System.currentTimeMillis() - lastPlaceMs)) + "ms · last " + (lastPlaceMs == 0 ? "never" : "placed");
    }
}
