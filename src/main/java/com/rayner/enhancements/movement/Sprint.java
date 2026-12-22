package com.rayner.enhancements.movement;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Holds sprint for the player. The chance gate means the player is occasionally
 * seen walking for a tick, which is what a real hand does when it slips off W.
 */
public final class Sprint extends Module {

    private static final double HOLD_CHANCE = 0.9D;
    private static final double MIN_SPEED = 0.01D;

    public Sprint() {
        super("Sprint", "Keeps sprinting while moving forward.", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        if (player.isSprinting() || player.isSpectator()) {
            return;
        }
        if (player.isUsingItem() || player.isHandsBusy()) {
            return;
        }
        if (player.isShiftKeyDown()) {
            return;
        }
        Vec3 motion = player.getDeltaMovement();
        double horizontal = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        if (horizontal < MIN_SPEED) {
            return;
        }
        if (Util.chance(HOLD_CHANCE)) {
            player.setSprinting(true);
        }
    }
}