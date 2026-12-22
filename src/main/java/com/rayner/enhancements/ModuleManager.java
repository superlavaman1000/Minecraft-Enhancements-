package com.rayner.enhancements;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;

/**
 * Owns every {@link Module} instance, drives their per-tick callbacks and
 * forwards combat events to the enabled modules.
 */
public final class ModuleManager {

    private final Map<String, Module> modules = new LinkedHashMap<>();

    public void register(Module module) {
        modules.put(module.getName().toLowerCase(), module);
    }

    public Module get(String name) {
        return modules.get(name.toLowerCase());
    }

    public List<Module> all() {
        return new ArrayList<>(modules.values());
    }

    public void setEnabled(String name, boolean enabled) {
        Module module = get(name);
        if (module != null) {
            module.setEnabled(enabled);
        }
    }

    /** Runs once per client tick for every enabled module. */
    public void tick(Minecraft mc) {
        for (Module module : modules.values()) {
            if (module.isEnabled() && Util.ready()) {
                module.onTick();
            }
        }
    }

    /** Pre-attack hook; the attack is cancelled when any module vetoes it. */
    public void attack(Minecraft mc) {
        for (Module module : modules.values()) {
            if (module.isEnabled() && Util.ready()) {
                if (!module.onAttack()) {
                    return;
                }
            }
        }
    }

    /** Post-attack hook, only reached when {@link #attack} allowed it. */
    public void hit(Minecraft mc) {
        for (Module module : modules.values()) {
            if (module.isEnabled() && Util.ready()) {
                module.onHit();
            }
        }
    }

    /** Called on world join/leave so transient state does not leak between worlds. */
    public void reset() {
        for (Module module : modules.values()) {
            module.setEnabled(module.isEnabled());
        }
    }
}