package com.foxzeringc.client.gui.components;

import com.foxzeringc.client.keybind.KeybindManager;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.modules.setting.BoolSetting;
import com.foxzeringc.client.modules.setting.ChoiceSetting;
import com.foxzeringc.client.modules.setting.ColorSetting;
import com.foxzeringc.client.modules.setting.NumberSetting;
import com.foxzeringc.client.modules.setting.Setting;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Icons;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.Compat;
import com.foxzeringc.client.utils.TextUtil;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Scrollable list of module cards: enable switch, keybind button, description and an
 * expandable settings panel. Used by the category pages and the HUD page.
 */
public final class ModuleList {
    private static final int HEADER = 42;
    private static final int ROW = 24;

    private final ScrollArea scroll = new ScrollArea();
    private final Set<String> expanded = new HashSet<>();
    private Module capturing;
    private String message = "";
    private long messageAt;

    /** @return true while waiting for a key to bind. */
    public boolean isCapturing() {
        return capturing != null;
    }

    private int height(Module m) {
        if (!expanded.contains(m.id)) return HEADER;
        return HEADER + 6 + m.settings().size() * ROW + 26;
    }

    /** Draws the list inside the given rectangle. */
    public void render(Ui ui, int x, int y, int w, int h, List<Module> modules) {
        scroll.begin(ui, x, y, w, h);
        int cy = scroll.originY();
        int cw = w - 8;
        for (Module m : modules) {
            int ch = height(m);
            if (scroll.visible(cy, ch)) card(ui, m, x, cy, cw, ch);
            cy += ch + 6;
        }
        if (modules.isEmpty()) ui.dim(x + 4, cy + 6, "No modules match your search.");
        scroll.end(ui, cy - scroll.originY());
        if (!message.isEmpty() && System.currentTimeMillis() - messageAt < 3500) {
            ui.g.text(message, x + 4, y + h - 10, Theme.accent(), true);
        }
    }

    private String fit(Ui ui, String s, int maxWidth) {
        String out = s;
        while (out.length() > 4 && ui.g.width(out) > maxWidth) out = out.substring(0, out.length() - 2);
        return out.length() < s.length() ? out.trim() + "..." : out;
    }

    private void card(Ui ui, Module m, int x, int y, int w, int h) {
        boolean open = expanded.contains(m.id);
        boolean hov = ui.hover(x, y, w, HEADER);
        ui.card(x, y, w, h, hov);
        if (m.isEnabled()) {
            ui.g.roundRect(x + 7, y + 11, 3, HEADER - 22, 1, Theme.accent());
        }
        int tgX = x + w - 38;
        int bindW = 64;
        int bindX = tgX - 12 - bindW;

        Icons.draw(ui.g, open ? "chevron_down" : "chevron_right", x + 16, y + 15, 1, Theme.textDim());
        ui.g.text(m.name, x + 34, y + 9, m.isEnabled() ? Theme.text() : 0xFFC8C8C8, false);
        ui.g.text(fit(ui, m.description, bindX - x - 44), x + 34, y + 23, Theme.textDim());

        boolean newState = ui.toggle(tgX, y + 14, "m:" + m.id, m.isEnabled());
        if (newState != m.isEnabled()) m.setEnabled(newState);

        String label = capturing == m ? "Press key..." : Compat.keyName(m.getKeyCode());
        if (ui.button(bindX, y + 12, bindW, 18, label, null, capturing == m)) {
            capturing = capturing == m ? null : m;
        }
        if (ui.hover(bindX, y + 12, bindW, 18)) ui.tooltip = "Click, then press a key. Backspace clears.";

        if (ui.click(x, y, bindX - x - 6, HEADER)) {
            if (open) expanded.remove(m.id);
            else expanded.add(m.id);
        }

        if (!open) return;
        int ry = y + HEADER + 4;
        ui.g.fill(x + 12, ry - 3, w - 24, 1, Theme.border());
        for (Setting<?> s : m.settings()) {
            setting(ui, m, s, x + 14, ry, w - 28);
            ry += ROW;
        }
        if (ui.button(x + 14, ry + 2, 100, 18, "Reset module", "reset", false)) {
            m.resetToDefaults();
            KeybindManager.applyAll();
        }
    }

    private void setting(Ui ui, Module m, Setting<?> s, int x, int y, int w) {
        if (ui.hover(x, y, w, ROW)) ui.tooltip = s.description;
        ui.g.text(s.name, x, y + 8, Theme.textDim());
        int right = x + w;
        String id = m.id + ":" + s.id;
        if (s instanceof BoolSetting b) {
            boolean nv = ui.toggle(right - 26, y + 5, id, b.on());
            if (nv != b.on()) b.set(nv);
        } else if (s instanceof NumberSetting n) {
            ui.g.textRight(TextUtil.fmt(n.val(), n.decimals), right, y + 8, Theme.text());
            double nv = ui.slider(id, right - 170, y + 5, 110, n.val(), n.min, n.max);
            if (Math.abs(nv - n.val()) > 1e-9) n.set(nv);
        } else if (s instanceof ColorSetting c) {
            int nv = ui.swatches(id, right - ColorSetting.PALETTE.length * 14 + 2, y + 6, ColorSetting.PALETTE, c.argb());
            if ((nv & 0xFFFFFF) != (c.argb() & 0xFFFFFF)) c.set(nv);
        } else if (s instanceof ChoiceSetting c) {
            if (ui.button(right - 110, y + 3, 110, 18, c.label(), null, false)) c.next();
        }
    }

    /** Handles a key press while binding; returns true if consumed. */
    public boolean keyPressed(int code) {
        if (capturing == null) return false;
        Module m = capturing;
        capturing = null;
        if (code == InputConstants.KEY_ESCAPE) return true;
        int key = (code == InputConstants.KEY_BACKSPACE || code == InputConstants.KEY_DELETE) ? Compat.NO_KEY : code;
        String conflict = KeybindManager.bind(m, key);
        message = conflict == null ? "" : "Key already used by: " + conflict;
        messageAt = System.currentTimeMillis();
        return true;
    }
}
