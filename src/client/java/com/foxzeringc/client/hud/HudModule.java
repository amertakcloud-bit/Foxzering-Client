package com.foxzeringc.client.hud;

import com.foxzeringc.client.config.GeneralConfig;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.modules.setting.BoolSetting;
import com.foxzeringc.client.modules.setting.ColorSetting;
import com.foxzeringc.client.modules.setting.NumberSetting;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.render.Theme;
import com.google.gson.JsonObject;

/**
 * A module that draws a movable, resizable HUD element.
 *
 * <p>The position is stored as a fraction of the GUI size so that it survives window
 * and GUI-scale changes. Scale, colour and background are regular settings, so they
 * are saved with the module and shown in the module card as well as the HUD editor.</p>
 */
public abstract class HudModule extends Module {
    /** Inner padding of the element background in pixels. */
    public static final int PAD = 4;

    public final NumberSetting scale;
    public final ColorSetting color;
    public final BoolSetting background;
    public final NumberSetting opacity;

    private float fx;
    private float fy;
    private final float defaultFx;
    private final float defaultFy;
    private int failures;
    private boolean placed;

    protected HudModule(String id, String name, String description, Category category,
                        boolean defaultEnabled, float defaultFx, float defaultFy) {
        super(id, name, description, category, defaultEnabled);
        this.defaultFx = defaultFx;
        this.defaultFy = defaultFy;
        this.fx = defaultFx;
        this.fy = defaultFy;
        this.scale = add(new NumberSetting("scale", "Scale", "Size of the HUD element", 1.0, 0.5, 3.0, 0.1, 1));
        this.color = add(new ColorSetting("color", "Text colour", "Colour of the text", Colors.TEXT));
        this.opacity = add(new NumberSetting("opacity", "Opacity", "Transparency of text and background", 1.0, 0.2, 1.0, 0.05, 2));
        this.background = add(new BoolSetting("background", "Background", "Draw a rounded panel behind the element", defaultBackground()));
    }

    /** @return whether the background panel is on by default (override with a constant). */
    protected boolean defaultBackground() {
        return true;
    }

    /** @return width of the content in unscaled pixels. */
    protected abstract int contentWidth(Gfx g, boolean preview);

    /** @return height of the content in unscaled pixels. */
    protected abstract int contentHeight(boolean preview);

    /** Draws the content with its top-left corner at (x, y) in unscaled pixels. */
    protected abstract void drawContent(Gfx g, int x, int y, boolean preview);

    /** @return the text colour including the element opacity. */
    protected int textColor() {
        return Colors.mulAlpha(color.argb(), opacity.f());
    }

    /** @return true if the user positioned this element manually (otherwise the default layout is used). */
    public boolean isPlaced() {
        return placed;
    }

    /** Forgets the manual position so that the default layout places the element again. */
    public void clearPlacement() {
        placed = false;
    }

    /** Sets the position chosen by the default layout (not saved, not manual). */
    public void setAutoPosition(int px, int py, int guiW, int guiH) {
        fx = Math.max(0f, Math.min(1f, px / (float) Math.max(1, guiW)));
        fy = Math.max(0f, Math.min(1f, py / (float) Math.max(1, guiH)));
    }

    /** @return the total unscaled width including padding. */
    public int boxWidth(Gfx g, boolean preview) {
        return contentWidth(g, preview) + PAD * 2;
    }

    /** @return the total unscaled height including padding. */
    public int boxHeight(boolean preview) {
        return contentHeight(preview) + PAD * 2;
    }

    /**
     * Computes the on-screen rectangle.
     *
     * @return {x, y, width, height} in GUI pixels (already multiplied by scale)
     */
    public int[] bounds(Gfx g, boolean preview, int guiW, int guiH) {
        float s = scale.f();
        int w = Math.round(boxWidth(g, preview) * s);
        int h = Math.round(boxHeight(preview) * s);
        int x = Math.max(0, Math.min(guiW - w, Math.round(fx * guiW)));
        int y = Math.max(0, Math.min(guiH - h, Math.round(fy * guiH)));
        return new int[]{x, y, w, h};
    }

    /** Moves the element so its top-left corner is at the given GUI pixel position. */
    public void setPixelPosition(int px, int py, int guiW, int guiH) {
        float nx = Math.max(0f, Math.min(1f, px / (float) Math.max(1, guiW)));
        float ny = Math.max(0f, Math.min(1f, py / (float) Math.max(1, guiH)));
        if (nx != fx || ny != fy || !placed) {
            fx = nx;
            fy = ny;
            placed = true;
            com.foxzeringc.client.config.ConfigManager.markDirty();
        }
    }

    /** Restores the default position and scale. */
    public void resetPosition() {
        fx = defaultFx;
        fy = defaultFy;
        placed = false;
        scale.reset();
        HudLayout.invalidate();
        com.foxzeringc.client.config.ConfigManager.markDirty();
    }

    @Override
    public void resetToDefaultsSilently() {
        super.resetToDefaultsSilently();
        fx = defaultFx;
        fy = defaultFy;
        placed = false;
    }

    @Override
    public void resetToDefaults() {
        super.resetToDefaults();
        fx = defaultFx;
        fy = defaultFy;
        placed = false;
        HudLayout.invalidate();
    }

    /**
     * Renders the element. Exceptions are contained so a faulty element can never crash the HUD;
     * after three consecutive failures the module disables itself.
     */
    public void renderHud(Gfx g, boolean preview, int guiW, int guiH, float alpha) {
        int[] b = bounds(g, preview, guiW, guiH);
        float s = scale.f();
        g.push(b[0], b[1], s);
        try {
            int w = Math.round(b[2] / s);
            int h = Math.round(b[3] / s);
            if (background.on() && GeneralConfig.get().hud.backgrounds) {
                g.roundRect(0, 0, w, h, 3, Colors.mulAlpha(0xFF0C0C0C, 0.72f * alpha * opacity.f()));
                g.roundOutline(0, 0, w, h, 3, Colors.mulAlpha(Theme.accentDark(), 0.55f * alpha * opacity.f()));
            }
            drawContent(g, PAD, PAD, preview);
            failures = 0;
        } catch (RuntimeException e) {
            if (++failures >= 3) {
                com.foxzeringc.FoxzeringClient.LOGGER.error("HUD element {} failed repeatedly and was disabled", id, e);
                setEnabled(false);
            }
        } finally {
            g.pop();
        }
    }

    /** Position as JSON for hud.json. */
    public JsonObject positionToJson() {
        JsonObject o = new JsonObject();
        if (placed) {
            o.addProperty("x", fx);
            o.addProperty("y", fy);
        }
        return o;
    }

    /** Reads the position from hud.json. */
    public void positionFromJson(JsonObject o) {
        if (o == null) return;
        if (o.has("x") && o.has("y")) placed = true;
        if (o.has("x") && o.get("x").isJsonPrimitive()) fx = Math.max(0f, Math.min(1f, o.get("x").getAsFloat()));
        if (o.has("y") && o.get("y").isJsonPrimitive()) fy = Math.max(0f, Math.min(1f, o.get("y").getAsFloat()));
    }
}
