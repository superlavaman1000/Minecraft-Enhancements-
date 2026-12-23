package com.rayner.enhancements.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Shared target lookup so every targeting module applies the same filters and
 * distance maths instead of drifting apart.
 */
public final class Scan {

    private Scan() {
    }

    /** Nearest living, non-spectating entity other than {@code exclude} within {@code range}. */
    public static Entity nearest(double range, Entity exclude) {
        List<Entity> found = within(range, exclude);
        return found.isEmpty() ? null : found.get(0);
    }

    /** Every living, non-spectating entity other than {@code exclude} within {@code range}. */
    public static List<Entity> within(double range, Entity exclude) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return List.of();
        }
        Vec3 eyes = mc.player.getEyePosition();
        AABB box = new AABB(
                eyes.x - range, eyes.y - range, eyes.z - range,
                eyes.x + range, eyes.y + range, eyes.z + range);
        List<Entity> found = mc.level.getEntities(mc.player, box, entity -> isAttackable(entity, exclude));
        List<Entity> sorted = new ArrayList<>(found);
        sorted.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(eyes)));
        return sorted;
    }

    /** True when an entity is a legitimate attack target for this client. */
    public static boolean isAttackable(Entity entity, Entity exclude) {
        if (entity == null || entity == exclude || entity.isSpectator() || !entity.isAlive()) {
            return false;
        }
        if (!(entity instanceof LivingEntity)) {
            return false;
        }
        if (entity instanceof Player player) {
            Minecraft mc = Minecraft.getInstance();
            return player != mc.player && !player.isSpectator();
        }
        return true;
    }

    /**
     * True when the local player's eye line can reach the target's hitbox
     * without a solid block in between.
     *
     * <p>This is the check a human cannot skip: you cannot swing at a player
     * standing behind a wall, and an anticheat that samples "attacked something
     * that was never visible" will eventually catch the client out. The ray is
     * cast against a {@link ClipContext.Block#COLLIDER} trace — the same trace
     * vanilla uses for entity interaction — but the endpoint is the target's
     * bounding-box centre, because hitting an entity's arm or foot still counts
     * as a hit and a strict corner-to-corner test would reject legitimate
     * swings.</p>
     */
    public static boolean hasLineOfSight(Entity target) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || target == null) {
            return false;
        }
        if (mc.player == target) {
            return false;
        }
        Vec3 from = mc.player.getEyePosition();
        Vec3 to = target.getBoundingBox().getCenter();
        BlockHitResult hit = mc.level.clip(
                new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        return hit.getType() == HitResult.Type.MISS;
    }

}