package com.rayner.enhancements.combat;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Keeps jump criticals available while airborne. Vanilla only counts a hit as
 * critical when fallDistance is above zero, so the module quietly tops it up
 * with a fresh random value instead of a fixed constant.
 */
public final class Criticals extends Module {

    public Criticals() {
        super("Criticals", "Lands jump criticals while airborne.", Category.COMBAT);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        if (player.onGround() || player.fallDistance > 0.0D) {
            return;
        }
        if (Util.chance(0.7D)) {
            player.fallDistance = 0.1D + Util.nextRandom() * 0.05D;
        }
    }
}