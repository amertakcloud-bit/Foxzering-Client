package com.foxzeringc.client.config;

/**
 * Plain data object saved as {@code config.json}. Every field has a default so that missing
 * keys in an older or hand-edited file simply keep their default value.
 */
public final class GeneralConfig {
    private static GeneralConfig current = new GeneralConfig();

    public int version = 1;
    public General general = new General();
    public Appearance appearance = new Appearance();
    public ThemeCfg theme = new ThemeCfg();
    public Animation animation = new Animation();
    public Sound sound = new Sound();
    public Hud hud = new Hud();

    /** General behaviour. */
    public static final class General {
        public boolean autoSave = true;
        public boolean hudWhileScreenOpen = true;
        public boolean rememberLastPage = true;
        public int lastPage = 0;
    }

    /** Layout and size of the GUI. */
    public static final class Appearance {
        public float guiScale = 1.0f;
        public int cornerRadius = 12;
        public float backgroundDim = 0.55f;
    }

    /** Colour theme. */
    public static final class ThemeCfg {
        public boolean light = false;
        public int accentPreset = 0;
        public float glow = 0.6f;
    }

    /** GUI animation behaviour. */
    public static final class Animation {
        public boolean enabled = true;
        public float speed = 1.0f;
        public boolean glowPulse = true;
    }

    /** GUI sounds. */
    public static final class Sound {
        public boolean enabled = true;
        public float pitch = 1.0f;
    }

    /** Global HUD options. */
    public static final class Hud {
        public boolean backgrounds = true;
        public boolean shadow = true;
        public boolean snapping = true;
        public int snapDistance = 6;
        public boolean showGrid = true;
    }

    /** @return the active configuration. */
    public static GeneralConfig get() {
        return current;
    }

    /** Replaces the active configuration after validating it. */
    public static void set(GeneralConfig config) {
        config.sanitize();
        current = config;
    }

    /** Clamps all values into their valid range and repairs null sections. */
    public void sanitize() {
        if (general == null) general = new General();
        if (appearance == null) appearance = new Appearance();
        if (theme == null) theme = new ThemeCfg();
        if (animation == null) animation = new Animation();
        if (sound == null) sound = new Sound();
        if (hud == null) hud = new Hud();
        appearance.guiScale = clamp(appearance.guiScale, 0.6f, 1.6f);
        appearance.cornerRadius = Math.max(0, Math.min(16, appearance.cornerRadius));
        appearance.backgroundDim = clamp(appearance.backgroundDim, 0f, 0.9f);
        theme.accentPreset = Math.max(0, Math.min(4, theme.accentPreset));
        theme.glow = clamp(theme.glow, 0f, 1f);
        animation.speed = clamp(animation.speed, 0.3f, 3f);
        sound.pitch = clamp(sound.pitch, 0.5f, 2f);
        hud.snapDistance = Math.max(0, Math.min(20, hud.snapDistance));
        general.lastPage = Math.max(0, Math.min(8, general.lastPage));
    }

    private static float clamp(float v, float lo, float hi) {
        if (Float.isNaN(v)) return lo;
        return Math.max(lo, Math.min(hi, v));
    }
}
