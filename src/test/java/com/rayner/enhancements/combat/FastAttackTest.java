package com.rayner.enhancements.combat;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * The push size is the only part of FastAttack that does not need a live
 * Minecraft client, and a push that always lands on the same value would let a
 * server infer the attack rate, so it gets the direct assertions.
 */
class FastAttackTest {

    @Test
    void pushStaysWithinConfiguredRange() {
        FastAttack module = new FastAttack();
        for (int i = 0; i < 2000; i++) {
            int ticks = module.samplePushTicks(0.5F, 20.0F);
            // MIN_PUSH_TICKS..MAX_PUSH_TICKS inclusive, both endpoints reachable.
            assertTrue(ticks >= FastAttack.MIN_PUSH_TICKS && ticks <= FastAttack.MAX_PUSH_TICKS,
                    "out of range: " + ticks);
        }
    }

    @Test
    void pushIsNotConstant() {
        FastAttack module = new FastAttack();
        boolean sawDifference = false;
        int first = module.samplePushTicks(0.5F, 20.0F);
        for (int i = 0; i < 500; i++) {
            if (module.samplePushTicks(0.5F, 20.0F) != first) {
                sawDifference = true;
                break;
            }
        }
        assertTrue(sawDifference, "push should not repeat the same value");
    }

    @Test
    void pushCannotOvershootTheRemainingCharge() {
        FastAttack module = new FastAttack();
        for (int i = 0; i < 2000; i++) {
            // A nearly-full bar leaves almost nothing to push, and a full one
            // leaves nothing at all; neither may produce a negative sample.
            assertTrue(module.samplePushTicks(0.99F, 20.0F) >= 0);
            assertTrue(module.samplePushTicks(1.0F, 20.0F) >= 0);
        }
    }
}