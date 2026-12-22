package com.foxzeringc.client.gui.pages;

import com.foxzeringc.client.config.ConfigManager;
import com.foxzeringc.client.config.GeneralConfig;
import com.foxzeringc.client.gui.components.ScrollArea;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.keybind.KeybindManager;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.Compat;
import com.foxzeringc.client.utils.SystemUtil;
import com.foxzeringc.client.utils.TextUtil;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.List;

/** All client settings: general, appearance, theme, animation, sound, keybinds, HUD, import/export and reset. */
public final class SettingsPage implements Page {
    private static final int ROW = 24;

    private final ScrollArea scroll = new ScrollArea();
    private int cy;
    private int px;
    private int pw;
    private boolean changed;
    private boolean capturingOpen;
    private long resetAskedAt;

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        GeneralConfig c = GeneralConfig.get();
        scroll.begin(ui, x, y, w, h);
        int top = scroll.originY();
        cy = top;
        px = x;
        pw = w - 8;
        changed = false;

        section(ui, "General", 3);
        c.general.autoSave = toggle(ui, "Auto-save configuration", "gen.save", c.general.autoSave);
        c.general.hudWhileScreenOpen = toggle(ui, "Show HUD while a menu is open", "gen.hud", c.general.hudWhileScreenOpen);
        c.general.rememberLastPage = toggle(ui, "Remember last GUI page", "gen.page", c.general.rememberLastPage);
        endSection();

        section(ui, "Appearance & GUI scale", 3);
        c.appearance.guiScale = (float) slider(ui, "GUI scale", "ap.scale", c.appearance.guiScale, 0.6, 1.6, 2);
        c.appearance.cornerRadius = (int) Math.round(slider(ui, "Corner radius", "ap.radius", c.appearance.cornerRadius, 0, 16, 0));
        c.appearance.backgroundDim = (float) slider(ui, "Background dim", "ap.dim", c.appearance.backgroundDim, 0, 0.9, 2);
        endSection();

        section(ui, "Theme", 3);
        boolean light = toggle(ui, "Light mode", "th.light", c.theme.light);
        if (light != c.theme.light) c.theme.light = light;
        int chipX = px + 14;
        ui.g.text("Accent colour", chipX, cy + 5, Theme.textDim());
        int cx = px + pw - 14;
        for (int i = Theme.PRESET_NAMES.length - 1; i >= 0; i--) {
            String n = Theme.PRESET_NAMES[i];
            cx -= ui.chipWidth(n);
            if (ui.chip(cx, cy + 1, n, c.theme.accentPreset == i)) {
                c.theme.accentPreset = i;
                changed = true;
            }
            cx -= 4;
        }
        cy += ROW;
        c.theme.glow = (float) slider(ui, "Glow strength", "th.glow", c.theme.glow, 0, 1, 2);
        endSection();

        section(ui, "Animations", 3);
        c.animation.enabled = toggle(ui, "Enable animations", "an.on", c.animation.enabled);
        c.animation.speed = (float) slider(ui, "Animation speed", "an.speed", c.animation.speed, 0.3, 3, 1);
        c.animation.glowPulse = toggle(ui, "Pulsing logo glow", "an.pulse", c.animation.glowPulse);
        endSection();

        section(ui, "Sound", 2);
        c.sound.enabled = toggle(ui, "GUI click sounds", "so.on", c.sound.enabled);
        c.sound.pitch = (float) slider(ui, "Click pitch", "so.pitch", c.sound.pitch, 0.5, 2, 2);
        endSection();

        section(ui, "Keybinds", 2);
        ui.g.text("Open GUI key", px + 14, cy + 8, Theme.textDim());
        String label = capturingOpen ? "Press key..." : Compat.keyName(KeybindManager.openKeyCode());
        if (ui.button(px + pw - 14 - 110, cy + 3, 110, 18, label, null, capturingOpen)) capturingOpen = !capturingOpen;
        cy += ROW;
        ui.dim(px + 14, cy + 8, "Module keys: Tools > Keybind Manager, or the key icon on each module card.");
        cy += ROW;
        endSection();

