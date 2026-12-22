package com.foxzeringc.client.gui.components;

import com.foxzeringc.client.config.GeneralConfig;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.render.Icons;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.Compat;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.HashMap;
import java.util.Map;

/**
 * Small immediate-mode GUI toolkit.
 *
 * <p>Pages call widget methods every frame with explicit coordinates (in "virtual" GUI pixels,
 * i.e. after the user's GUI scale). Widgets draw themselves and return the user's interaction, so
 * there are no widget objects to create, register or clean up. Animations are stored in a map
 * that is owned by the screen and discarded when the screen closes.</p>
 */
public final class Ui {
    /** Drawing toolkit for the current frame. */
    public final Gfx g = new Gfx();
    /** Mouse position in virtual coordinates. */
    public float mx;
    public float my;
    /** Left click happened this frame and was not consumed yet. */
    public boolean clicked;
    /** Right click happened this frame and was not consumed yet. */
    public boolean rightClicked;
    /** Left button currently held. */
    public boolean down;
    /** Left button was released this frame. */
    public boolean released;
    /** Pending wheel movement (positive = up). */
    public float wheel;
    /** Seconds since the previous frame. */
    public float dt = 0.016f;
    /** Tooltip requested by a widget this frame. */
    public String tooltip;

    private final Map<String, Float> anims = new HashMap<>();
    private String activeId;
    private boolean clipOn;
    private int cx;
    private int cy;
    private int cw;
    private int ch;

    /** Starts a frame. */
    public void begin(GuiGraphicsExtractor graphics, float mouseX, float mouseY, float deltaSeconds) {
        g.begin(graphics);
        mx = mouseX;
        my = mouseY;
        dt = Math.max(0.0001f, Math.min(0.1f, deltaSeconds));
        tooltip = null;
    }

    /** Ends a frame: clears one-shot input flags. */
    public void end() {
        clicked = false;
        rightClicked = false;
        released = false;
        wheel = 0;
        if (!down) activeId = null;
    }

    // ------------------------------------------------------------------ input helpers

    /** Pushes a clip rectangle (also limits hover detection). Pair with {@link #popClip()}. */
    public void pushClip(int x, int y, int w, int h) {
        clipOn = true;
        cx = x;
        cy = y;
        cw = w;
        ch = h;
        g.clip(x, y, w, h);
    }

    /** Pops the clip rectangle. */
    public void popClip() {
        g.endClip();
        clipOn = false;
    }

    /** @return true if the mouse is inside the rectangle (and inside the active clip). */
    public boolean hover(int x, int y, int w, int h) {
        if (mx < x || my < y || mx >= x + w || my >= y + h) return false;
        return !clipOn || (mx >= cx && my >= cy && mx < cx + cw && my < cy + ch);
    }

    /** Consumes a left click inside the rectangle. */
    public boolean click(int x, int y, int w, int h) {
        if (clicked && hover(x, y, w, h)) {
            clicked = false;
            playClick();
            return true;
        }
        return false;
    }

    /** Consumes a right click inside the rectangle. */
    public boolean rightClick(int x, int y, int w, int h) {
        if (rightClicked && hover(x, y, w, h)) {
            rightClicked = false;
            return true;
        }
        return false;
    }

    private void playClick() {
        GeneralConfig.Sound s = GeneralConfig.get().sound;
        if (s.enabled) {
            try {
                Compat.clickSound(s.pitch);
            } catch (RuntimeException ignored) {
                // sound system not ready; never fail the GUI because of a click sound
            }
        }
    }

    /** Smoothly animates a value towards a target; returns the current value. */
    public float anim(String id, float target) {
        GeneralConfig.Animation a = GeneralConfig.get().animation;
        Float cur = anims.get(id);
        if (cur == null || !a.enabled) {
            anims.put(id, target);
            return target;
        }
        float next = cur + (target - cur) * Math.min(1f, dt * 14f * a.speed);
        if (Math.abs(next - target) < 0.002f) next = target;
        anims.put(id, next);
        return next;
    }

