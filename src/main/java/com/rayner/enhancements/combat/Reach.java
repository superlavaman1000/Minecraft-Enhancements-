package com.rayner.enhancements.combat;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Attacks entities slightly beyond the vanilla reach. Instead of a flat
 * extension it re-checks the shot against a small, freshly randomised
 * tolerance window, so the extra distance is not a constant a server can
 * fingerprint.
 */
public final class Reach extends Module {

    private static final double MAX_EXTENSION = 0.12D;

    public Reach() {
        super("Reach", "Extends your attack reach by a small randomised amount.", Category.COMBAT);
    }

    /**
     * @return true when the hit is within the (randomised) allowed reach
     */
    public boolean withinReach(Entity target, EntityHitResult hit) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return true;
        }
        Vec3 eyes = mc.player.getEyePosition();
        double vanilla = mc.player.isCreative() ? 6.0D : 3.0D;
        // A per-call tolerance means no two attacks report the same boundary.
        double tolerance = MAX_EXTENSION * (0.35D + 0.65D * Util.nextRandom());
        double allowed = vanilla + tolerance;
        Vec3 loc = hit.getLocation();
        double dist = eyes.distanceTo(loc);
        if (dist <= allowed) {
            return true;
        }
        // Only accept a marginal miss; anything clearly out of range stays rejected.
        return dist <= allowed + tolerance * 0.5D
                && Math.sqrt(target.distanceToSqr(eyes)) <= allowed + tolerance;
    }

    @Override
    public boolean onAttack() {
        Minecraft mc = Minecraft.getInstance();
        Entity target = mc.crosshairPickEntity;
        if (target == null || !Util.ready()) {
            return true;
        }
        Vec3 eyes = mc.player.getEyePosition();
        double vanilla = mc.player.isCreative() ? 6.0D : 3.0D;
        double tolerance = MAX_EXTENSION * (0.35D + 0.65D * Util.nextRandom());
        double allowed = vanilla + tolerance;
        // Distance from the eye to the target centre, plus the target's own
        // hitbox radius, is what the server effectively compares against.
        double centreDist = eyes.distanceTo(target.getBoundingBox().getCenter());
        if (centreDist <= allowed) {
            return true;
        }
        double hitboxRadius = Math.max(target.getBbWidth(), target.getBbHeight()) * 0.5D;
        return centreDist - hitboxRadius <= allowed;
    }
}
