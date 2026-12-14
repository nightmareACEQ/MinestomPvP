package com.pvpclient.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.AxeItem;

/**
 * Central combat telemetry shared by all combat modules: current target, fall
 * distance, last-hit timing, combo tracking and stun-slam windows. Modules read
 * from here instead of duplicating tracking code.
 */
public final class CombatState {
    private static final CombatState INSTANCE = new CombatState();

    public static CombatState get() {
        return INSTANCE;
    }

    private LivingEntity target;
    private long lastHitMs;
    private long lastAttackMs;
    private LivingEntity pendingAttackTarget;
    private float pendingAttackHealth;
    private long pendingAttackDeadlineMs;
    private boolean pendingStunSlam;
    private int comboHits;
    private long comboStartMs;
    private int bestCombo;
    private int totalHits;
    private int totalMisses;
    private float fallDistance;
    private double lastY;
    private long lastAxeHitMs;
    private int stunSlamAttempts;
    private int stunSlamSuccesses;
    private int stunwebAttempts;
    private int stunwebSuccesses;
    private boolean targetWasBlocking;
    private long targetBlockStartMs;
    private boolean targetTrapped;
    private long targetTrapStartMs;
    private double lastTargetDistance = Double.MAX_VALUE;
    private float lastTargetHealth = -1.0f;
    private long lastTargetDamageMs;
    private double lastDamageDealt;
    private long sessionStartMs = System.currentTimeMillis();

    public void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        double y = player.getY();
        if (player.isOnGround()) {
            fallDistance = 0.0f;
        } else if (y < lastY) {
            fallDistance += (float) (lastY - y);
        }
        lastY = y;

