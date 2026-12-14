package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.ModeSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import com.pvpclient.util.CombatUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

import java.util.List;

/**
 * Critical-hit automation. Modes:
 * - Jump: jumps before attacking so the hit lands while falling.
 * - Packet: sends a small position packet to fake fall distance (server-side crit).
 * - Hybrid: jumps, and uses packets only when jumping is not possible.
 */
public class AutoCritModule extends Module {
    private final ModeSetting mode = registerSetting(
            new ModeSetting("Mode", "Crit method", "Jump", List.of("Jump", "Packet", "Hybrid")));
    private final NumberSetting minFall = registerSetting(
            new NumberSetting("Min fall", "Minimum fall distance before attacking", 0.1, 0.0, 2.0, 0.05));
    private final NumberSetting cooldownThreshold = registerSetting(
            new NumberSetting("Cooldown", "Only crit when attack cooldown is above this", 0.9, 0.0, 1.0, 0.05));
    private final BooleanSetting onlyWithSword = registerSetting(
            new BooleanSetting("Sword only", "Only automate crits with swords/maces", true));
    private final BooleanSetting requireTarget = registerSetting(
            new BooleanSetting("Require target", "Only jump when a target is in range", true));
    private final BooleanSetting stopSprint = registerSetting(
            new BooleanSetting("Stop sprint", "Temporarily stop sprinting for a vanilla jump critical", true));

    private LivingEntity queuedTarget;
    private boolean resumeSprint;
    private long queuedSinceMs;
    private boolean replayingAttack;

    public AutoCritModule() {
        super("AutoCrit", "Automates critical hits (jump / packet / hybrid)", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) return;
        if (queuedTarget == null) return;
        if (!isEnabled() || queuedTarget.isRemoved() || queuedTarget.getHealth() <= 0
                || queuedTarget.distanceTo(player) > 4.5 || System.currentTimeMillis() - queuedSinceMs > 1800) {
            queuedTarget = null;
            restoreSprint(player);
            return;
        }
        float fallDistance = CombatState.get().getFallDistance();
        if (CombatUtil.canCrit(player, fallDistance) && fallDistance >= minFall.getValue()
                && player.getAttackCooldownProgress(0.5f) >= cooldownThreshold.getValue()) {
            LivingEntity target = queuedTarget;
            queuedTarget = null;
            replayingAttack = true;
            try {
                client.interactionManager.attackEntity(player, target);
                player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
            } finally {
                replayingAttack = false;
                restoreSprint(player);
            }
        }
    }

    /** Returns true only when the vanilla attack should be delayed for a jump. */
    public boolean onAttackAttempt(MinecraftClient client, LivingEntity target) {
        ClientPlayerEntity player = client.player;
        if (!isEnabled() || replayingAttack || player == null || target == null || client.world == null) return false;
        if (onlyWithSword.getValue() && !isCritWeapon(player)) return false;
        if (requireTarget.getValue() && target.distanceTo(player) > 4.5) return false;
        if (player.getAttackCooldownProgress(0.5f) < cooldownThreshold.getValue()) return false;
        if ((mode.is("Jump") || mode.is("Hybrid")) && player.isOnGround()) {
            queuedTarget = target;
            queuedSinceMs = System.currentTimeMillis();
            if (stopSprint.getValue() && player.isSprinting()) {
                resumeSprint = true;
                player.setSprinting(false);
            }
            player.jump();
            return true;
        }
        if (mode.is("Packet") && !CombatUtil.canCrit(player, CombatState.get().getFallDistance())) {
            sendCritPackets(player);
        }
        return false;
    }

    @Override
    protected void onDisable() {
        queuedTarget = null;
        replayingAttack = false;
        restoreSprint(MinecraftClient.getInstance().player);
    }

    private void restoreSprint(ClientPlayerEntity player) {
        if (resumeSprint && player != null && clientForwardHeld()) player.setSprinting(true);
        resumeSprint = false;
    }

    private boolean clientForwardHeld() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.options != null && client.options.forwardKey.isPressed();
    }

    private boolean isCritWeapon(ClientPlayerEntity player) {
        var item = player.getMainHandStack().getItem();
        return item == net.minecraft.item.Items.NETHERITE_SWORD
                || item == net.minecraft.item.Items.DIAMOND_SWORD
                || item == net.minecraft.item.Items.IRON_SWORD
                || item == net.minecraft.item.Items.STONE_SWORD
                || item == net.minecraft.item.Items.MACE;
    }

    private void sendCritPackets(ClientPlayerEntity player) {
        double y = player.getY();
        player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                player.getX(), y + 0.0625, player.getZ(), false));
        player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                player.getX(), y, player.getZ(), false));
        player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                player.getX(), y + 0.011, player.getZ(), false));
        player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                player.getX(), y, player.getZ(), false));
    }

    public ModeSetting getMode() {
        return mode;
    }

    @Override public String getStatusText() {
        if (queuedTarget != null) return "Jump queued · " + Math.max(0, 1800 - (System.currentTimeMillis() - queuedSinceMs)) + "ms";
        return "Mode " + mode.getValue() + " · packet mode may be server/anti-cheat sensitive";
    }
}
