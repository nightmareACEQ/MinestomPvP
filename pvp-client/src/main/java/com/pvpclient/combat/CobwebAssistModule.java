package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;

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
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        LivingEntity target = CombatState.get().getTarget();
        if (player == null || client.world == null || target == null) {
            bestBlock = null;
            valid = false;
            return;
        }
        var velocity = target.getVelocity();
        double predictedX = target.getX() + velocity.x * predictBlocks.getValue();
        double predictedZ = target.getZ() + velocity.z * predictBlocks.getValue();
        bestBlock = new BlockPos((int) Math.floor(predictedX), target.getBlockPos().getY(), (int) Math.floor(predictedZ));
        valid = client.world.getBlockState(bestBlock).isAir()
                && client.world.getBlockState(bestBlock.down()).isSolidBlock(client.world, bestBlock.down())
                && bestBlock.getSquaredDistance(player.getBlockPos()) <= 36;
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
