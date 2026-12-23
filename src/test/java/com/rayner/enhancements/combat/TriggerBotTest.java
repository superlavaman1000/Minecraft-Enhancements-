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
            // MIN_COOLDOWN..MAX_COOLDOWN inclusive, both endpoints reachable.
            assertTrue(cooldown >= TriggerBot.MIN_COOLDOWN && cooldown <= TriggerBot.MAX_COOLDOWN,
                    "out of range: " + cooldown);
        }
    }

    @Test
    void cooldownIsNotConstant() {
        TriggerBot bot = new TriggerBot();
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < 500; i++) {
            seen.add(bot.sampleCooldown());
        }
        // A fixed period is a fingerprint. Every reachable gap has to show up
        // eventually, but a bell curve does not distribute them evenly, so the
        // exact frequency is left unpinned on purpose.
        for (int value = TriggerBot.MIN_COOLDOWN; value <= TriggerBot.MAX_COOLDOWN; value++) {
            assertTrue(seen.contains(value), "cooldown never produced " + value + ": " + seen);
        }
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