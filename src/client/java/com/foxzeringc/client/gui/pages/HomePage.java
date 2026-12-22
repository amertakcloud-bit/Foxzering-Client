package com.foxzeringc.client.gui.pages;

import com.foxzeringc.FoxzeringClient;
import com.foxzeringc.client.config.GeneralConfig;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.gui.screens.HudEditorScreen;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.modules.ModuleManager;
import com.foxzeringc.client.modules.tools.PerformanceMonitor;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.render.Icons;
import com.foxzeringc.client.render.Logo;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.Compat;
import com.foxzeringc.client.utils.TextUtil;

import java.util.function.IntConsumer;

/**
 * Dashboard laid out like the reference design: a large hero panel with pill tabs, a right column
 * of quick controls, and three cards underneath (performance, session, appearance).
 */
public final class HomePage implements Page {
    private static final String[] QUICK = {"fps", "keystrokes", "armor_status"};
    private static final String[] QUICK_ICON = {"gauge", "keyboard", "shield"};
    private static final int GAP = 10;

    private final IntConsumer navigate;

    public HomePage(IntConsumer navigate) {
        this.navigate = navigate;
    }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        Gfx g = ui.g;
        int rightW = 250;
        int leftW = w - rightW - GAP;
        int topH = Math.round(h * 0.50f);
        int botY = y + topH + GAP;
        int botH = h - topH - GAP;

        hero(ui, x, y, leftW, topH);
        quick(ui, x + leftW + GAP, y, rightW, topH);

