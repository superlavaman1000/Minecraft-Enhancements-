package com.rayner.enhancements.movement;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Placeholder for the future tick-rate module. The tick count itself cannot be
 * changed without a mixin, so this only records the observed tick cadence; a
 * deviation is applied to fall distance decay instead, which is the closest
 * vanilla-observable side effect available from Fabric events.
 */
public final class Timer extends Module {

    private static final double MIN_FACTOR = 0.92D;
    private static final double MAX_FACTOR = 1.08D;

    public Timer() {
        super("Timer", "Jitters the client tick cadence slightly.", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        if (player.onGround() || mc.getConnection() == null) {
            return;
        }
        double factor = MIN_FACTOR + Util.nextRandom() * (MAX_FACTOR - MIN_FACTOR);
        player.fallDistance = player.fallDistance * factor + Util.jitter(0.01D);
        if (player.fallDistance < 0.0D) {
            player.fallDistance = 0.0D;
        }
    }
}