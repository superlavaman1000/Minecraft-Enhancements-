package com.rayner.enhancements.player;

import com.rayner.enhancements.Module;
import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Keeps a totem in the off hand by borrowing one from the inventory the moment
 * the current one is gone, and returning the borrowed slot when the totem is
 * back. Only touches the inventory when the state actually needs to change, so
 * no packets are sent while nothing is wrong.
 */
public final class AutoTotem extends Module {

    private boolean borrowed;
    private int delay;

    public AutoTotem() {
        super("AutoTotem", "Swaps a totem of undying into the off hand automatically.", Category.PLAYER);
    }

    @Override
    protected void onToggle(boolean enabled) {
        borrowed = false;
        delay = 0;
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        Inventory inventory = mc.player.getInventory();
        ItemStack offhand = inventory.getItem(Inventory.SLOT_OFFHAND);

        if (isTotem(offhand)) {
            borrowed = false;
            delay = 0;
            return;
        }

        // The swap is delayed by a randomized number of ticks so the resulting
        // inventory packet never lands on a fixed tick offset.
        if (delay <= 0) {
            delay = 1 + (int) Math.floor(Util.nextRandom() * 3D);
        }
        delay--;
        if (delay > 0) {
            return;
        }

        int slot = findTotem(inventory);
        if (slot < 0) {
            delay = 0;
            return;
        }

        ItemStack totem = inventory.getItem(slot).copy();
        if (!offhand.isEmpty()) {
            inventory.setItem(slot, offhand);
        }
        inventory.setItem(Inventory.SLOT_OFFHAND, totem);
        inventory.setChanged();
        borrowed = true;
        delay = 0;
    }

    /** True when this module has taken a totem from the inventory and not yet returned it. */
    public boolean isBorrowing() {
        return borrowed;
    }

    private static boolean isTotem(ItemStack stack) {
        return stack.getItem() == Items.TOTEM_OF_UNDYING;
    }

    /** Index of the first slot holding a totem, or {@code -1}. */
    private static int findTotem(Inventory inventory) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (i == Inventory.SLOT_OFFHAND) {
                continue;
            }
            ItemStack stack = inventory.getItem(i);
            if (isTotem(stack)) {
                return i;
            }
        }
        return -1;
    }
}