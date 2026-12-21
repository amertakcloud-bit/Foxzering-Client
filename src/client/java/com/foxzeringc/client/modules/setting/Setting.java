package com.foxzeringc.client.modules.setting;

import com.foxzeringc.client.config.ConfigManager;
import com.google.gson.JsonElement;

/**
 * A persisted, user-editable module option.
 *
 * @param <T> value type
 */
public abstract class Setting<T> {
    /** Stable key used in the JSON configuration. */
    public final String id;
    /** Display name. */
    public final String name;
    /** Short description shown as a tooltip. */
    public final String description;
    /** Default value. */
    public final T defaultValue;
    protected T value;

    protected Setting(String id, String name, String description, T defaultValue) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    /** @return the current value. */
    public T get() {
        return value;
    }

    /** Sets a new value (validated by subclasses) and schedules a config save. */
    public void set(T newValue) {
        T checked = sanitize(newValue);
        if (!checked.equals(value)) {
            value = checked;
            ConfigManager.markDirty();
        }
    }

    /** Restores the default value. */
    public void reset() {
        set(defaultValue);
    }

    /** Restores the default without scheduling a save. */
    public void resetSilently() {
        value = defaultValue;
    }

    /** Validates a value; the default implementation accepts anything. */
    protected T sanitize(T candidate) {
        return candidate;
    }

    /** Serialises the value. */
    public abstract JsonElement toJson();

    /** Reads the value from JSON, ignoring malformed input. */
    public abstract void fromJson(JsonElement element);
}