        if (target != null && (target.isRemoved() || target.getHealth() <= 0.0f)) {
            setTarget(null);
            comboHits = 0;
        }
        if (comboHits > 0 && System.currentTimeMillis() - lastHitMs > 3000) {
            comboHits = 0;
        }
        long now = System.currentTimeMillis();
        if (pendingAttackTarget != null) {
            if (pendingAttackTarget.isRemoved() || pendingAttackTarget.getHealth() < pendingAttackHealth) {
                if (pendingAttackTarget.getHealth() < pendingAttackHealth) {
                    onHit(pendingAttackTarget);
                    if (pendingStunSlam) onStunSlamSuccess();
                }
                pendingAttackTarget = null;
                pendingStunSlam = false;
            } else if (now >= pendingAttackDeadlineMs) {
                totalMisses++;
                pendingAttackTarget = null;
                pendingStunSlam = false;
            }
        }
        if (target != null) {
            double distance = target.distanceTo(player);
            if (lastTargetHealth > 0 && target.getHealth() < lastTargetHealth) {
                lastTargetDamageMs = System.currentTimeMillis();
                lastDamageDealt = lastTargetHealth - target.getHealth();
            }
            lastTargetDistance = distance;
            lastTargetHealth = target.getHealth();
            boolean blocking = target.isBlocking();
            if (blocking && !targetWasBlocking) {
                targetBlockStartMs = System.currentTimeMillis();
            }
            targetWasBlocking = blocking;
            boolean trapped = CombatUtil.isInCobweb(client.world, target);
            if (trapped && !targetTrapped) {
                targetTrapStartMs = System.currentTimeMillis();
            }
            targetTrapped = trapped;
        } else {
            targetWasBlocking = false;
            targetTrapped = false;
            lastTargetHealth = -1.0f;
            lastTargetDistance = Double.MAX_VALUE;
        }
    }

    public void onAttack() {
        lastAttackMs = System.currentTimeMillis();
    }

    /** Records a client attack attempt; hit/miss is approximated only by later observed health state. */
    public void onAttack(LivingEntity attemptedTarget, ItemStack heldItem) {
        long now = System.currentTimeMillis();
        if (pendingAttackTarget != null) {
            if (pendingAttackTarget.getHealth() < pendingAttackHealth) {
                onHit(pendingAttackTarget);
                if (pendingStunSlam) onStunSlamSuccess();
            } else totalMisses++;
            pendingAttackTarget = null;
            pendingStunSlam = false;
        }
        lastAttackMs = now;
        if (heldItem != null && heldItem.getItem() instanceof AxeItem) lastAxeHitMs = now;
        if (attemptedTarget == null) return;
        setTarget(attemptedTarget);
        pendingAttackTarget = attemptedTarget;
        pendingAttackHealth = attemptedTarget.getHealth();
        pendingAttackDeadlineMs = now + 1000L;
        pendingStunSlam = heldItem != null && heldItem.isOf(Items.MACE)
                && lastAxeHitMs > 0 && now - lastAxeHitMs <= 1800L;
        if (pendingStunSlam) stunSlamAttempts++;
    }

    public void onAttack(LivingEntity attemptedTarget) {
        onAttack(attemptedTarget, ItemStack.EMPTY);
    }

    public void onHit(LivingEntity hitTarget) {
        long now = System.currentTimeMillis();
        if (hitTarget != target) {
            setTarget(hitTarget);
            comboHits = 0;
            comboStartMs = now;
        }
        if (now - lastHitMs < 3000) {
            comboHits++;
        } else {
            comboHits = 1;
            comboStartMs = now;
        }
        bestCombo = Math.max(bestCombo, comboHits);
        totalHits++;
        lastHitMs = now;
    }

    public void onMiss() {
        totalMisses++;
    }

    public void onAxeHit() {
        lastAxeHitMs = System.currentTimeMillis();
    }

    public void onStunSlamAttempt() {
        stunSlamAttempts++;
    }

    public void onStunSlamSuccess() {
        stunSlamSuccesses++;
    }

    public void onStunwebAttempt() {
        stunwebAttempts++;
    }

    public void onStunwebSuccess() {
        stunwebSuccesses++;
    }

    public void setTarget(LivingEntity target) {
        if (this.target != target) {
            targetWasBlocking = false;
            targetTrapped = false;
            targetBlockStartMs = 0;
            targetTrapStartMs = 0;
            lastTargetHealth = target == null ? -1.0f : target.getHealth();
            lastTargetDistance = Double.MAX_VALUE;
        }
        this.target = target;
    }

    public LivingEntity getTarget() {
        return target;
    }

    public long getLastHitMs() {
        return lastHitMs;
    }

    public long getLastAttackMs() {
        return lastAttackMs;
    }

    public int getComboHits() {
        return comboHits;
    }

    public long getComboStartMs() {
        return comboStartMs;
    }

    public int getBestCombo() {
        return bestCombo;
    }

    public int getTotalHits() {
        return totalHits;
    }

    public int getTotalMisses() {
        return totalMisses;
    }

    public float getFallDistance() {
        return fallDistance;
    }

    public long getLastAxeHitMs() {
        return lastAxeHitMs;
    }

    public long stunSlamWindowRemainingMs(long windowMs) {
        return Math.max(0L, windowMs - (System.currentTimeMillis() - lastAxeHitMs));
    }

    public int getStunSlamAttempts() {
        return stunSlamAttempts;
    }

    public int getStunSlamSuccesses() {
        return stunSlamSuccesses;
    }

    public double getStunSlamSuccessRate() {
        return stunSlamAttempts == 0 ? 0.0 : (double) stunSlamSuccesses / stunSlamAttempts;
    }

    public int getStunwebAttempts() {
        return stunwebAttempts;
    }

    public int getStunwebSuccesses() {
        return stunwebSuccesses;
    }

    public double getStunwebSuccessRate() {
        return stunwebAttempts == 0 ? 0.0 : (double) stunwebSuccesses / stunwebAttempts;
    }

    public boolean isTargetBlocking() {
        return targetWasBlocking;
    }

    public long getTargetBlockDurationMs() {
        return targetWasBlocking ? System.currentTimeMillis() - targetBlockStartMs : 0L;
    }

    public boolean isTargetTrapped() {
        return targetTrapped;
    }

    public long getTargetTrapDurationMs() {
        return targetTrapped ? System.currentTimeMillis() - targetTrapStartMs : 0L;
    }

    public double getLastTargetDistance() {
        return lastTargetDistance;
    }

    public long getLastTargetDamageMs() {
        return lastTargetDamageMs;
    }

    public double getLastDamageDealt() {
        return lastDamageDealt;
    }

    public long getSessionDurationMs() {
        return System.currentTimeMillis() - sessionStartMs;
    }

    public void resetSession() {
        sessionStartMs = System.currentTimeMillis();
        comboHits = 0;
        bestCombo = 0;
        totalHits = 0;
        totalMisses = 0;
        stunSlamAttempts = 0;
        stunSlamSuccesses = 0;
        stunwebAttempts = 0;
        stunwebSuccesses = 0;
    }
}
