package com.foxzeringc.client.gui.components;

import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Theme;

/**
 * Vertically scrolling region with smooth wheel movement and a thin scrollbar.
 * Usage: {@code begin(...)}, draw at {@link #originY()} offsets, then {@code end(contentHeight)}.
 */
public final class ScrollArea {
    private float scroll;
    private float target;
    private int contentHeight;
    private int x;
    private int y;
    private int w;
    private int h;

    /** Starts the region: handles wheel input and sets the clip rectangle. */
    public void begin(Ui ui, int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        int max = Math.max(0, contentHeight - h);
        if (ui.hover(x, y, w, h) && ui.wheel != 0) {
            target -= ui.wheel * 26f;
            ui.wheel = 0;
        }
        target = Math.max(0, Math.min(max, target));
        scroll += (target - scroll) * Math.min(1f, ui.dt * 18f);
        if (Math.abs(target - scroll) < 0.3f) scroll = target;
        ui.pushClip(x, y, w, h);
    }

    /** @return the y coordinate where content starts (already scrolled). */
    public int originY() {
        return y - Math.round(scroll);
    }

    /** @return the visible top edge. */
    public int viewTop() {
        return y;
    }

    /** @return the visible bottom edge. */
    public int viewBottom() {
        return y + h;
    }

    /** @return true if an item at [top, top+height) is at least partly visible. */
    public boolean visible(int top, int height) {
        return top + height >= y && top <= y + h;
    }

    /** Ends the region and draws the scrollbar. */
    public void end(Ui ui, int contentHeightPx) {
        ui.popClip();
        contentHeight = contentHeightPx;
        int max = Math.max(0, contentHeight - h);
        if (max > 0) {
            int trackX = x + w - 3;
            int thumbH = Math.max(18, Math.round(h * (h / (float) contentHeight)));
            int thumbY = y + Math.round((h - thumbH) * (scroll / max));
            ui.g.roundRect(trackX, y, 2, h, 1, Colors.alpha(0xFFFFFFFF, 14));
            ui.g.roundRect(trackX, thumbY, 2, thumbH, 1, Colors.alpha(Theme.accent(), 200));
        }
    }

    /** Jumps back to the top. */
    public void reset() {
        scroll = 0;
        target = 0;
    }
}
