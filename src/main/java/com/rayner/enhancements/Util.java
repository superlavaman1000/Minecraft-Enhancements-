package com.rayner.enhancements;

import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Shared helpers for "undetected" behaviour: deviations are sampled from a
 * fresh random source every single time instead of using fixed constants, so
 * the observable pattern never repeats deterministically.
 */
public final class Util {

    private Util() {
    }

    /**
     * Deviation in [-amount, +amount], freshly sampled from a bounded triangle
     * distribution. Uniform noise is itself a signature — hand aim lands
     * mostly near centre with rare large misses — so the shape, not just the
     * bound, has to look natural. The clamp only ever trims a vanishing tail.
     */
    public static double jitter(double amount) {
        double sample = RandomSource.create().triangle(-1.0D, 1.0D);
        return clamp(sample, -1.0D, 1.0D) * amount;
    }

    /**
     * Jitter that is exactly zero with probability {@code chance} (0..1).
     * Most hits are sent with untouched values; only a few are nudged, which
     * mimics how a human player is occasionally slightly off.
     */
    public static double sparseJitter(double amount, double chance) {
        if (RandomSource.create().nextDouble() > chance) {
            return 0.0;
        }
        return jitter(amount);
    }

    public static boolean chance(double chance) {
        return RandomSource.create().nextDouble() < chance;
    }

    public static double clamp(double value, double min, double max) {
        return value < min ? min : Math.min(value, max);
    }

    /** A single fresh uniform sample in [0, 1), from a new random source. */
    public static double nextRandom() {
        return RandomSource.create().nextDouble();
    }

    /** True when the local player is connected and the game world is loaded. */
    public static boolean ready() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        return mc.level != null && player != null && !player.isSpectator();
    }

    private static Field attackStrengthTicker;
    private static boolean attackStrengthTickerResolved;

    /**
     * Reads the protected {@code LivingEntity.attackStrengthTicker} counter.
     * Resolved once by reflection because there are no mixins here and the field
     * is not reachable from another package. Returns -1 when the field cannot be
     * found (a future version renaming it), so callers degrade to a no-op instead
     * of crashing the client.
     */
    public static int getAttackStrengthTicker(LivingEntity entity) {
        Field field = attackStrengthTickerField();
        if (field == null) {
            return -1;
        }
        try {
            return field.getInt(entity);
        } catch (IllegalAccessException e) {
            return -1;
        }
    }

    /**
     * Adds {@code delta} ticks to the protected charge counter without touching
     * the unrelated item-swap counter. No-op when the field cannot be resolved.
     */
    public static void addAttackStrengthTicker(LivingEntity entity, int delta) {
        Field field = attackStrengthTickerField();
        if (field == null || delta == 0) {
            return;
        }
        try {
            field.setInt(entity, field.getInt(entity) + delta);
        } catch (IllegalAccessException e) {
            // leave the charge as-is
        }
    }

    private static Field attackStrengthTickerField() {
        if (!attackStrengthTickerResolved) {
            try {
                attackStrengthTicker = LivingEntity.class.getDeclaredField("attackStrengthTicker");
                attackStrengthTicker.setAccessible(true);
            } catch (NoSuchFieldException e) {
                attackStrengthTicker = null;
            }
            attackStrengthTickerResolved = true;
        }
        return attackStrengthTicker;
    }
}