package com.foxzeringc.client.ui.theme;

import java.util.List;
import java.util.Objects;

public final class Theme {

    public record ThemePreset(
            String id,
            String name,
            int accent,
            int accentHover,
            int accentSubtle,
            int canvas,
            int surface,
            int surfaceElevated,
            int surfacePressed,
            int border,
            int borderHover,
            int textPrimary,
            int textSecondary,
            int textMuted,
            int danger
    ) {
        public ThemePreset {
            Objects.requireNonNull(id, "Theme id must not be null");
            Objects.requireNonNull(name, "Theme name must not be null");
        }
    }

    public static final ThemePreset OBSIDIAN = new ThemePreset(
            "obsidian", "Foxzering Dark",
            0xFFD9D9D9, 0xFFFFFFFF, 0x1FFFFFFF, 0xFF1A1A1A, 0xFF333333, 0xFF3D3D3D, 0xFF262626, 0xFF444444, 0xFF666666, 0xFFF5F5F5, 0xFFB0B0B0, 0xFF7A7A7A, 0xFFEF4444);

    public static final ThemePreset CARBON_SLATE = new ThemePreset(
            "carbon_slate", "Foxzering White",
            0xFF222222, 0xFF000000, 0x1F000000, 0xFFFFFFFF, 0xFFEDEDED, 0xFFE2E2E2, 0xFFD6D6D6, 0xFFD0D0D0, 0xFFAAAAAA, 0xFF111111, 0xFF555555, 0xFF888888, 0xFFDC2626);

    public static final ThemePreset HIGH_CONTRAST = new ThemePreset(
            "high_contrast", "High-Contrast",
            0xFFFFFFFF, 0xFFE5E5E5, 0x33FFFFFF, 0xFF000000, 0xFF0A0A0A, 0xFF171717, 0xFF050505, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFE5E5E5, 0xFFA3A3A3, 0xFFFF4444);

    private static final List<ThemePreset> PRESETS = List.of(OBSIDIAN, CARBON_SLATE, HIGH_CONTRAST);
    private static volatile ThemePreset active = OBSIDIAN;

    private Theme() {
    }

    public static List<ThemePreset> getPresets() {
        return PRESETS;
    }

    public static ThemePreset getActive() {
        return active;
    }

    public static void setActive(ThemePreset preset) {
        active = Objects.requireNonNull(preset, "Active theme preset must not be null");
    }

    public static boolean setActiveById(String id) {
        if (id == null) {
            return false;
        }
        for (ThemePreset preset : PRESETS) {
            if (preset.id().equalsIgnoreCase(id)) {
                active = preset;
                return true;
            }
        }
        return false;
    }

    public static ThemePreset getById(String id) {
        if (id != null) {
            for (ThemePreset preset : PRESETS) {
                if (preset.id().equalsIgnoreCase(id)) {
                    return preset;
                }
            }
        }
        return OBSIDIAN;
    }
}
