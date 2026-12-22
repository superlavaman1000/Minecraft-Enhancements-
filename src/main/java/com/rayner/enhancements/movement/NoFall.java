package com.rayner.enhancements.movement;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Clears fall distance right before landing on a solid block. The value is not
 * zeroed outright; a small random remainder is kept so the client-side fall
 * counter never reads as perfectly clean.
 */
public final class NoFall extends Module {

    private static final double MIN_FALL = 0.6D;
    private static final double RESIDUAL_MIN = 0.02D;
    private static final double RESIDUAL_MAX = 0.12D;

    public NoFall() {
        super("NoFall", "Removes fall damage on landing.", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        if (player.onGround() || player.fallDistance < MIN_FALL) {
            return;
        }
        if (player.getDeltaMovement().y > 0.0D) {
            return;
        }
        BlockPos below = BlockPos.containing(player.getX(), player.getY() - 0.5D, player.getZ());
        BlockState state = mc.level.getBlockState(below);
        if (!state.isSolid() || state.isAir()) {
            return;
        }
        player.fallDistance = RESIDUAL_MIN + Util.nextRandom() * (RESIDUAL_MAX - RESIDUAL_MIN);
    }
}