        section(ui, "HUD", 5);
        c.hud.backgrounds = toggle(ui, "Element backgrounds", "hud.bg", c.hud.backgrounds);
        c.hud.shadow = toggle(ui, "Text shadow", "hud.shadow", c.hud.shadow);
        c.hud.snapping = toggle(ui, "Snap to edges and centre in the editor", "hud.snap", c.hud.snapping);
        c.hud.snapDistance = (int) Math.round(slider(ui, "Snap distance", "hud.dist", c.hud.snapDistance, 0, 20, 0));
        c.hud.showGrid = toggle(ui, "Show guide lines in the editor", "hud.grid", c.hud.showGrid);
        endSection();

        configSection(ui);

        if (changed) {
            c.sanitize();
            ConfigManager.markDirty();
        }
        scroll.end(ui, cy - top);
    }

    private void configSection(Ui ui) {
        List<String> exports = ConfigManager.listExports();
        int shown = Math.min(4, exports.size());
        int rows = 34 + ROW + 16 + Math.max(1, shown) * 22 + 34 + 16;
        ui.card(px, cy, pw, rows, false);
        ui.heading(px + 14, cy + 10, pw - 28, "Configuration import / export / reset");
        int y = cy + 28;
        if (ui.button(px + 14, y, 130, 20, "Export configuration", "upload", true)) ConfigManager.export();
        if (ui.button(px + 152, y, 130, 20, "Open config folder", "folder", false)) SystemUtil.openFolder(ConfigManager.dir());
        y += ROW + 2;
        ui.dim(px + 14, y, "Import (newest exports first; copy files into the exports folder):");
        y += 14;
        if (exports.isEmpty()) ui.dim(px + 14, y + 4, "No exported files yet.");
        for (int i = 0; i < shown; i++) {
            ui.g.text(TextUtil.clip(exports.get(i), 40), px + 14, y + 5, Theme.text());
            if (ui.button(px + pw - 14 - 80, y, 80, 18, "Import", "download", false)) {
                ConfigManager.importFile(ConfigManager.exportsDir().resolve(exports.get(i)));
            }
            y += 22;
        }
        if (exports.isEmpty()) y += 22;
        y += 8;
        if (ui.button(px + 14, y, 150, 20, "Reset general settings", "reset", false)) ConfigManager.resetGeneral();
        boolean armed = System.currentTimeMillis() - resetAskedAt < 4000;
        if (ui.button(px + 172, y, 190, 20, armed ? "Click again to confirm" : "Reset everything", "trash", armed)) {
            if (armed) {
                ConfigManager.resetAll();
                resetAskedAt = 0;
            } else {
                resetAskedAt = System.currentTimeMillis();
            }
        }
        ui.g.text(ConfigManager.lastMessage(), px + 14, y + 26, Theme.accent());
        cy += rows + 8;
    }

    private void section(Ui ui, String title, int rows) {
        ui.card(px, cy, pw, 34 + rows * ROW, false);
        ui.heading(px + 14, cy + 10, pw - 28, title);
        cy += 30;
    }

    private void endSection() {
        cy += 12;
    }

    private boolean toggle(Ui ui, String label, String id, boolean value) {
        ui.g.text(label, px + 14, cy + 8, Theme.textDim());
        boolean nv = ui.toggle(px + pw - 14 - 26, cy + 5, "set:" + id, value);
        if (nv != value) changed = true;
        cy += ROW;
        return nv;
    }

    private double slider(Ui ui, String label, String id, double value, double min, double max, int decimals) {
        ui.g.text(label, px + 14, cy + 8, Theme.textDim());
        ui.g.textRight(TextUtil.fmt(value, decimals), px + pw - 14, cy + 8, Theme.text());
        double nv = ui.slider("set:" + id, px + pw - 14 - 180, cy + 5, 120, value, min, max);
        if (Math.abs(nv - value) > 1e-9) changed = true;
        cy += ROW;
        return nv;
    }

    @Override
    public boolean keyPressed(int code) {
        if (!capturingOpen) return false;
        capturingOpen = false;
        if (code != InputConstants.KEY_ESCAPE) KeybindManager.setOpenKey(code);
        return true;
    }

    @Override
    public boolean capturingInput() {
        return capturingOpen;
    }
}
