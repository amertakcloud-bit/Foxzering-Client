package com.foxzeringc.client.gui.pages;

import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.modules.tools.CompatibilityCheckerTool;
import com.foxzeringc.client.modules.tools.ConfigurationManagerTool;
import com.foxzeringc.client.modules.tools.HudEditorTool;
import com.foxzeringc.client.modules.tools.KeybindManagerTool;
import com.foxzeringc.client.modules.tools.ModInformationTool;
import com.foxzeringc.client.modules.tools.PerformanceMonitorTool;
import com.foxzeringc.client.modules.tools.ResourcePackManagerTool;
import com.foxzeringc.client.modules.tools.ScreenshotManagerTool;
import com.foxzeringc.client.modules.tools.ServerInformationTool;
import com.foxzeringc.client.modules.tools.Tool;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Icons;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.TextUtil;

import java.util.List;

/** Grid of tools; opening a tool replaces the grid with the tool's own panel. */
public final class ToolsPage implements Page {
    private final List<Tool> tools = List.of(
        new ScreenshotManagerTool(), new ConfigurationManagerTool(), new KeybindManagerTool(),
        new HudEditorTool(), new PerformanceMonitorTool(), new ServerInformationTool(),
        new ModInformationTool(), new ResourcePackManagerTool(), new CompatibilityCheckerTool());
    private Tool open;

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        if (open != null) {
            if (ui.button(x, y - 2, 70, 18, "Back", "chevron_right", false)) {
                open = null;
                return;
            }
            ui.g.textBold(open.name(), x + 80, y + 2, Theme.text());
            open.render(ui, x, y + 26, w, h - 26);
            return;
        }
        ui.g.textBold("Tools", x, y, Theme.text());
        ui.dim(x, y + 13, "Utilities for screenshots, configuration, performance and more.");
        int cols = 3;
        int gap = 8;
        int cw = (w - 8 - gap * (cols - 1)) / cols;
        int ch = 74;
        for (int i = 0; i < tools.size(); i++) {
            Tool t = tools.get(i);
            int cx = x + (i % cols) * (cw + gap);
            int cy = y + 32 + (i / cols) * (ch + gap);
            boolean hov = ui.hover(cx, cy, cw, ch);
            ui.card(cx, cy, cw, ch, hov);
            if (hov) ui.g.glow(cx, cy, cw, ch, Theme.radius(), Theme.accent(), Theme.glow() * 0.5f);
            Icons.draw(ui.g, t.icon(), cx + 12, cy + 12, 2, Theme.accent());
            ui.g.text(t.name(), cx + 44, cy + 14, Theme.text());
            ui.g.text(TextUtil.clip(t.description(), Math.max(10, cw / 6)), cx + 12, cy + 44, Theme.textDim());
            if (ui.click(cx, cy, cw, ch)) {
                open = t;
                t.onOpen();
            }
        }
    }

    @Override
    public boolean keyPressed(int code) {
        return open != null && open.keyPressed(code);
    }

    @Override
    public boolean capturingInput() {
        return open != null && open.capturingInput();
    }
}
