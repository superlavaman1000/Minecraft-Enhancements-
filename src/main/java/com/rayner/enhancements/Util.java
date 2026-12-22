package com.rayner.enhancements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.RandomSource;

/**
 * Shared helpers for "undetected" behaviour: deviations are sampled from a
 * fresh random source every single time instead of using fixed constants, so
 * the observable pattern never repeats deterministically.
 */
public final class Util {

    private Util() {
    }

    /** Uniform deviation in [-amount, +amount], freshly sampled. */
    public static double jitter(double amount) {
        return (RandomSource.create().nextDouble() * 2.0 - 1.0) * amount;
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
}