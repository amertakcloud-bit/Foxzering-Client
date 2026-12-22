package com.foxzeringc.client.modules.tools;

import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.Compat;

/** Live FPS graph, statistics and memory usage. */
public final class PerformanceMonitorTool implements Tool {
    @Override
    public String name() {
        return "Performance Monitor";
    }

    @Override
    public String description() {
        return "Live FPS graph and memory usage.";
    }

    @Override
    public String icon() {
        return "gauge";
    }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        int n = PerformanceMonitor.count();
        int min = Integer.MAX_VALUE, max = 0;
        long sum = 0;
        for (int i = 0; i < n; i++) {
            int f = PerformanceMonitor.fps(i);
            min = Math.min(min, f);
            max = Math.max(max, f);
            sum += f;
        }
        if (n == 0) min = 0;
        int cw = w - 8;
        int gap = 8;
        int sw = (cw - gap * 3) / 4;
        String[] labels = {"FPS NOW", "AVERAGE", "MINIMUM", "MAXIMUM"};
        String[] values = {String.valueOf(Compat.fps()), String.valueOf(n == 0 ? 0 : sum / n), String.valueOf(min), String.valueOf(max)};
        for (int i = 0; i < 4; i++) {
            int sx = x + i * (sw + gap);
            ui.card(sx, y, sw, 42, false);
            ui.g.text(labels[i], sx + 10, y + 8, Theme.textDim());
            ui.g.textBold(values[i], sx + 10, y + 22, Theme.text());
        }

        int gy = y + 50;
        int gh = 110;
        ui.card(x, gy, cw, gh + 24, false);
        ui.heading(x + 12, gy + 8, cw - 24, "FPS - last 60 seconds");
        int gx = x + 12;
        int gw = cw - 24;
        int top = gy + 24;
        int scaleMax = Math.max(60, max + max / 10);
        ui.g.fill(gx, top + gh - 8 - Math.round((gh - 8) * 60f / scaleMax), gw, 1, Colors.alpha(Theme.textDim(), 70));
        for (int i = 0; i < n; i++) {
            int f = PerformanceMonitor.fps(i);
            int bh = Math.max(1, Math.round((gh - 8) * (f / (float) scaleMax)));
            int bx = gx + Math.round(i * (gw / (float) PerformanceMonitor.SIZE));
            int bw = Math.max(1, Math.round(gw / (float) PerformanceMonitor.SIZE) - 1);
            ui.g.fill(bx, top + gh - 8 - bh, bw, bh, Colors.lerp(Theme.accentDark(), Theme.accent(), Math.min(1f, f / 144f)));
        }
        if (n == 0) ui.dim(gx, top + 10, "Collecting samples...");

        int my = gy + gh + 32;
        Runtime rt = Runtime.getRuntime();
        long used = rt.totalMemory() - rt.freeMemory();
        long limit = rt.maxMemory();
        ui.card(x, my, cw, 74, false);
        ui.heading(x + 12, my + 8, cw - 24, "Memory & system");
        float ratio = Math.min(1f, used / (float) limit);
        ui.g.roundRect(x + 12, my + 26, cw - 24, 8, 3, 0xFF050505);
        ui.g.roundRect(x + 13, my + 27, Math.max(2, Math.round((cw - 26) * ratio)), 6, 2, Colors.lerp(Theme.accentDark(), Theme.accent(), ratio));
        ui.g.text("Heap " + (used / (1024 * 1024)) + " / " + (limit / (1024 * 1024)) + " MB", x + 12, my + 40, Theme.text());
        ui.dim(x + 12, my + 54, "CPU threads: " + rt.availableProcessors() + "   Java " + System.getProperty("java.version")
            + "   Render distance: " + Compat.mc().options.renderDistance().get());
    }
}
