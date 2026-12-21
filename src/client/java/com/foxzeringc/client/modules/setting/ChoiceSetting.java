package com.foxzeringc.client.modules.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Option chosen from a fixed list; stored by index. */
public final class ChoiceSetting extends Setting<Integer> {
    public final String[] options;

    public ChoiceSetting(String id, String name, String description, int def, String... options) {
        super(id, name, description, def);
        this.options = options;
    }

    @Override
    protected Integer sanitize(Integer candidate) {
        return Math.floorMod(candidate, options.length);
    }

    /** @return the selected index. */
    public int index() {
        return value;
    }

    /** @return the selected label. */
    public String label() {
        return options[value];
    }

    /** Selects the next option, wrapping around. */
    public void next() {
        set(value + 1);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            value = sanitize(element.getAsInt());
        }
    }
}
