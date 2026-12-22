package com.rayner.enhancements.movement;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Adds a small amount of horizontal motion along the direction the player is
 * already travelling. The boost is sparse and randomly signed, so the speed
 * profile looks like uneven human input rather than a constant multiplier.
 */
public final class Speed extends Module {

    private static final double MAX_BOOST = 0.025D;
    private static final double BOOST_CHANCE = 0.45D;
    private static final double MIN_SPEED = 0.05D;

    public Speed() {
        super("Speed", "Adds a slight irregular forward boost.", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        if (player.isSpectator() || player.getAbilities().flying) {
            return;
        }
        double boost = Util.sparseJitter(MAX_BOOST, BOOST_CHANCE);
        if (boost == 0.0D) {
            return;
        }
        Vec3 motion = player.getDeltaMovement();
        double horizontal = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        if (horizontal < MIN_SPEED) {
            return;
        }
        double nx = motion.x / horizontal;
        double nz = motion.z / horizontal;
        player.setDeltaMovement(motion.x + nx * boost, motion.y, motion.z + nz * boost);
    }
}