package com.foxzeringc.client.modules.tools;

import com.foxzeringc.client.config.ConfigManager;
import com.foxzeringc.client.gui.components.ScrollArea;
import com.foxzeringc.client.gui.components.TextField;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.SystemUtil;
import com.foxzeringc.client.utils.TextUtil;

import java.util.List;

/** Named configuration profiles plus export/import of complete configuration bundles. */
public final class ConfigurationManagerTool implements Tool {
    private final TextField name = new TextField(24);
    private final ScrollArea scroll = new ScrollArea();
    private String pendingDelete = "";

    @Override
    public String name() {
        return "Configuration Manager";
    }

    @Override
    public String description() {
        return "Save, load and share configuration profiles.";
    }

    @Override
    public String icon() {
        return "save";
    }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        scroll.begin(ui, x, y, w, h);
        int top = scroll.originY();
        int cy = top;
        int cw = w - 8;
        List<String> profiles = ConfigManager.listProfiles();
        List<String> exports = ConfigManager.listExports();

        int cardH = 64;
        ui.card(x, cy, cw, cardH, false);
        ui.heading(x + 12, cy + 10, cw - 24, "New profile");
        name.draw(ui, x + 12, cy + 30, 200, "Profile name...", false);
        if (ui.button(x + 220, cy + 30, 120, 18, "Save profile", "save", true) && !name.text.isBlank()) {
            ConfigManager.saveProfile(name.text);
            name.text = "";
        }
        cy += cardH + 8;

        int ph = 34 + Math.max(1, profiles.size()) * 24;
        ui.card(x, cy, cw, ph, false);
        ui.heading(x + 12, cy + 10, cw - 24, "Profiles");
        int ry = cy + 28;
        if (profiles.isEmpty()) ui.dim(x + 12, ry + 6, "No profiles saved yet.");
        for (String p : profiles) {
            ui.g.text(TextUtil.clip(p.replace(".json", ""), 28), x + 12, ry + 6, Theme.text());
            boolean armed = pendingDelete.equals(p);
            if (ui.button(x + cw - 12 - 70, ry, 70, 18, armed ? "Confirm" : "Delete", null, armed)) {
                if (armed) {
                    ConfigManager.deleteProfile(p);
                    pendingDelete = "";
                } else {
                    pendingDelete = p;
                }
            }
            if (ui.button(x + cw - 12 - 70 - 74, ry, 70, 18, "Load", "download", false)) ConfigManager.loadProfile(p);
            ry += 24;
        }
        cy += ph + 8;

        int shown = Math.min(5, exports.size());
        int eh = 58 + Math.max(1, shown) * 24;
        ui.card(x, cy, cw, eh, false);
        ui.heading(x + 12, cy + 10, cw - 24, "Export / import");
        if (ui.button(x + 12, cy + 28, 120, 18, "Export now", "upload", true)) ConfigManager.export();
        if (ui.button(x + 140, cy + 28, 130, 18, "Open exports", "folder", false)) SystemUtil.openFolder(ConfigManager.exportsDir());
        ry = cy + 54;
        if (exports.isEmpty()) ui.dim(x + 12, ry + 6, "No exported files yet.");
        for (int i = 0; i < shown; i++) {
            ui.g.text(TextUtil.clip(exports.get(i), 36), x + 12, ry + 6, Theme.text());
            if (ui.button(x + cw - 12 - 70, ry, 70, 18, "Import", "download", false)) {
                ConfigManager.importFile(ConfigManager.exportsDir().resolve(exports.get(i)));
            }
            ry += 24;
        }
        cy += eh + 8;
        ui.g.text(ConfigManager.lastMessage(), x + 4, cy + 2, Theme.accent());
        cy += 16;
        scroll.end(ui, cy - top);
    }

    @Override
    public boolean keyPressed(int code) {
        return name.key(code);
    }

    @Override
    public boolean capturingInput() {
        return name.focused;
    }
}