    /** Clears animation state. */
    public void clearAnims() {
        anims.clear();
    }

    // ------------------------------------------------------------------ shapes

    /** Draws a rounded card. */
    public void card(int x, int y, int w, int h, boolean hovered) {
        int r = Theme.radius();
        int shadow = Theme.isLight() ? 14 : 60;
        g.roundRect(x, y + 2, w, h, r, Colors.alpha(0xFF000000, Math.round(shadow * (1f - 0.4f * Math.min(1f, Theme.glow())))));
        g.roundRect(x, y, w, h, r, hovered ? Theme.lerpPanel() : Theme.panel());
        g.roundOutline(x, y, w, h, r, hovered ? Colors.alpha(Theme.accent(), 150) : Theme.border());
    }

    /** Section heading with an accent underline. */
    public void heading(int x, int y, int w, String text) {
        g.textBold(text, x, y, Theme.text());
        g.fill(x, y + 14, w, 1, Theme.border());
    }

    /** Dim text. */
    public void dim(int x, int y, String text) {
        g.text(text, x, y, Theme.textDim());
    }

    /** Draws an icon at scale 1. */
    public void icon(String name, int x, int y, int color) {
        Icons.draw(g, name, x, y, 1, color);
    }

    // ------------------------------------------------------------------ widgets

    /** Rectangular button; returns true when clicked. */
    public boolean button(int x, int y, int w, int h, String label, String icon, boolean primary) {
        boolean hov = hover(x, y, w, h);
        float a = anim("btn:" + x + ":" + y + ":" + label, hov ? 1f : 0f);
        int r = Math.max(3, Theme.radius() - 2);
        int base = primary ? Theme.accent() : Theme.secondary();
        int top = primary ? Colors.lerp(Theme.accent(), 0xFFFFFFFF, 0.12f) : Theme.hover();
        g.roundRect(x, y, w, h, r, Colors.lerp(base, top, a));
        g.roundOutline(x, y, w, h, r, primary ? Theme.accent() : Colors.lerp(Theme.border(), Theme.accent(), a * 0.7f));
        if (primary && a > 0.01f) g.glow(x, y, w, h, r, Theme.accent(), Theme.glow() * a);
        int tw = g.width(label) + (icon != null ? 16 : 0);
        int tx = x + (w - tw) / 2;
        int ty = y + (h - 8) / 2;
        if (icon != null) {
            icon(icon, tx, y + (h - Icons.SIZE) / 2, primary ? Theme.onAccent() : Theme.text());
            tx += 16;
        }
        g.text(label, tx, ty, primary ? Theme.onAccent() : Theme.text());
        return click(x, y, w, h);
    }

    /** Square icon-only button. */
    public boolean iconButton(int x, int y, int size, String icon, String tip) {
        boolean hov = hover(x, y, size, size);
        float a = anim("ib:" + icon + ":" + x + ":" + y, hov ? 1f : 0f);
        int r = Math.max(3, Theme.radius() - 2);
        g.roundRect(x, y, size, size, r, Colors.lerp(Theme.secondary(), Theme.hover(), a));
        g.roundOutline(x, y, size, size, r, Colors.lerp(Theme.border(), Theme.accent(), a));
        icon(icon, x + (size - Icons.SIZE) / 2, y + (size - Icons.SIZE) / 2, Colors.lerp(Theme.textDim(), Theme.text(), a));
        if (hov && tip != null) tooltip = tip;
        return click(x, y, size, size);
    }

    /** Selectable chip; returns click. Width is returned through {@link #chipWidth(String)}. */
    public boolean chip(int x, int y, String label, boolean selected) {
        int w = chipWidth(label);
        boolean hov = hover(x, y, w, 16);
        float a = anim("chip:" + label + ":" + x, selected ? 1f : 0f);
        int r = Math.max(3, Theme.radius() - 2);
        g.roundRect(x, y, w, 16, r, Colors.lerp(hov ? Theme.hover() : Theme.secondary(), Theme.accent(), a));
        g.text(label, x + 7, y + 4, Colors.lerp(Colors.lerp(Theme.textDim(), Theme.text(), hov ? 0.8f : 0f), Theme.onAccent(), a));
        return click(x, y, w, 16);
    }

