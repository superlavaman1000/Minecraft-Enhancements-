package com.rayner.enhancements;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;

/**
 * Stores which modules are enabled between sessions. Plain {@code key=value}
 * text under the game directory; unknown or malformed entries are ignored so a
 * stale file can never stop the client from starting.
 */
public final class Config {

    private static final String FILE_NAME = "enhancements.properties";
    private static final String PREFIX = "module=";

    private final Map<String, Boolean> enabled = new LinkedHashMap<>();

    /** Applies stored state to the manager; modules absent from the file stay disabled. */
    public void apply(ModuleManager manager) {
        for (Module module : manager.all()) {
            Boolean stored = enabled.get(module.getName().toLowerCase());
            if (stored != null) {
                manager.setEnabled(module.getName(), stored);
            }
        }
    }

    /**
     * Records the current state of every registered module. Returns true when
     * the file could be written.
     */
    public boolean save(ModuleManager manager) {
        Map<String, Boolean> snapshot = new LinkedHashMap<>();
        for (Module module : manager.all()) {
            snapshot.put(module.getName().toLowerCase(), module.isEnabled());
        }
        enabled.clear();
        enabled.putAll(snapshot);
        Path path = path();
        StringBuilder sb = new StringBuilder();
        sb.append("# Enhancements client config\n");
        for (Map.Entry<String, Boolean> entry : snapshot.entrySet()) {
            sb.append(PREFIX).append(entry.getKey()).append('=').append(entry.getValue()).append('\n');
        }
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, sb.toString(), StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            System.err.println("[Enhancements] could not write config: " + e.getMessage());
            return false;
        }
    }

    /** Loads stored state, tolerating a missing or unreadable file. */
    public void load() {
        enabled.clear();
        Path path = path();
        List<String> lines;
        try {
            if (!Files.isRegularFile(path)) {
                return;
            }
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[Enhancements] could not read config: " + e.getMessage());
            return;
        }
        for (String line : lines) {
            if (!line.startsWith(PREFIX)) {
                continue;
            }
            String rest = line.substring(PREFIX.length());
            int eq = rest.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = rest.substring(0, eq).trim().toLowerCase();
            String value = rest.substring(eq + 1).trim();
            if (key.isEmpty()) {
                continue;
            }
            if ("true".equalsIgnoreCase(value)) {
                enabled.put(key, Boolean.TRUE);
            } else if ("false".equalsIgnoreCase(value)) {
                enabled.put(key, Boolean.FALSE);
            }
        }
    }

    private static Path path() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve(FILE_NAME);
    }
}