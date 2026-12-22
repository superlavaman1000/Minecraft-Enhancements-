package com.rayner.enhancements.world;

import com.rayner.enhancements.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

/**
 * Exposes the world seed when one is reachable. On a singleplayer world the
 * integrated server is local, so the seed is readable directly. On a remote
 * server the seed is not published, so nothing is guessed and no value is
 * reported rather than an incorrect one.
 */
public final class SeedCracker extends Module {

    private static final long UNSET = Long.MIN_VALUE;

    private long cached = UNSET;

    public SeedCracker() {
        super("SeedCracker", "Reads the world seed from the integrated server.", Category.WORLD);
    }

    /** Returns the seed, or {@link Long#MIN_VALUE} when it is not available. */
    public long getSeed() {
        if (cached != UNSET) {
            return cached;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!mc.hasSingleplayerServer()) {
            return UNSET;
        }
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            return UNSET;
        }
        ServerLevel overworld = server.overworld();
        if (overworld == null) {
            return UNSET;
        }
        cached = overworld.getSeed();
        return cached;
    }

    public boolean hasSeed() {
        return getSeed() != UNSET;
    }

    @Override
    public void onToggle(boolean enabled) {
        if (!enabled) {
            cached = UNSET;
        }
    }

    @Override
    public void onTick() {
        // The seed never changes once known; nothing to do per tick.
    }
}