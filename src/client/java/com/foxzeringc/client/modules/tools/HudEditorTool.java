package com.foxzeringc.client.modules.tools;

import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.gui.screens.HudEditorScreen;
import com.foxzeringc.client.hud.HudModule;
import com.foxzeringc.client.modules.ModuleManager;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.utils.Compat;

/** Entry point to the drag-and-drop HUD editor. */
public final class HudEditorTool implements Tool {
    @Override
    public String name() {
        return "HUD Editor";
    }

    @Override
    public String description() {
        return "Drag, resize and recolour HUD elements.";
    }

    @Override
    public String icon() {
        return "hud";
    }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        int cw = w - 8;
        ui.card(x, y, cw, 96, false);
        ui.heading(x + 12, y + 10, cw - 24, "HUD editor");
        ui.dim(x + 12, y + 28, "Drag elements to move them, scroll over one to resize it, pick colours in the bottom panel.");
        ui.dim(x + 12, y + 40, "Positions are saved to hud.json and survive window and GUI-scale changes.");
        if (ui.button(x + 12, y + 62, 140, 22, "Open HUD Editor", "hud", true)) Compat.openScreen(new HudEditorScreen());
        if (ui.button(x + 160, y + 62, 140, 22, "Reset all positions", "reset", false)) {
            for (HudModule m : ModuleManager.hudModules()) m.resetPosition();
        }
        int enabled = 0;
        for (HudModule m : ModuleManager.hudModules()) if (m.isEnabled()) enabled++;
        ui.g.text(enabled + " of " + ModuleManager.hudModules().size() + " HUD elements enabled", x + 4, y + 106, Theme.textDim());
    }
}
