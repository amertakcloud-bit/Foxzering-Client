package com.foxzeringc.client.modules.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Opaque RGB colour option chosen from a palette. */
public final class ColorSetting extends Setting<Integer> {
    /** Palette offered by the GUI. */
    public static final int[] PALETTE = {
        0xFFFFFFFF, 0xFFA0A0A0, 0xFFE50914, 0xFFFF6B35, 0xFFFFC107,
        0xFF3DDC84, 0xFF00C2FF, 0xFF4D7CFF, 0xFFB16CFF, 0xFFFF4FA3
    };

    public ColorSetting(String id, String name, String description, int defaultColor) {
        super(id, name, description, defaultColor | 0xFF000000);
    }

    @Override
    protected Integer sanitize(Integer candidate) {
        return candidate | 0xFF000000;
    }

    /** @return ARGB colour. */
    public int argb() {
        return value;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value & 0xFFFFFF);
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            value = element.getAsInt() | 0xFF000000;
        }
    }
}
