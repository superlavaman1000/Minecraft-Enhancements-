package com.rayner.enhancements.combat;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import com.rayner.enhancements.util.Scan;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.component.SwingAnimation;

/**
 * Auto-attacks the closest valid target, but on a randomized cadence rather
 * than every tick. The cooldown is re-sampled after every swing and most ticks
 * are left untouched, so the resulting attack interval is a distribution
 * instead of a fixed period a server could fingerprint.
 */
public final class TriggerBot extends Module {

    private static final double RANGE = 4.5D;
    static final int MIN_COOLDOWN = 2;
    static final int MAX_COOLDOWN = 9;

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
        if (!Scan.hasLineOfSight(target)) {
            return;
        }
        if (mc.player.getAttackStrengthScale(0.5F) < 0.85F) {
            return;
        }
        mc.gameMode.attack(mc.player, target);
        mc.player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
        cooldown = sampleCooldown();
    }

    /**
     * Randomized wait before the next swing. Reaction time is bell-shaped
     * rather than evenly spread — most gaps cluster near the middle with rare
     * very quick or very slow ones — which is what a human cadence actually
     * looks like on the wire.
     */
    int sampleCooldown() {
        double mean = (MIN_COOLDOWN + MAX_COOLDOWN) * 0.5D;
        double spread = (MAX_COOLDOWN - MIN_COOLDOWN) * 0.25D;
        double sample = mean + RandomSource.create().nextGaussian() * spread;
        return (int) Math.round(Util.clamp(sample, MIN_COOLDOWN, MAX_COOLDOWN));
    }
}