    /** @return the pixel width of a chip with this label. */
    public int chipWidth(String label) {
        return g.width(label) + 14;
    }

    /** On/off switch (26x13). Returns the new value. */
    public boolean toggle(int x, int y, String id, boolean on) {
        float a = anim("tg:" + id, on ? 1f : 0f);
        int w = 26;
        int h = 13;
        g.roundRect(x, y, w, h, 6, Colors.lerp(Theme.hover(), Theme.accent(), a));
        if (a > 0.05f) g.glow(x, y, w, h, 6, Theme.accent(), Theme.glow() * a * 0.8f);
        int kx = x + 2 + Math.round(a * 13);
        g.roundRect(kx, y + 2, 9, 9, 4, Colors.lerp(Theme.textDim(), 0xFFFFFFFF, a));
        return click(x - 2, y - 2, w + 4, h + 4) != on;
    }

    /** Horizontal slider (height 12); returns the new value. */
    public double slider(String id, int x, int y, int w, double value, double min, double max) {
        double span = Math.max(1e-9, max - min);
        float t = (float) ((value - min) / span);
        boolean hov = hover(x - 4, y - 3, w + 8, 16);
        if (clicked && hov) {
            clicked = false;
            activeId = id;
        }
        double result = value;
        if (down && id.equals(activeId)) {
            double nt = Math.max(0, Math.min(1, (mx - x) / (double) w));
            result = min + nt * span;
            t = (float) nt;
        }
        g.roundRect(x, y + 4, w, 4, 2, Theme.hover());
        int fillW = Math.round(t * w);
        if (fillW > 0) g.roundRect(x, y + 4, fillW, 4, 2, Theme.accent());
        float hv = anim("sl:" + id, hov || id.equals(activeId) ? 1f : 0f);
        g.roundRect(x + fillW - 5, y + 1, 10, 10, 5, Theme.accent());
        g.roundRect(x + fillW - 3, y + 3, 6, 6, 3, Colors.lerp(0xFFEEEEEE, 0xFFFFFFFF, hv));
        if (hv > 0.05f) g.glow(x + fillW - 5, y + 1, 10, 10, 5, Theme.accent(), Theme.glow() * hv * 0.8f);
        return result;
    }

    /** Colour palette row; returns the chosen colour (ARGB). */
    public int swatches(String id, int x, int y, int[] palette, int selected) {
        int result = selected;
        for (int i = 0; i < palette.length; i++) {
            int sx = x + i * 14;
            boolean sel = (palette[i] & 0xFFFFFF) == (selected & 0xFFFFFF);
            boolean hov = hover(sx, y, 12, 12);
            g.roundRect(sx, y, 12, 12, 3, palette[i]);
            if (sel) g.roundOutline(sx - 2, y - 2, 16, 16, 4, Theme.text());
            else if (hov) g.roundOutline(sx - 1, y - 1, 14, 14, 4, Colors.alpha(Theme.text(), 160));
            if (click(sx, y, 12, 12)) result = palette[i] | 0xFF000000;
        }
        return result;
    }

    /** Shows the pending tooltip near the mouse. Call last in a frame. */
    public void drawTooltip(int screenW, int screenH) {
        if (tooltip == null || tooltip.isEmpty()) return;
        int w = g.width(tooltip) + 10;
        int x = Math.min((int) mx + 10, screenW - w - 2);
        int y = Math.min((int) my + 12, screenH - 18);
        g.roundRect(x, y, w, 16, 6, Colors.alpha(Theme.text(), 235));
        g.text(tooltip, x + 5, y + 4, Theme.bg());
    }
}
