package com.rayner.enhancements;

/**
 * Base class for every cheat. Subclasses override {@link #onTick()} to run
 * their per-tick logic, {@link #onAttack()} for pre-attack hooks and
 * {@link #onHit()} for post-attack hooks.
 */
public abstract class Module {

    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        onToggle(enabled);
    }

    /** Called right after the enabled flag flips. */
    protected void onToggle(boolean enabled) {
    }

    /** Runs every client tick while the module is enabled. */
    public void onTick() {
    }

    /**
     * Runs before the client attacks; returning false vetoes the follow-up
     * hooks. The client cannot cancel an entity-attack packet, so this is the
     * only control an attack-time module has over what happens next.
     */
    public boolean onAttack() {
        return true;
    }

    /** Runs right after an attack has been sent. */
    public void onHit() {
    }

    public enum Category {
        COMBAT,
        MOVEMENT,
        PLAYER,
        WORLD,
        MISC
    }
}