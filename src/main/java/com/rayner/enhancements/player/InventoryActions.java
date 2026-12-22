package com.rayner.enhancements.player;

import com.rayner.enhancements.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Inventory actions that are bound to a key rather than a toggle.
 *
 * <p>Dropping is done client-side: the stack is spawned as an {@link ItemEntity}
 * with the player's look angle as velocity, which is visible instantly instead
 * of waiting a round trip for the server to animate the drop.</p>
 */
public final class InventoryActions {

    private InventoryActions() {
    }

    /** Drops the held stack. When {@code wholeStack} is false only one item goes. */
    public static void dropHeld(Minecraft mc, boolean wholeStack) {
        Player player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        Inventory inventory = player.getInventory();
        ItemStack held = inventory.getSelectedItem();
        if (held.isEmpty()) {
            return;
        }

        ItemStack spawned = held.copy();
        int dropped = spawned.getCount();
        if (!wholeStack) {
            if (dropped <= 1) {
                return;
            }
            dropped = 1;
        }
        if (dropped < held.getCount()) {
            held.shrink(dropped);
        } else {
            inventory.setItem(inventory.getSelectedSlot(), ItemStack.EMPTY);
        }
        inventory.setChanged();

        // Velocity is perturbed per drop so successive item entities never share
        // an identical trajectory vector.
        Vec3 look = player.getLookAngle();
        Vec3 eyes = player.getEyePosition();
        double scale = 0.3D + Util.jitter(0.04D);
        ItemEntity entity = new ItemEntity(
                mc.level, eyes.x, eyes.y - 0.3D, eyes.z, spawned,
                look.x * scale, look.y * scale + 0.1D + Util.jitter(0.02D), look.z * scale);
        entity.setThrower(player);
        entity.setNoPickUpDelay();
        if (mc.level instanceof ClientLevel clientLevel) {
            clientLevel.addEntity(entity);
        }
    }

    /** Exchanges the main hand and off hand stacks. */
    public static void swapHands(Minecraft mc) {
        Player player = mc.player;
        if (player == null) {
            return;
        }
        Inventory inventory = player.getInventory();
        ItemStack main = inventory.getItem(inventory.getSelectedSlot());
        ItemStack off = inventory.getItem(Inventory.SLOT_OFFHAND);
        inventory.setItem(inventory.getSelectedSlot(), off);
        inventory.setItem(Inventory.SLOT_OFFHAND, main);
        inventory.setChanged();
    }
}