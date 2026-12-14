package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import com.pvpclient.util.CombatUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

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
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.interactionManager == null) {
            return;
        }
        if (System.currentTimeMillis() - lastPlaceMs < cooldownMs.getValue()) {
            return;
        }
        LivingEntity target = CombatState.get().getTarget();
        if (target == null || target.distanceTo(player) > range.getValue()) {
            return;
        }
        if (CombatUtil.isInCobweb(client.world, target)) {
            return;
        }
        if (onlyWhenTargetMoving.getValue() && target.getVelocity().lengthSquared() < 0.001) {
            return;
        }
        BlockPos feet = target.getBlockPos();
        if (!client.world.getBlockState(feet).isAir()) {
            return;
        }
        int cobwebSlot = findCobweb(player);
        if (cobwebSlot < 0) {
            return;
        }
        if (!autoSelectCobweb.getValue() && !player.getMainHandStack().isOf(Items.COBWEB)) return;
        if (autoSelectCobweb.getValue() && cobwebSlot != player.getInventory().selectedSlot) {
            previousSlot = player.getInventory().selectedSlot;
            player.getInventory().selectedSlot = cobwebSlot;
            player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(cobwebSlot));
        }
        BlockPos below = feet.down();
        if (!client.world.getBlockState(below).isSolidBlock(client.world, below)) {
            restoreSlot(player);
            return;
        }
        BlockHitResult hit = new BlockHitResult(feet.toCenterPos(), Direction.UP, below, false);
        client.interactionManager.interactBlock(player, Hand.MAIN_HAND, hit);
        player.swingHand(Hand.MAIN_HAND);
        lastPlaceMs = System.currentTimeMillis();
        CombatState.get().onStunwebAttempt();
        restoreSlot(player);
    }

    private void restoreSlot(ClientPlayerEntity player) {
        if (autoSelectCobweb.getValue() && previousSlot >= 0) {
            player.getInventory().selectedSlot = previousSlot;
            player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(previousSlot));
            previousSlot = -1;
        }
    }

    private int findCobweb(ClientPlayerEntity player) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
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
