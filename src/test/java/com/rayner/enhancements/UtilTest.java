package com.rayner.enhancements;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UtilTest {

    @Test
    void jitterStaysWithinBounds() {
        for (int i = 0; i < 1000; i++) {
            double value = Util.jitter(0.5D);
            assertTrue(value >= -0.5D && value <= 0.5D, "out of bounds: " + value);
        }
    }

    @Test
    void jitterIsNotConstant() {
        boolean sawDifference = false;
        double first = Util.jitter(1.0D);
        for (int i = 0; i < 100; i++) {
            if (Util.jitter(1.0D) != first) {
                sawDifference = true;
                break;
            }
        }
        assertTrue(sawDifference, "jitter should not repeat the same value");
    }

    @Test
    void sparseJitterIsZeroMostOfTheTime() {
        int zeros = 0;
        int samples = 1000;
        double chance = 0.2D;
        for (int i = 0; i < samples; i++) {
            if (Util.sparseJitter(0.5D, chance) == 0.0D) {
                zeros++;
            }
        }
        // Roughly (1 - chance) of the samples should be zero.
        assertTrue(zeros > samples * 0.6, "expected mostly zeros, got " + zeros + "/" + samples);
    }

    @Test
    void sparseJitterStaysWithinBoundsWhenNonZero() {
        for (int i = 0; i < 1000; i++) {
            double value = Util.sparseJitter(0.3D, 1.0D);
            assertTrue(value >= -0.3D && value <= 0.3D, "out of bounds: " + value);
        }
    }

    @Test
    void chanceWithZeroAlwaysFalse() {
        for (int i = 0; i < 100; i++) {
            assertFalse(Util.chance(0.0D));
        }
    }

    @Test
    void chanceWithOneAlwaysTrue() {
        for (int i = 0; i < 100; i++) {
            assertTrue(Util.chance(1.0D));
        }
    }

    @Test
    void nextRandomWithinUnitInterval() {
        for (int i = 0; i < 1000; i++) {
            double value = Util.nextRandom();
            assertTrue(value >= 0.0D && value < 1.0D, "out of bounds: " + value);
        }
    }
}