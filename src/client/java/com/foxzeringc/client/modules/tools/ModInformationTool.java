package com.foxzeringc.client.modules.tools;

import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.gui.components.ScrollArea;
import com.foxzeringc.client.gui.components.TextField;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.utils.TextUtil;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Searchable list of all loaded mods (library jars nested inside other mods are hidden). */
public final class ModInformationTool implements Tool {
    private final List<ModContainer> mods = new ArrayList<>();
    private final TextField filter = new TextField(24);
    private final ScrollArea scroll = new ScrollArea();

    @Override
    public String name() {
        return "Mod Information";
    }

    @Override
    public String description() {
        return "Browse every loaded mod and its version.";
    }

    @Override
    public String icon() {
        return "box";
    }

    @Override
    public void onOpen() {
        mods.clear();
        for (ModContainer m : FabricLoader.getInstance().getAllMods()) {
            if (m.getContainingMod().isEmpty()) mods.add(m);
        }
        mods.sort(Comparator.comparing(m -> m.getMetadata().getName().toLowerCase(Locale.ROOT)));
    }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        ui.dim(x, y + 5, mods.size() + " mods loaded");
        filter.draw(ui, x + w - 8 - 190, y, 190, "Filter mods...", true);
        String q = filter.text.toLowerCase(Locale.ROOT);
        scroll.begin(ui, x, y + 26, w, h - 26);
        int cy = scroll.originY();
        for (ModContainer m : mods) {
            String name = m.getMetadata().getName();
            String id = m.getMetadata().getId();
            if (!q.isEmpty() && !name.toLowerCase(Locale.ROOT).contains(q) && !id.toLowerCase(Locale.ROOT).contains(q)) continue;
            if (scroll.visible(cy, 30)) {
                ui.card(x, cy, w - 8, 28, false);
                ui.g.text(TextUtil.clip(name, 34), x + 10, cy + 5, Theme.text());
                ui.g.text(id, x + 10, cy + 16, Theme.textDim());
                ui.g.textRight(TextUtil.clip(m.getMetadata().getVersion().getFriendlyString(), 28), x + w - 18, cy + 10, Theme.textDim());
            }
            cy += 32;
        }
        scroll.end(ui, cy - scroll.originY());
    }

    @Override
    public boolean keyPressed(int code) {
        return filter.key(code);
    }

    @Override
    public boolean capturingInput() {
        return filter.focused;
    }
}
