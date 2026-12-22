package com.rayner.enhancements.movement;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket;

/**
 * Keeps the client flagged as flying so the server accepts the movement. The
 * abilities packet is resent only when the flag actually changes, which keeps
 * the outbound packet pattern identical to a player toggling flight in game.
 */
public final class Flight extends Module {

    private boolean applied;

    public Flight() {
        super("Flight", "Allows flying outside of creative mode.", Category.MOVEMENT);
    }

    @Override
    protected void onToggle(boolean enabled) {
        if (!enabled) {
            applied = false;
        }
        sync(Minecraft.getInstance());
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        sync(mc);
    }

    private void sync(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.getConnection() == null) {
            return;
        }
        boolean wantFly = isEnabled() || player.getAbilities().flying;
        if (player.getAbilities().flying == wantFly && applied == wantFly) {
            return;
        }
        player.getAbilities().flying = wantFly;
        applied = wantFly;
        if (Util.chance(0.5D) || !wantFly) {
            mc.getConnection().send(new ServerboundPlayerAbilitiesPacket(player.getAbilities()));
        }
    }
}