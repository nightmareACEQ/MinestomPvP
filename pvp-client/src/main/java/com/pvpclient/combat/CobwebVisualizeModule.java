package com.pvpclient.combat;

import com.pvpclient.module.Module;
import com.pvpclient.module.ModuleCategory;
import com.pvpclient.setting.BooleanSetting;
import com.pvpclient.setting.NumberSetting;
import com.pvpclient.util.CombatState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

/**
 * Cobweb interaction visualization: lists nearby cobwebs, the best placement
 * block and the target trap state in the Combat Indicators HUD.
 */
public class CobwebVisualizeModule extends Module {
    private final NumberSetting scanRadius = registerSetting(
            new NumberSetting("Scan radius", "Blocks to scan for cobwebs", 8, 3, 16, 1));
    private final NumberSetting scanInterval = registerSetting(
            new NumberSetting("Scan interval", "Ticks between local block scans", 5, 1, 20, 1));
    private final BooleanSetting showBestBlock = registerSetting(
            new BooleanSetting("Show best block", "Include the best placement block", true));

    private final List<BlockPos> nearbyCobwebs = new ArrayList<>();
    private int ticksUntilScan;

    public CobwebVisualizeModule() {
        super("CobwebVisualize", "Nearby cobwebs and trap visualization", ModuleCategory.COMBAT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) {
            nearbyCobwebs.clear();
            ticksUntilScan = 0;
            return;
        }
        if (ticksUntilScan-- > 0) return;
        ticksUntilScan = scanInterval.getInt() - 1;
        nearbyCobwebs.clear();
        BlockPos center = player.getBlockPos();
        int radius = scanRadius.getInt();
        for (int x = -radius; x <= radius; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (x * x + z * z > radius * radius) continue;
                    BlockPos pos = center.add(x, y, z);
                    if (client.world.getBlockState(pos).isOf(net.minecraft.block.Blocks.COBWEB)) {
                        nearbyCobwebs.add(pos.toImmutable());
                    }
                }
            }
        }
    }

    public List<BlockPos> getNearbyCobwebs() {
        return nearbyCobwebs;
    }

    public String summary() {
        StringBuilder builder = new StringBuilder("Cobwebs " + nearbyCobwebs.size());
        if (!nearbyCobwebs.isEmpty()) {
            BlockPos nearest = nearbyCobwebs.stream().min(java.util.Comparator.comparingDouble(pos -> pos.getSquaredDistance(net.minecraft.client.MinecraftClient.getInstance().player.getBlockPos()))).orElseThrow();
            builder.append(" nearest ").append(nearest.toShortString());
        }
        if (showBestBlock.getValue() && CombatState.get().getTarget() != null) {
            builder.append(" · target feet ").append(CombatState.get().getTarget().getBlockPos().toShortString());
        }
        if (CombatState.get().isTargetTrapped()) builder.append(" TRAPPED");
        return builder.toString();
    }
    @Override public String getStatusText() { return summary(); }
}
