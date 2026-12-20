package autosand;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.Set;

public class AutoSandOrders implements ClientModInitializer {

    public enum Mode {
        OFF,
        SAND_DIRT_GRASS
    }

    public static Mode currentMode = Mode.SAND_DIRT_GRASS;

    private static final Set<Block> TARGET_BLOCKS = Set.of(
        Blocks.SAND,
        Blocks.RED_SAND,
        Blocks.DIRT,
        Blocks.COARSE_DIRT,
        Blocks.PODZOL,
        Blocks.ROOTED_DIRT,
        Blocks.GRASS_BLOCK
      );

    private static final int RANGE = 4;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    public static boolean isTargetBlock(BlockState state) {
        return TARGET_BLOCKS.contains(state.getBlock());
    }

    private void onClientTick(MinecraftClient client) {
        if (currentMode == Mode.OFF) {
            return;
        }
        ClientPlayerEntity player = client.player;
        ClientWorld world = client.world;
        if (player == null || world == null || client.interactionManager == null) {
            return;
        }

        BlockPos playerPos = player.getBlockPos();
        for (int dx = -RANGE; dx <= RANGE; dx++) {
            for (int dy = -2; dy <= 3; dy++) {
                for (int dz = -RANGE; dz <= RANGE; dz++) {
                    BlockPos pos = playerPos.add(dx, dy, dz);
                    BlockState state = world.getBlockState(pos);
                    if (isTargetBlock(state)) {
                        double distSq = player.squaredDistanceTo(
                            pos.getX() + 0.5,
                            pos.getY() + 0.5,
                            pos.getZ() + 0.5
                        );
                        if (distSq <= (RANGE * RANGE)) {
                            client.interactionManager.updateBlockBreakingProgress(pos, Directio.n.UP);
                              player.swingHand(Hand.MAIN_HAND);
                            return;
                                                    }
                    }
                }
            }
        }
    }
}
