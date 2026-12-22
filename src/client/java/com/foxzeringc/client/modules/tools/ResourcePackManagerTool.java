package com.foxzeringc.client.modules.tools;

import com.foxzeringc.client.gui.components.ScrollArea;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.Compat;
import com.foxzeringc.client.utils.TextUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * Enable or disable resource packs and apply the change (which reloads resources).
 * A newly enabled pack is placed on top, i.e. with the highest priority.
 */
public final class ResourcePackManagerTool implements Tool {
    private final List<Compat.PackInfo> selected = new ArrayList<>();
    private final List<Compat.PackInfo> available = new ArrayList<>();
    private final ScrollArea scroll = new ScrollArea();
    private boolean pending;
    private String message = "";

    @Override
    public String name() {
        return "Resource Pack Manager";
    }

    @Override
    public String description() {
        return "Enable, disable and reload resource packs.";
    }

    @Override
    public String icon() {
        return "layers";
    }

    @Override
    public void onOpen() {
        selected.clear();
        available.clear();
        pending = false;
        try {
            for (Compat.PackInfo p : Compat.packs()) (p.selected() ? selected : available).add(p);
        } catch (RuntimeException e) {
            message = "Could not read resource packs: " + e.getMessage();
        }
    }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        if (ui.button(x, y, 170, 20, pending ? "Apply and reload" : "Nothing to apply", "check", pending) && pending) {
            List<String> ids = new ArrayList<>();
            for (Compat.PackInfo p : selected) ids.add(p.id());
            try {
                Compat.applyPacks(ids);
                message = "Resource packs applied.";
            } catch (RuntimeException e) {
                message = "Apply failed: " + e.getMessage();
            }
            pending = false;
        }
        if (ui.button(x + 178, y, 90, 20, "Reload list", "reset", false)) onOpen();
        ui.g.text(message, x + 276, y + 6, Theme.accent());

        scroll.begin(ui, x, y + 30, w, h - 30);
        int cy = scroll.originY();
        int cw = w - 8;
        ui.heading(x, cy, cw, "Enabled (bottom = highest priority)");
        cy += 18;
        cy = list(ui, x, cy, cw, selected, true);
        cy += 6;
        ui.heading(x, cy, cw, "Available");
        cy += 18;
        cy = list(ui, x, cy, cw, available, false);
        scroll.end(ui, cy - scroll.originY());
    }

    private int list(Ui ui, int x, int cy, int cw, List<Compat.PackInfo> packs, boolean isSelected) {
        Compat.PackInfo toggle = null;
        for (Compat.PackInfo p : packs) {
            if (scroll.visible(cy, 26)) {
                ui.card(x, cy, cw, 24, false);
                ui.g.text(TextUtil.clip(p.title(), 40), x + 10, cy + 8, Theme.text());
                if (p.required()) {
                    ui.g.textRight("required", x + cw - 10, cy + 8, Theme.textDim());
                } else if (ui.button(x + cw - 10 - 80, cy + 3, 80, 18, isSelected ? "Disable" : "Enable", null, !isSelected)) {
                    toggle = p;
                }
            }
            cy += 28;
        }
        if (packs.isEmpty()) {
            ui.dim(x + 4, cy + 2, "None");
            cy += 16;
        }
        if (toggle != null) {
            if (isSelected) {
                selected.remove(toggle);
                available.add(new Compat.PackInfo(toggle.id(), toggle.title(), false, false));
            } else {
                available.remove(toggle);
                selected.add(new Compat.PackInfo(toggle.id(), toggle.title(), true, false));
            }
            pending = true;
        }
        return cy;
    }
}
