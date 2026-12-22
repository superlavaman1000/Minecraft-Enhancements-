package com.rayner.enhancements.movement;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lifts the player a small amount when a solid block is in the way at foot
 * level, which lets the client walk up one-block ledges. The lift is randomised
 * and only applied sometimes, so the vertical motion does not look scripted.
 */
public final class Step extends Module {

    private static final double MAX_LIFT = 0.15D;
    private static final double LIFT_CHANCE = 0.5D;

    public Step() {
        super("Step", "Walks up single blocks more smoothly.", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        if (player.onGround() || player.getAbilities().flying || player.isSpectator()) {
            return;
        }
        if (player.isShiftKeyDown() || player.isCrouching()) {
            return;
        }
        if (player.getDeltaMovement().y < -0.05D) {
            return;
        }
        double lift = Util.sparseJitter(MAX_LIFT, LIFT_CHANCE);
        if (lift <= 0.0D) {
            return;
        }
        BlockPos feet = BlockPos.containing(player.getX(), player.getY() + 0.1D, player.getZ());
        BlockState state = mc.level.getBlockState(feet);
        if (state.isAir() || !state.isSolid()) {
            return;
        }
        player.setDeltaMovement(player.getDeltaMovement().x, player.getDeltaMovement().y + lift, player.getDeltaMovement().z);
    }
}