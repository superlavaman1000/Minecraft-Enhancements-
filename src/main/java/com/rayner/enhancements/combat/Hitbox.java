package com.rayner.enhancements.combat;

import java.util.Map;
import java.util.WeakHashMap;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Inflates the hitboxes of nearby entities by a small, freshly randomised
 * margin. The margin is an absolute target size, not a per-tick increment:
 * whatever was applied last tick is undone before the new one is applied, so a
 * box can never grow past {@link #MAX_INFLATE} no matter how long the entity
 * stays in range.
 *
 * <p>Undoing is deliberately skipped on world change rather than replayed:
 * {@code ModuleManager.reset} re-enables modules through {@code setEnabled(true)}
 * on join, so a carried-over margin would either deflate an entity that no
 * longer exists or subtract from a box vanilla has already rebuilt.
 */
public final class Hitbox extends Module {

    private static final double MAX_INFLATE = 0.10D;
    private static final double SCAN_RANGE_SQR = 16.0D;

    /** Entities currently carrying a margin; weak keys so despawns cannot leak. */
    private final Map<Entity, Double> applied = new WeakHashMap<>();

    public Hitbox() {
        super("Hitbox", "Randomly expands nearby entity hitboxes for easier landing.", Category.COMBAT);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        // Boxes inflated in a previous world belong to entities that are gone or
        // about to be re-created, so nothing carried over may be undone.
        applied.clear();
        Vec3 eyes = mc.player.getEyePosition();
        AABB scan = mc.player.getBoundingBox().inflate(4.0D, 2.0D, 4.0D);
        for (Entity entity : mc.level.getEntities(mc.player, scan, e -> true)) {
            if (entity.isSpectator() || !entity.isPickable()) {
                continue;
            }
            double dist = eyes.distanceToSqr(entity.getBoundingBox().getCenter());
            if (dist > SCAN_RANGE_SQR) {
                continue;
            }
            // Undo last tick's margin first, so the new one replaces it.
            deflate(entity, applied.remove(entity));
            // Sparse: most ticks the entity keeps its vanilla box.
            double inflate = Util.sparseJitter(MAX_INFLATE, 0.22D);
            if (inflate <= 0.0D) {
                continue;
            }
            entity.setBoundingBox(entity.getBoundingBox().inflate(inflate, inflate, inflate));
            applied.put(entity, inflate);
        }
    }

    private static void deflate(Entity entity, Double margin) {
        if (margin == null || margin <= 0.0D) {
            return;
        }
        AABB box = entity.getBoundingBox();
        entity.setBoundingBox(box.deflate(margin, margin, margin));
    }

    private void restoreAll() {
        for (Map.Entry<Entity, Double> entry : applied.entrySet()) {
            deflate(entry.getKey(), entry.getValue());
        }
        applied.clear();
    }

    @Override
    protected void onToggle(boolean enabled) {
        if (!enabled) {
            restoreAll();
        }
    }
}