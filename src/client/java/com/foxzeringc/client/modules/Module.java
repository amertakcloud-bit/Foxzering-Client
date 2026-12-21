package com.foxzeringc.client.modules;

import com.foxzeringc.FoxzeringClient;
import com.foxzeringc.client.config.ConfigManager;
import com.foxzeringc.client.modules.setting.Setting;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.utils.Compat;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class of every FOXZERING feature.
 *
 * <p>A module has an enabled state, a description, typed settings and an optional keybind.
 * Subclasses override {@link #onEnable()}, {@link #onDisable()}, {@link #onTick(Minecraft)}
 * and {@link #renderOverlay(Gfx, int, int)} to provide behaviour.</p>
 */
public abstract class Module {
    public final String id;
    public final String name;
    public final String description;
    public final Category category;
    /** Default enabled state (modules that could affect fair play default to false). */
    public final boolean defaultEnabled;

    private boolean enabled;
    private boolean active;
    private int keyCode = Compat.NO_KEY;
    private final List<Setting<?>> settings = new ArrayList<>();

    protected Module(String id, String name, String description, Category category, boolean defaultEnabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.defaultEnabled = defaultEnabled;
        this.enabled = defaultEnabled;
    }

    /** Registers a setting on this module. */
    protected <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    /** @return read-only list of settings. */
    public List<Setting<?>> settings() {
        return Collections.unmodifiableList(settings);
    }

    /** @return true if the module is enabled. */
    public boolean isEnabled() {
        return enabled;
    }

    /** Enables or disables the module, running the lifecycle hooks. */
    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        syncActive();
        ConfigManager.markDirty();
    }

    /** Flips the enabled state. */
    public void toggle() {
        setEnabled(!enabled);
    }

    /** Runs {@link #onEnable()}/{@link #onDisable()} so that they match {@link #isEnabled()}. */
    public void syncActive() {
        try {
            if (enabled && !active) {
                onEnable();
                active = true;
            } else if (!enabled && active) {
                active = false;
                onDisable();
            }
        } catch (RuntimeException e) {
            FoxzeringClient.LOGGER.error("Module {} failed during lifecycle change (will retry later)", id, e);
        }
    }

    /** Runs the disable hook without changing the saved enabled state (used on shutdown). */
    public void deactivateForShutdown() {
        if (active) {
            active = false;
            try {
                onDisable();
            } catch (RuntimeException e) {
                FoxzeringClient.LOGGER.error("Module {} failed during shutdown", id, e);
            }
        }
    }

    /** @return the bound key code or {@link Compat#NO_KEY}. */
    public int getKeyCode() {
        return keyCode;
    }

    /** Stores the key code (use {@code KeybindManager.bind} to also update the vanilla mapping). */
    public void setKeyCode(int code) {
        keyCode = code;
    }

    /** Called once when the module becomes active. */
    protected void onEnable() {}

    /** Called once when the module stops being active. */
    protected void onDisable() {}

    /** Called every client tick while enabled and a world is loaded. */
    public void onTick(Minecraft mc) {}

    /** Called when leaving a world so that modules can clear transient state. */
    public void onWorldLeave() {}

    /** Draws a full-screen overlay (not draggable) while enabled. */
    public void renderOverlay(Gfx g, int guiW, int guiH) {}

    /** Restores defaults for state, bind and all settings. */
    public void resetToDefaults() {
        setEnabled(defaultEnabled);
        keyCode = Compat.NO_KEY;
        for (Setting<?> s : settings) s.reset();
    }

    /** Resets state, bind and settings without running lifecycle hooks or scheduling a save. */
    public void resetToDefaultsSilently() {
        enabled = defaultEnabled;
        keyCode = Compat.NO_KEY;
        for (Setting<?> s : settings) s.resetSilently();
    }

    /** Serialises enabled state, key and settings. */
    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("enabled", enabled);
        o.addProperty("key", keyCode);
        JsonObject s = new JsonObject();
        for (Setting<?> setting : settings) s.add(setting.id, setting.toJson());
        o.add("settings", s);
        return o;
    }

    /** Reads state from JSON; unknown or malformed values keep their defaults. */
    public void fromJson(JsonObject o) {
        if (o == null) return;
        JsonElement en = o.get("enabled");
        if (en != null && en.isJsonPrimitive() && en.getAsJsonPrimitive().isBoolean()) enabled = en.getAsBoolean();
        JsonElement key = o.get("key");
        if (key != null && key.isJsonPrimitive() && key.getAsJsonPrimitive().isNumber()) keyCode = key.getAsInt();
        JsonElement s = o.get("settings");
        if (s != null && s.isJsonObject()) {
            JsonObject so = s.getAsJsonObject();
            for (Setting<?> setting : settings) setting.fromJson(so.get(setting.id));
        }
    }
}
