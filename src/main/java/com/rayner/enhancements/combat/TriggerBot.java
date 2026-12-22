package com.rayner.enhancements.combat;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import com.rayner.enhancements.util.Scan;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.component.SwingAnimation;

/**
 * Auto-attacks the closest valid target, but on a randomized cadence rather
 * than every tick. The cooldown is re-sampled after every swing and most ticks
 * are left untouched, so the resulting attack interval is a distribution
 * instead of a fixed period a server could fingerprint.
 */
public final class TriggerBot extends Module {

    private static final double RANGE = 4.5D;
    private static final int MIN_COOLDOWN = 2;
    private static final int MAX_COOLDOWN = 9;

    private int cooldown;

    public TriggerBot() {
        super("TriggerBot", "Attacks the nearest target on a randomised cadence.", Category.COMBAT);
        cooldown = MAX_COOLDOWN;
    }

    @Override
    protected void onToggle(boolean enabled) {
        if (enabled) {
            cooldown = sampleCooldown();
        } else {
            cooldown = MAX_COOLDOWN;
        }
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gameMode == null) {
            return;
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        Entity target = Scan.nearest(RANGE, mc.player);
        if (target == null) {
            return;
        }
        double reach = Math.sqrt(target.distanceToSqr(mc.player.getEyePosition()));
        if (reach > RANGE) {
            return;
        }
        if (mc.player.getAttackStrengthScale(0.5F) < 0.85F) {
            return;
        }
        mc.gameMode.attack(mc.player, target);
        mc.player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
        cooldown = sampleCooldown();
    }

    /** Randomized wait before the next swing; sampled fresh so it never repeats. */
    int sampleCooldown() {
        // floor(nextRandom() * span) spans MIN_COOLDOWN..MAX_COOLDOWN-1, so the
        // sampled upper bound sits one below MAX_COOLDOWN; that constant is
        // reachable only as the initial/disabled value.
        int span = MAX_COOLDOWN - MIN_COOLDOWN;
        return MIN_COOLDOWN + (int) Math.floor(Util.nextRandom() * span);
    }
}