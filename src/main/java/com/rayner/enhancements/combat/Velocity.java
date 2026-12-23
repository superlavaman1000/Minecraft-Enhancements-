package com.rayner.enhancements.combat;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Adjusts knockback taken right after a hit lands. Instead of cancelling a
 * fixed percentage, the deviation is sampled fresh every time and most hits
 * are left untouched, so the knockback pattern never repeats deterministically.
 */
public final class Velocity extends Module {

    private static final double MAX_DEVIATION = 0.25D;
    private static final double MIN_SCALE = 0.4D;
    private static final double MAX_SCALE = 1.4D;
    private static final double Y_MAX_DEVIATION = 0.04D;
    private static final double Y_CHANCE = 0.40D;

    public Velocity() {
        super("Velocity", "Randomly softens or sharpens the knockback you take.", Category.COMBAT);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        // hurtTime is set to hurtDuration on the tick a hit lands.
        if (player.hurtTime <= 0 || player.hurtTime != player.hurtDuration) {
            return;
        }
        Vec3 motion = player.getDeltaMovement();
        double dx = motion.x;
        double dz = motion.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal < 1.0E-4D) {
            return;
        }
        double scale = 1.0D + Util.sparseJitter(MAX_DEVIATION, 0.55D);
        if (scale < MIN_SCALE) {
            scale = MIN_SCALE;
        } else if (scale > MAX_SCALE) {
            scale = MAX_SCALE;
        }
        double yDev = Util.sparseJitter(Y_MAX_DEVIATION, Y_CHANCE);
        player.setDeltaMovement(
                dx * scale + Util.jitter(0.02D),
                motion.y + yDev,
                dz * scale + Util.jitter(0.02D));
    }
}