        int c1 = Math.round(leftW * 0.52f);
        int c2 = leftW - c1 - GAP;
        performance(ui, x, botY, c1, botH);
        session(ui, x + c1 + GAP, botY, c2, botH);
        appearance(ui, x + leftW + GAP, botY, rightW, botH);
    }

    // ------------------------------------------------------------------ hero

    private void hero(Ui ui, int x, int y, int w, int h) {
        Gfx g = ui.g;
        ui.card(x, y, w, h, false);
        g.textBold("FOXZERING CLIENT", x + 18, y + 16, Theme.text());
        g.text("Premium PvP client  |  " + Compat.mcVersion(), x + 18, y + 31, Theme.textDim());

        String[] tabs = {"HUD", "PvP", "Combat", "Tools"};
        int[] target = {1, 2, 3, 6};
        int tx = x + w - 18;
        for (int i = tabs.length - 1; i >= 0; i--) {
            tx -= ui.chipWidth(tabs[i]);
            if (ui.chip(tx, y + 16, tabs[i], false)) navigate.accept(target[i]);
            tx -= 6;
        }

        int cx = x + w / 2;
        int cy = y + h / 2 - 6;
        float pulse = GeneralConfig.get().animation.glowPulse ? 0.8f + 0.2f * (float) Math.sin(System.currentTimeMillis() / 600.0) : 1f;
        g.glow(cx - 40, cy - 40, 80, 80, 40, Theme.accent(), Theme.glow() * pulse);
        Logo.mark(g, cx - 38, cy - 38, 76, false);
        g.textSpaced("FOXZERING", cx - 44, cy + 46, Theme.text(), 2, true);
        String ver = "Client " + Compat.modVersion(FoxzeringClient.MOD_ID);
        g.text(ver, cx - g.width(ver) / 2, cy + 62, Theme.textDim());

        if (ui.button(x + 18, y + h - 38, 150, 24, "Open HUD Editor", "hud", true)) Compat.openScreen(new HudEditorScreen());
        int fps = Compat.fps();
        g.textRight(fps + " FPS", x + w - 18, y + h - 38, Theme.textDim());
        g.roundRect(x + w - 118, y + h - 22, 100, 4, 2, Theme.hover());
        g.roundRect(x + w - 118, y + h - 22, Math.max(4, Math.min(100, Math.round(fps / 2.4f))), 4, 2, Theme.accent());
    }

    // ------------------------------------------------------------------ quick controls

    private void quick(Ui ui, int x, int y, int w, int h) {
        Gfx g = ui.g;
        ui.card(x, y, w, h, false);
        g.textBold("Quick controls", x + 16, y + 14, Theme.text());
        int ry = y + 38;
        for (int i = 0; i < QUICK.length; i++) {
            Module m = ModuleManager.byId(QUICK[i]);
            if (m == null) continue;
            g.roundRect(x + 14, ry, 30, 30, 15, Theme.secondary());
            Icons.drawSized(g, QUICK_ICON[i], x + 21, ry + 7, 16, m.isEnabled() ? Theme.accent() : Theme.textDim());
            g.text(TextUtil.clip(m.name, 20), x + 52, ry + 4, Theme.text());
            g.text(m.category.label, x + 52, ry + 17, Theme.textDim());
            boolean nv = ui.toggle(x + w - 14 - 26, ry + 8, "home:" + m.id, m.isEnabled());
            if (nv != m.isEnabled()) m.setEnabled(nv);
            ry += 38;
        }
        // highlighted row: active modules
        int rh = 40;
        int ay = ry + 2;
        boolean hov = ui.hover(x + 12, ay, w - 24, rh);
        g.roundRect(x + 12, ay, w - 24, rh, 20, Theme.accent());
        if (hov) g.glow(x + 12, ay, w - 24, rh, 20, Theme.accent(), Theme.glow());
        g.roundRect(x + 18, ay + 6, 28, 28, 14, Colors.alpha(0xFFFFFFFF, 60));
        Icons.drawSized(g, "bolt", x + 24, ay + 12, 16, Theme.onAccent());
        g.text("Active modules", x + 54, ay + 8, Theme.onAccent());
        g.text(ModuleManager.enabledCount() + " of " + ModuleManager.all().size() + " enabled", x + 54, ay + 21, Colors.alpha(Theme.onAccent(), 200));
        if (ui.click(x + 12, ay, w - 24, rh)) navigate.accept(2);
        if (ui.button(x + 12, y + h - 36, w - 24, 24, "Open Settings", "settings", false)) navigate.accept(7);
    }

    // ------------------------------------------------------------------ bottom cards

    private void performance(Ui ui, int x, int y, int w, int h) {
        Gfx g = ui.g;
        ui.card(x, y, w, h, false);
        g.textBold("Performance", x + 16, y + 14, Theme.text());
        g.text("Last 60 seconds", x + 16, y + 28, Theme.textDim());
        int n = PerformanceMonitor.count();
        int gx = x + 16, gy = y + 46, gw = w - 32, gh = h - 46 - 40;
        int max = 60;
        for (int i = 0; i < n; i++) max = Math.max(max, PerformanceMonitor.fps(i));
        for (int i = 0; i < n; i++) {
            int f = PerformanceMonitor.fps(i);
            int bh = Math.max(2, Math.round(gh * f / (float) max));
            int bw = Math.max(1, gw / PerformanceMonitor.SIZE - 1);
            int bx = gx + Math.round(i * (gw / (float) PerformanceMonitor.SIZE));
            g.roundRect(bx, gy + gh - bh, bw, bh, 1, Colors.lerp(Theme.hover(), Theme.accent(), Math.min(1f, f / 144f)));
        }
        if (n == 0) g.text("Collecting samples...", gx, gy + gh / 2 - 4, Theme.textDim());
        Runtime rt = Runtime.getRuntime();
        float mem = (rt.totalMemory() - rt.freeMemory()) / (float) rt.maxMemory();
        g.text("Memory", x + 16, y + h - 26, Theme.textDim());
        g.textRight(TextUtil.fmt(mem * 100, 0) + "%", x + w - 16, y + h - 26, Theme.text());
        g.roundRect(x + 16, y + h - 12, w - 32, 4, 2, Theme.hover());
        g.roundRect(x + 16, y + h - 12, Math.max(4, Math.round((w - 32) * mem)), 4, 2, Theme.accent());
    }

    private void session(Ui ui, int x, int y, int w, int h) {
        Gfx g = ui.g;
        ui.card(x, y, w, h, false);
        g.textBold("Session", x + 16, y + 14, Theme.text());
        String server = TextUtil.clip(Compat.serverLabel(), 22);
        g.text(server, x + 16, y + 28, Theme.textDim());
        int ping = Compat.ping();
        int ry = y + 50;
        g.roundRect(x + 12, ry, w - 24, 44, Math.max(6, Theme.radius() - 2), Theme.secondary());
        g.text("Ping", x + 24, ry + 8, Theme.textDim());
        g.textBold(Compat.inWorld() && ping >= 0 ? ping + " ms" : "--", x + 24, ry + 22, Theme.text());
        Module cross = ModuleManager.byId("hit_indicator");
        if (cross != null) {
            g.text("Hit marker", x + w - 24 - 26 - 60, ry + 8, Theme.textDim());
            boolean nv = ui.toggle(x + w - 24 - 26, ry + 8, "home:hit", cross.isEnabled());
            if (nv != cross.isEnabled()) cross.setEnabled(nv);
        }
        if (ui.button(x + 12, y + h - 40, w - 24, 28, "Screenshots & tools", "camera", false)) navigate.accept(6);
    }

    private void appearance(Ui ui, int x, int y, int w, int h) {
        Gfx g = ui.g;
        ui.card(x, y, w, h, false);
        g.textBold("Appearance", x + 16, y + 14, Theme.text());
        g.text(Theme.isLight() ? "Light mode" : "Dark mode", x + 16, y + 28, Theme.textDim());
        boolean light = ui.toggle(x + w - 16 - 26, y + 16, "home:theme", Theme.isLight());
        if (light != Theme.isLight()) Theme.toggleMode();

        String[] icons = {"hud", "pvp", "combat", "visuals", "movement"};
        int[] target = {1, 2, 3, 4, 5};
        int cx = x + 16;
        int step = (w - 32 - 30) / (icons.length - 1);
        for (int i = 0; i < icons.length; i++) {
            int bx = cx + i * step;
            boolean hov = ui.hover(bx, y + 56, 30, 30);
            g.roundRect(bx, y + 56, 30, 30, 15, hov ? Theme.hover() : Theme.secondary());
            Icons.drawSized(g, icons[i], bx + 7, y + 63, 16, hov ? Theme.accent() : Theme.textDim());
            if (ui.click(bx, y + 56, 30, 30)) navigate.accept(target[i]);
        }
        g.text("Accent", x + 16, y + 100, Theme.textDim());
        for (int i = 0; i < Theme.PRESET_NAMES.length; i++) {
            int sx = x + 16 + i * 26;
            boolean sel = GeneralConfig.get().theme.accentPreset == i;
            g.roundRect(sx, y + 118, 18, 18, 9, Theme.presetColor(i));
            if (sel) g.roundOutline(sx - 3, y + 115, 24, 24, 12, Theme.text());
            if (ui.click(sx, y + 118, 18, 18)) {
                GeneralConfig.get().theme.accentPreset = i;
                com.foxzeringc.client.config.ConfigManager.markDirty();
            }
            if (ui.hover(sx, y + 118, 18, 18)) ui.tooltip = Theme.PRESET_NAMES[i];
        }
        GeneralConfig.Appearance ap = GeneralConfig.get().appearance;
        g.text("GUI scale", x + 16, y + h - 44, Theme.textDim());
        g.textRight(TextUtil.fmt(ap.guiScale, 2) + "x", x + w - 16, y + h - 44, Theme.text());
        double nv = ui.slider("home:scale", x + 16, y + h - 26, w - 32, ap.guiScale, 0.6, 1.6);
        if (Math.abs(nv - ap.guiScale) > 1e-6) {
            ap.guiScale = (float) Math.round(nv * 20) / 20f;
            com.foxzeringc.client.config.ConfigManager.markDirty();
        }
    }
}
