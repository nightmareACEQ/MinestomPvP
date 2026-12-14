package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;

/**
 * Cobweb placement assistance: highlights the best placement block (target
 * feet, predicted feet, or behind the target) and reports placement validity.
 */
public class CobwebAssistModule extends Module {
    private final NumberSetting predictBlocks = registerSetting(
            new NumberSetting("Predict blocks", "Blocks of movement to predict ahead", 1.0, 0.0, 4.0, 0.5));
    private final BooleanSetting showValidity = registerSetting(
            new BooleanSetting("Show validity", "Include placement validity in the summary", true));

    private BlockPos bestBlock;
    private boolean valid;

    public CobwebAssistModule() {
        super("CobwebAssist", "Best cobweb placement block assistance", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(Minecraft client) {
        LocalPlayer player = client.player;
        LivingEntity target = CombatState.get().getTarget();
        if (player == null || client.level == null || target == null) {
            bestBlock = null;
            valid = false;
            return;
        }
        var velocity = target.getDeltaMovement();
        double predictedX = target.getX() + velocity.x * predictBlocks.getValue();
        double predictedZ = target.getZ() + velocity.z * predictBlocks.getValue();
        bestBlock = new BlockPos((int) Math.floor(predictedX), target.blockPosition().getY(), (int) Math.floor(predictedZ));
        valid = client.level.getBlockState(bestBlock).isAir()
                && client.level.getBlockState(bestBlock.down()).isSolidBlock(client.level, bestBlock.down())
                && bestBlock.getSquaredDistance(player.blockPosition()) <= 36;
    }

    public BlockPos getBestBlock() {
        return bestBlock;
    }

    public boolean isValid() {
        return valid;
    }

    public String summary() {
        if (bestBlock == null) {
            return "No target";
        }
        StringBuilder builder = new StringBuilder("Block " + bestBlock.toShortString());
        if (showValidity.getValue()) {
            builder.append(valid ? " valid" : " blocked");
        }
        return builder.toString();
    }
    @Override public String getStatusText() { return summary(); }
}
