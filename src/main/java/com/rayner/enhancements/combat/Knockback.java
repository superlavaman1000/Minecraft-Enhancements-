package com.rayner.enhancements.combat;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Adds a small randomised extra push to entities right after they take
 * damage. The extra knockback is sparse: most hits keep vanilla knockback,
 * only a few are nudged, and the nudge direction is sampled fresh each time
 * so no two hits push identically.
 */
public final class Knockback extends Module {

    private static final double MAX_EXTRA = 0.18D;

    public Knockback() {
        super("Knockback", "Randomly boosts knockback dealt to entities you hit.", Category.COMBAT);
    }

    @Override
    public void onHit() {
        Minecraft mc = Minecraft.getInstance();
        Entity target = mc.crosshairPickEntity;
        if (!(target instanceof LivingEntity living) || !Util.ready()) {
            return;
        }
        Vec3 eyes = mc.player.getEyePosition();
        Vec3 centre = living.getBoundingBox().getCenter();
        double dist = eyes.distanceToSqr(centre);
        if (dist > 25.0D || dist < 1.0E-4D) {
            return;
        }
        // Knock away from the attacker, with a small random lateral spread.
        double dx = centre.x - eyes.x;
        double dy = centre.y - eyes.y;
        double dz = centre.z - eyes.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (horizontal < 1.0E-4D) {
            return;
        }
        double extra = Util.sparseJitter(MAX_EXTRA, 0.30D);
        if (extra <= 0.0D) {
            return;
        }
        double spread = 0.35D;
        double nx = (dx / horizontal) + Util.jitter(spread);
        double nz = (dz / horizontal) + Util.jitter(spread);
        double ny = (dy / horizontal) * 0.5D + Util.jitter(spread * 0.5D);
        living.push(nx * extra, ny * extra, nz * extra);
    }
}