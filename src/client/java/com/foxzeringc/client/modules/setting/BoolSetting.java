package com.foxzeringc.client.modules.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** On/off option. */
public final class BoolSetting extends Setting<Boolean> {
    public BoolSetting(String id, String name, String description, boolean defaultValue) {
        super(id, name, description, defaultValue);
    }

    /** @return the primitive value. */
    public boolean on() {
        return value;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean()) {
            value = element.getAsBoolean();
        }
    }
}
