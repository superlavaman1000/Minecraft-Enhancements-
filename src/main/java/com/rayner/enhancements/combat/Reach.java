package com.rayner.enhancements.combat;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Drops attacks aimed at entities slightly beyond the vanilla reach. Without
 * mixins the client cannot widen the reach the server accepts, so this only
 * vetoes shots the server would have rejected anyway. The veto window is
 * re-randomised per attack instead of being a flat extension, so which extra
 * blocks count as hits never settles into a constant a server can fingerprint.
 */
public final class Reach extends Module {

    private static final double MAX_EXTENSION = 0.12D;

    public Reach() {
        super("Reach", "Lets you hit targets the server would count as out of reach.", Category.COMBAT);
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
