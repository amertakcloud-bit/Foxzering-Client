package com.foxzeringc.client.modules.tools;

import com.foxzeringc.client.gui.components.ScrollArea;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.keybind.KeybindManager;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.modules.ModuleManager;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.Compat;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.List;

/** Overview of every FOXZERING keybind with conflict detection (against vanilla keys too). */
public final class KeybindManagerTool implements Tool {
    private final ScrollArea scroll = new ScrollArea();
    private Module capturing;
    private String message = "";
    private List<String> conflicts = List.of();
    private long lastScan;

    @Override
    public String name() {
        return "Keybind Manager";
    }

    @Override
    public String description() {
        return "See, change and clear all module keybinds.";
    }

    @Override
    public String icon() {
        return "keyboard";
    }

    @Override
    public void onOpen() {
        lastScan = 0;
    }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        long now = System.currentTimeMillis();
        if (now - lastScan > 1000) {
            conflicts = KeybindManager.findConflicts();
            lastScan = now;
        }
        scroll.begin(ui, x, y, w, h);
        int top = scroll.originY();
        int cy = top;
        int cw = w - 8;

        int ch = 34 + Math.max(1, conflicts.size()) * 14;
        ui.card(x, cy, cw, ch, false);
        ui.heading(x + 12, cy + 10, cw - 24, "Conflicts");
        if (conflicts.isEmpty()) ui.g.text("No conflicts found.", x + 12, cy + 28, Colors.GREEN);
        for (int i = 0; i < conflicts.size(); i++) ui.g.text(conflicts.get(i), x + 12, cy + 28 + i * 14, Colors.YELLOW);
        cy += ch + 8;

        ui.g.text("Open GUI", x + 12, cy + 7, Theme.text());
        ui.g.textRight(Compat.keyName(KeybindManager.openKeyCode()), x + cw - 12, cy + 7, Theme.accent());
        cy += 22;
        if (!message.isEmpty()) {
            ui.g.text(message, x + 12, cy, Theme.accent());
            cy += 14;
        }
        for (Module m : ModuleManager.all()) {
            if (scroll.visible(cy, 26)) {
                ui.card(x, cy, cw, 24, false);
                ui.g.text(m.name, x + 10, cy + 8, Theme.text());
                ui.g.text(m.category.label, x + 170, cy + 8, Theme.textDim());
                String label = capturing == m ? "Press key..." : Compat.keyName(m.getKeyCode());
                if (ui.button(x + cw - 10 - 150, cy + 3, 90, 18, label, null, capturing == m)) capturing = capturing == m ? null : m;
                if (ui.button(x + cw - 10 - 56, cy + 3, 56, 18, "Clear", null, false)) {
                    KeybindManager.bind(m, Compat.NO_KEY);
                    message = "";
                }
            }
            cy += 28;
        }
        scroll.end(ui, cy - top);
    }

    @Override
    public boolean keyPressed(int code) {
        if (capturing == null) return false;
        Module m = capturing;
        capturing = null;
        if (code == InputConstants.KEY_ESCAPE) return true;
        int key = (code == InputConstants.KEY_BACKSPACE || code == InputConstants.KEY_DELETE) ? Compat.NO_KEY : code;
        String conflict = KeybindManager.bind(m, key);
        message = conflict == null ? "" : "Key already used by: " + conflict;
        lastScan = 0;
        return true;
    }

    @Override
    public boolean capturingInput() {
        return capturing != null;
    }
}
