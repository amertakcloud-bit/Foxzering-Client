package com.foxzeringc.client.modules.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Bounded numeric option rendered as a slider. */
public final class NumberSetting extends Setting<Double> {
    public final double min;
    public final double max;
    public final double step;
    public final int decimals;

    public NumberSetting(String id, String name, String description, double def, double min, double max, double step, int decimals) {
        super(id, name, description, def);
        this.min = min;
        this.max = max;
        this.step = step;
        this.decimals = decimals;
    }

    @Override
    protected Double sanitize(Double candidate) {
        double v = Math.max(min, Math.min(max, candidate));
        if (step > 0) v = Math.round(v / step) * step;
        return Math.max(min, Math.min(max, v));
    }

    /** @return value as double. */
    public double val() {
        return value;
    }

    /** @return value as float. */
    public float f() {
        return value.floatValue();
    }

    /** @return value rounded to int. */
    public int i() {
        return (int) Math.round(value);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement element) {
        if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            value = sanitize(element.getAsDouble());
        }
    }
}
