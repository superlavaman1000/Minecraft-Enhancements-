package com.rayner.enhancements;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ModuleManagerTest {

    /** Minimal concrete module for exercising the registry. */
    static final class TestModule extends Module {
        int toggles;
        int ticks;
        int attacks;
        int hits;
        boolean veto;

        TestModule() {
            super("TestModule", "test", Category.MISC);
        }

        @Override
        protected void onToggle(boolean enabled) {
            toggles++;
        }

        @Override
        public void onTick() {
            ticks++;
        }

        @Override
        public boolean onAttack() {
            attacks++;
            return !veto;
        }

        @Override
        public void onHit() {
            hits++;
        }
    }

    @Test
    void registerAndGetRoundTrips() {
        ModuleManager manager = new ModuleManager();
        TestModule module = new TestModule();
        manager.register(module);
        assertNotNull(manager.get("testmodule"));
        assertEquals(module, manager.get("testmodule"));
    }

    @Test
    void lookupIsCaseInsensitive() {
        ModuleManager manager = new ModuleManager();
        manager.register(new TestModule());
        assertNotNull(manager.get("TESTMODULE"));
    }

    @Test
    void getUnknownReturnsNull() {
        ModuleManager manager = new ModuleManager();
        assertNull(manager.get("nope"));
    }

    @Test
    void setEnabledFlipsFlagAndCallsToggle() {
        TestModule module = new TestModule();
        assertFalse(module.isEnabled());
        module.setEnabled(true);
        assertTrue(module.isEnabled());
        module.setEnabled(false);
        assertFalse(module.isEnabled());
        assertEquals(2, module.toggles);
    }

    @Test
    void allReturnsRegisteredModules() {
        ModuleManager manager = new ModuleManager();
        manager.register(new TestModule());
        assertEquals(1, manager.all().size());
    }

    @Test
    void defaultOnAttackAllows() {
        Module module = new TestModule();
        assertTrue(module.onAttack());
    }

    @Test
    void moduleVetoPropagates() {
        TestModule module = new TestModule();
        module.veto = true;
        assertFalse(module.onAttack());
    }
}