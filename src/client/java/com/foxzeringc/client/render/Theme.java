package com.foxzeringc.client.render;

import com.foxzeringc.client.config.GeneralConfig;

/** Resolves theme colours and shape settings from the active configuration. */
public final class Theme {
    /** Accent presets: {name, primary, dark}. */
    public static final String[] PRESET_NAMES = {"Fox Red", "Crimson", "Ember", "Rose", "Blood"};
    private static final int[] PRIMARY = {0xFFE50914, 0xFFDC143C, 0xFFFF4500, 0xFFFF2D6F, 0xFFB00020};
    private static final int[] DARK = {0xFF8B0000, 0xFF7A0C24, 0xFF8B2500, 0xFF7D1238, 0xFF4A0010};

    private Theme() {}

    private static int idx() {
        int i = GeneralConfig.get().theme.accentPreset;
        return Math.max(0, Math.min(PRIMARY.length - 1, i));
    }

    /** @return the primary accent colour. */
    public static int accent() {
        return PRIMARY[idx()];
    }

    /** @return the dark accent colour. */
    public static int accentDark() {
        return DARK[idx()];
    }

    /** @return glow strength from 0 to 1. */
    public static float glow() {
        return GeneralConfig.get().theme.glow;
    }

    /** @return corner radius for cards. */
    public static int radius() {
        return GeneralConfig.get().appearance.cornerRadius;
    }
}
