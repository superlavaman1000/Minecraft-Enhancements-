package com.rayner.enhancements.combat;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Inflates the hitboxes of nearby entities by a small, freshly randomised
 * margin. Each entity is checked independently and most ticks a given entity
 * is left untouched, so the effective hitbox size fluctuates instead of
 * reporting a constant expansion.
 */
public final class Hitbox extends Module {

    private static final double MAX_INFLATE = 0.10D;

    public Hitbox() {
        super("Hitbox", "Randomly expands nearby entity hitboxes for easier landing.", Category.COMBAT);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        Vec3 eyes = mc.player.getEyePosition();
        AABB scan = mc.player.getBoundingBox().inflate(4.0D, 2.0D, 4.0D);
        for (Entity entity : mc.level.getEntities(mc.player, scan, e -> true)) {
            if (entity.isSpectator() || !entity.isPickable()) {
                continue;
            }
            double dist = eyes.distanceToSqr(entity.getBoundingBox().getCenter());
            if (dist > 16.0D) {
                continue;
            }
            // Sparse: most hits keep the vanilla box, a few get nudged.
            double inflate = Util.sparseJitter(MAX_INFLATE, 0.22D);
            if (inflate <= 0.0D) {
                continue;
            }
            AABB box = entity.getBoundingBox();
            entity.setBoundingBox(box.inflate(inflate, inflate, inflate));
        }
    }
}