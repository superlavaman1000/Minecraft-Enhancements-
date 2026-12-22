package com.rayner.enhancements.combat;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Tops the attack charge back up on a minority of ticks. Vanilla refills the
 * ticker every single tick; this only intervenes sometimes and never forces
 * the bar to full, so the resulting charge curve stays irregular.
 */
public final class FastAttack extends Module {

    private static final double INTERVENE_CHANCE = 0.3D;
    private static final double REFILL_PORTION = 0.75D;

    public FastAttack() {
        super("FastAttack", "Refills the attack charge on irregular ticks.", Category.COMBAT);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        if (!Util.chance(INTERVENE_CHANCE)) {
            return;
        }
        float delay = player.getCurrentItemAttackStrengthDelay();
        if (delay <= 0.0F) {
            return;
        }
        // Only top up when the bar is genuinely charging, and never force it
        // to full, so the charge curve stays irregular.
        float scale = player.getAttackStrengthScale(delay);
        if (scale >= REFILL_PORTION) {
            return;
        }
        player.resetAttackStrengthTicker();
    }
}