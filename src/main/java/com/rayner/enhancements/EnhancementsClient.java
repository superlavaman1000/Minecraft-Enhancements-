package com.rayner.enhancements;

import com.rayner.enhancements.combat.Criticals;
import com.rayner.enhancements.combat.FastAttack;
import com.rayner.enhancements.combat.Hitbox;
import com.rayner.enhancements.combat.Knockback;
import com.rayner.enhancements.combat.Reach;
import com.rayner.enhancements.combat.TriggerBot;
import com.rayner.enhancements.combat.Velocity;
import com.rayner.enhancements.movement.Flight;
import com.rayner.enhancements.movement.NoFall;
import com.rayner.enhancements.movement.Speed;
import com.rayner.enhancements.movement.Sprint;
import com.rayner.enhancements.movement.Step;
import com.rayner.enhancements.player.AutoTotem;
import com.rayner.enhancements.world.Esp;
import com.rayner.enhancements.world.SeedCracker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;

/**
 * Entrypoint. Registers every module and forwards Fabric events to the
 * module manager.
 */
public final class EnhancementsClient implements ClientModInitializer {

    private ModuleManager manager;
    private Config config;
    private Keybinds keybinds;
    private Esp esp;

    @Override
    public void onInitializeClient() {
        // KeyMapping registration must happen before GameOptions is
        // initialised, so this cannot wait for CLIENT_STARTED.
        manager = buildManager();
        keybinds = new Keybinds();
        keybinds.install(manager);

        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> {
            config = new Config();
            config.load();
            config.apply(manager);
            HudElementRegistry.addLast(
                    Identifier.fromNamespaceAndPath("enhancements", "esp"),
                    esp);
            Minecraft.getInstance().showDebugChat(
                    Component.literal("[Enhancements] loaded " + manager.all().size() + " modules"));
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, mc) -> {
            if (manager != null) {
                manager.reset();
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> {
            if (manager != null) {
                config.save(manager);
                manager.reset();
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (manager != null) {
                keybinds.poll(manager);
                manager.tick(mc);
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            Minecraft mc = Minecraft.getInstance();
            if (manager != null) {
                // The returned InteractionResult never reaches startAttack, so a
                // module veto can only be expressed by skipping the post-attack hooks.
                if (manager.attack(mc)) {
                    manager.hit(mc);
                }
            }
            return InteractionResult.PASS;
        });
    }

    private ModuleManager buildManager() {
        ModuleManager m = new ModuleManager();

        m.register(new Reach());
        m.register(new Hitbox());
        m.register(new Knockback());
        m.register(new Velocity());
        m.register(new Criticals());
        m.register(new FastAttack());

        m.register(new Sprint());
        m.register(new Speed());
        m.register(new Flight());
        m.register(new NoFall());
        m.register(new Step());

        m.register(new SeedCracker());

        m.register(new TriggerBot());
        m.register(new AutoTotem());
        esp = new Esp();
        m.register(esp);

        return m;
    }
}