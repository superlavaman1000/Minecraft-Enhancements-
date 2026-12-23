package com.rayner.enhancements.combat;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Pushes the attack charge forward on a minority of ticks. The charge is a
 * per-tick integer counter, so the only way to "refill" part of it is to add
 * ticks. This never sets the counter to zero and never touches the separate
 * item-swap counter, because a charge that drops to zero while the bar was
 * visibly climbing is a curve no vanilla client can produce.
 */
public final class FastAttack extends Module {

    private static final double INTERVENE_CHANCE = 0.3D;
    private static final double MIN_PUSH_SCALE = 0.1D;
    private static final double MAX_PUSH_SCALE = 0.45D;
    static final int MIN_PUSH_TICKS = 1;
    static final int MAX_PUSH_TICKS = 4;

    public FastAttack() {
        super("FastAttack", "Advances the attack charge on irregular ticks.", Category.COMBAT);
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
        // Only push while the bar is still charging; at or above full there is
        // nothing to gain and pushing would be wasted, observable state.
        float scale = player.getAttackStrengthScale(delay);
        if (scale >= 1.0F) {
            return;
        }
        if (Util.getAttackStrengthTicker(player) < 0) {
            return;
        }
        int ticks = samplePushTicks(scale, delay);
        if (ticks <= 0) {
            return;
        }
        Util.addAttackStrengthTicker(player, ticks);
    }

    /**
     * Ticks to add on this intervention, sampled from the part of the bar that
     * is left. A push is sometimes a no-op, so the bar keeps stuttering the way
     * hand speed does rather than creeping up at a fixed rate.
     */
    int samplePushTicks(float scale, float delay) {
        double ceiling = (1.0D - scale) * delay;
        double portion = MIN_PUSH_SCALE + Util.nextRandom() * (MAX_PUSH_SCALE - MIN_PUSH_SCALE);
        double sample = ceiling * portion;
        return (int) Math.round(Util.clamp(sample, MIN_PUSH_TICKS, MAX_PUSH_TICKS));
    }
}