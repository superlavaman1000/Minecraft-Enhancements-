package com.rayner.enhancements;

import java.util.LinkedHashMap;
import java.util.Map;

import com.mojang.blaze3d.platform.InputConstants;
import com.rayner.enhancements.player.InventoryActions;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * In-game toggles. Each entry is a {@link KeyMapping} registered with the
 * context the key should be visible in, and polled through
 * {@link KeyMapping#consumeClick()} so a press is never lost between ticks.
 *
 * <p>Keys are deliberately sparse: only a handful of modules get a default
 * binding, and the rest are reachable through the config file.</p>
 */
public final class Keybinds {

    private final Map<String, KeyMapping> mappings = new LinkedHashMap<>();
    private final Map<KeyMapping, Runnable> actions = new LinkedHashMap<>();

    private boolean bound;

    /** Registers a toggle for {@code moduleName} on the given physical key. */
    public void bind(String moduleName, InputConstants.Type type, int key) {
        mappings.put(moduleName.toLowerCase(), register(moduleName, type, key));
    }

    /** Registers a one-shot action that fires on every press of the key. */
    public void bindAction(String name, InputConstants.Type type, int key, Runnable action) {
        actions.put(register(name, type, key), action);
    }

    private KeyMapping register(String name, InputConstants.Type type, int key) {
        KeyMapping mapping = new KeyMapping(
                "key.enhancements." + name.toLowerCase(),
                type,
                key,
                KeyMapping.Category.MISC);
        return KeyMappingHelper.registerKeyMapping(mapping, KeyMappingContext.IN_GAME);
    }

    /**
     * Registers the default binding set and starts polling. Must be called once
     * after the manager is built.
     */
    public void install(ModuleManager manager) {
        bind("Reach", InputConstants.Type.KEYBOARD, InputConstants.KEY_R);
        bind("TriggerBot", InputConstants.Type.KEYBOARD, InputConstants.KEY_V);
        bind("AutoTotem", InputConstants.Type.KEYBOARD, InputConstants.KEY_B);
        bind("Esp", InputConstants.Type.KEYBOARD, InputConstants.KEY_J);
        bindAction("DropSlot", InputConstants.Type.KEYBOARD, InputConstants.KEY_G,
                () -> InventoryActions.dropHeld(Minecraft.getInstance(), false));
        // A modifier cannot be OR'd into the key: a KeyMapping stores one
        // InputConstants.Key and nothing decodes a bitmask, so DropStack needs
        // its own plain key instead of Ctrl+G.
        bindAction("DropStack", InputConstants.Type.KEYBOARD, InputConstants.KEY_Z,
                () -> InventoryActions.dropHeld(Minecraft.getInstance(), true));
        bindAction("SwapHands", InputConstants.Type.KEYBOARD, InputConstants.KEY_H,
                () -> InventoryActions.swapHands(Minecraft.getInstance()));
        bound = true;
    }

    /** Consumes pending presses and runs the matching toggle or action. */
    public void poll(ModuleManager manager) {
        if (!bound) {
            return;
        }
        for (Map.Entry<String, KeyMapping> entry : mappings.entrySet()) {
            KeyMapping mapping = entry.getValue();
            while (mapping.consumeClick()) {
                Module module = manager.get(entry.getKey());
                if (module != null) {
                    module.setEnabled(!module.isEnabled());
                }
            }
        }
        for (Map.Entry<KeyMapping, Runnable> entry : actions.entrySet()) {
            while (entry.getKey().consumeClick()) {
                entry.getValue().run();
            }
        }
    }

    /** Physical key currently bound to {@code moduleName}, or {@code -1}. */
    public int keyOf(String moduleName) {
        KeyMapping mapping = mappings.get(moduleName.toLowerCase());
        if (mapping == null || mapping.isUnbound()) {
            return -1;
        }
        InputConstants.Key key = mapping.getDefaultKey();
        return key == null ? -1 : key.getValue();
    }
}
