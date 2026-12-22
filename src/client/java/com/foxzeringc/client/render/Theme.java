package com.foxzeringc.client.render;

import com.foxzeringc.client.config.GeneralConfig;

/**
 * Central styling system: Dark and Light palettes with a smooth cross-fade, accent presets and
 * shape settings. Every GUI colour comes from here, so switching the mode restyles the whole client.
 */
public final class Theme {
    /** Accent presets shown in Settings. */
    public static final String[] PRESET_NAMES = {"Fox Red", "Crimson", "Ember", "Rose", "Blood"};
    private static final int[] PRIMARY = {0xFFE50914, 0xFFDC143C, 0xFFFF4500, 0xFFFF2D6F, 0xFFB00020};

    // dark / light pairs (ARGB)
    private static final int BG_D = 0xFF080808, BG_L = 0xFFF5F5F5;
    private static final int PANEL_D = 0xFF121212, PANEL_L = 0xFFFFFFFF;
    private static final int SECOND_D = 0xFF191919, SECOND_L = 0xFFEEEEEE;
    private static final int HOVER_D = 0xFF232323, HOVER_L = 0xFFE4E4E4;
    private static final int BORDER_D = 0xFF262626, BORDER_L = 0xFFDADADA;
    private static final int TEXT_D = 0xFFFFFFFF, TEXT_L = 0xFF171717;
    private static final int DIM_D = 0xFFA0A0A0, DIM_L = 0xFF6A6A6A;
    private static final int ACCENT_L = 0xFFD90000;

    private static float mix;
    private static boolean initialised;

    private Theme() {}

    /** Advances the dark/light cross-fade. Call once per GUI frame. */
    public static void update(float dt) {
        float target = isLight() ? 1f : 0f;
        if (!initialised || !GeneralConfig.get().animation.enabled) {
            mix = target;
            initialised = true;
            return;
        }
        mix += (target - mix) * Math.min(1f, dt * 9f);
        if (Math.abs(mix - target) < 0.004f) mix = target;
    }

    /** @return true when light mode is selected. */
    public static boolean isLight() {
        return GeneralConfig.get().theme.light;
    }

    /** Switches between dark and light mode (saved with the configuration). */
    public static void toggleMode() {
        GeneralConfig.get().theme.light = !isLight();
        com.foxzeringc.client.config.ConfigManager.markDirty();
    }

    private static int blend(int dark, int light) {
        return Colors.lerp(dark, light, mix);
    }

    private static int idx() {
        return Math.max(0, Math.min(PRIMARY.length - 1, GeneralConfig.get().theme.accentPreset));
    }

    /** @return window background. */
    public static int bg() { return blend(BG_D, BG_L); }

    /** @return main panel colour. */
    public static int panel() { return blend(PANEL_D, PANEL_L); }

    /** @return panel colour slightly tinted for hovered cards. */
    public static int lerpPanel() { return Colors.lerp(panel(), hover(), 0.35f); }

    /** @return secondary panel / input colour. */
    public static int secondary() { return blend(SECOND_D, SECOND_L); }

    /** @return hover colour for secondary surfaces. */
    public static int hover() { return blend(HOVER_D, HOVER_L); }

    /** @return border colour. */
    public static int border() { return blend(BORDER_D, BORDER_L); }

    /** @return primary text colour. */
    public static int text() { return blend(TEXT_D, TEXT_L); }

    /** @return secondary text colour. */
    public static int textDim() { return blend(DIM_D, DIM_L); }

    /** @return text colour used on top of accent fills. */
    public static int onAccent() { return 0xFFFFFFFF; }

    /** @return the base colour of an accent preset (for previews). */
    public static int presetColor(int i) {
        return PRIMARY[Math.max(0, Math.min(PRIMARY.length - 1, i))];
    }

    /** @return the accent colour for the current mode. */
    public static int accent() {
        int base = idx() == 0 ? PRIMARY[0] : PRIMARY[idx()];
        int light = idx() == 0 ? ACCENT_L : Colors.lerp(base, 0xFF000000, 0.12f);
        return Colors.lerp(base, light, mix);
    }

    /** @return a muted accent used for outlines and soft fills. */
    public static int accentDark() {
        int a = accent();
        return Colors.lerp(Colors.lerp(a, 0xFF000000, 0.42f), Colors.lerp(a, 0xFFFFFFFF, 0.62f), mix);
    }

    /** @return glow strength 0..1 (reduced in light mode where glows look muddy). */
    public static float glow() {
        return GeneralConfig.get().theme.glow * (1f - 0.7f * mix);
    }

    /** @return corner radius used by cards. */
    public static int radius() {
        return GeneralConfig.get().appearance.cornerRadius;
    }
}
