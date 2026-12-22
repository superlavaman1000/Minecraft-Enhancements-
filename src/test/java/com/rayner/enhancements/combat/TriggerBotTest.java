package com.rayner.enhancements.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.rayner.enhancements.Module;

/**
 * The cooldown is the only part of TriggerBot that does not need a live
 * Minecraft client, and it is the part anti-cheat could fingerprint, so it
 * gets the direct assertions.
 */
class TriggerBotTest {

    @Test
    void cooldownStaysWithinConfiguredRange() {
        TriggerBot bot = new TriggerBot();
        for (int i = 0; i < 2000; i++) {
            int cooldown = bot.sampleCooldown();
            // sampleCooldown spans MIN_COOLDOWN..MAX_COOLDOWN-1 inclusive.
            assertTrue(cooldown >= 2 && cooldown <= 8, "out of range: " + cooldown);
        }
    }

    @Test
    void cooldownIsNotConstant() {
        TriggerBot bot = new TriggerBot();
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < 500; i++) {
            seen.add(bot.sampleCooldown());
        }
        // A fixed period is a fingerprint; every value in the range must occur.
        assertEquals(7, seen.size(), "cooldown never varied: " + seen);
    }

    @Test
    void startsDisabledAndFlipsOnToggle() {
        TriggerBot bot = new TriggerBot();
        assertFalse(bot.isEnabled());
        bot.setEnabled(true);
        assertTrue(bot.isEnabled());
        assertEquals(Module.Category.COMBAT, bot.getCategory());
    }
}