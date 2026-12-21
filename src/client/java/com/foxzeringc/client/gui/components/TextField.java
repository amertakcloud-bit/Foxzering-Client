package com.foxzeringc.client.gui.components;

import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Icons;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.Compat;
import com.mojang.blaze3d.platform.InputConstants;

/**
 * Single-line text input for the immediate-mode GUI.
 *
 * <p>Input is read from key-press events (letters, digits, space, a few symbols and backspace)
 * instead of vanilla character events, which keeps it independent of the SDL text-input state
 * introduced in Minecraft 26.3. Capital letters are not supported; names are lower-case.</p>
 */
public final class TextField {
    public String text = "";
    public boolean focused;
    private final int maxLength;

    public TextField(int maxLength) {
        this.maxLength = maxLength;
    }

    /** Draws the field at (x, y) with height 18. */
    public void draw(Ui ui, int x, int y, int w, String hint, boolean searchIcon) {
        boolean hov = ui.hover(x, y, w, 18);
        if (ui.clicked) {
            focused = hov;
            if (hov) ui.clicked = false;
        }
        int r = Math.max(3, Theme.radius() - 2);
        ui.g.roundRect(x, y, w, 18, r, Colors.BG_SECONDARY);
        ui.g.roundOutline(x, y, w, 18, r, focused ? Theme.accent() : (hov ? Colors.alpha(Theme.accentDark(), 220) : Colors.BORDER));
        int tx = x + 6;
        if (searchIcon) {
            Icons.draw(ui.g, "search", x + 5, y + 3, 1, Colors.TEXT_DIM);
            tx += 15;
        }
        if (text.isEmpty() && !focused) {
            ui.g.text(hint, tx, y + 5, Colors.alpha(Colors.TEXT_DIM, 150));
        } else {
            String shown = text;
            while (shown.length() > 1 && ui.g.width(shown) > w - (tx - x) - 12) shown = shown.substring(1);
            ui.g.text(shown, tx, y + 5, Colors.TEXT);
            if (focused && (System.currentTimeMillis() / 500) % 2 == 0) {
                ui.g.fill(tx + ui.g.width(shown) + 1, y + 4, 1, 10, Theme.accent());
            }
        }
    }

    /** Handles a key press; returns true if the key was consumed. */
    public boolean key(int code) {
        if (!focused) return false;
        if (code == InputConstants.KEY_ESCAPE) {
            focused = false;
            return true;
        }
        if (code == InputConstants.KEY_BACKSPACE) {
            if (!text.isEmpty()) text = text.substring(0, text.length() - 1);
            return true;
        }
        String name = Compat.keyName(code);
        String add = switch (name) {
            case "SPACE" -> " ";
            case "MINUS" -> "-";
            case "PERIOD" -> ".";
            default -> name.length() == 1 ? name.toLowerCase(java.util.Locale.ROOT) : null;
        };
        if (add != null && text.length() < maxLength) text += add;
        return true;
    }
}
