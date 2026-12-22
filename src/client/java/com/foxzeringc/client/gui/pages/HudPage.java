package com.foxzeringc.client.gui.pages;

import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.gui.components.ModuleList;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.gui.screens.HudEditorScreen;
import com.foxzeringc.client.hud.HudLayout;
import com.foxzeringc.client.hud.HudModule;
import com.foxzeringc.client.render.Icons;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.modules.ModuleManager;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.utils.Compat;

import java.util.ArrayList;
import java.util.List;

/** HUD overview: element list with quick settings and the entry point to the HUD editor. */
public final class HudPage implements Page {
    private final ModuleList list = new ModuleList();

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        ui.g.textBold("HUD", x, y, Theme.text());
        ui.dim(x, y + 13, "Every element can be dragged, resized and recoloured in the HUD editor.");
        if (ui.button(x, y + 26, 130, 20, "Open HUD Editor", "hud", true)) {
            Compat.openScreen(new HudEditorScreen());
        }
        if (ui.button(x + 138, y + 26, 130, 20, "Auto-arrange", "layers", false)) {
            HudLayout.arrangeAll(ui.g, Compat.guiWidth(), Compat.guiHeight());
        }
        int hits = HudLayout.collisions(ui.g, Compat.guiWidth(), Compat.guiHeight()).size();
        if (hits > 0) {
            Icons.drawSized(ui.g, "warning", x + 280, y + 30, 12, Colors.RED);
            ui.g.text(hits + " overlapping pair(s) - open the editor or press Auto-arrange", x + 298, y + 30, Colors.RED);
        } else {
            Icons.drawSized(ui.g, "check", x + 280, y + 30, 12, Colors.GREEN);
            ui.g.text("No overlaps", x + 298, y + 30, Colors.GREEN);
        }
        List<Module> mods = new ArrayList<>(ModuleManager.hudModules());
        list.render(ui, x, y + 54, w, h - 54, mods);
    }

    @Override
    public boolean keyPressed(int code) {
        return list.keyPressed(code);
    }

    @Override
    public boolean capturingInput() {
        return list.isCapturing();
    }
}
