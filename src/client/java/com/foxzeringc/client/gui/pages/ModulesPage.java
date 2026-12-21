package com.foxzeringc.client.gui.pages;

import com.foxzeringc.client.gui.components.ModuleList;
import com.foxzeringc.client.gui.components.TextField;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.ModuleManager;
import com.foxzeringc.client.render.Colors;

/** Module browser with category chips and a search box. */
public final class ModulesPage implements Page {
    private Category category;
    private final TextField search = new TextField(24);
    private final ModuleList list = new ModuleList();

    /** Selects the category filter (null = all). */
    public void setCategory(Category category) {
        this.category = category;
    }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        ui.g.textBold(category == null ? "All Modules" : category.label + " Modules", x, y, Colors.TEXT);
        ui.dim(x, y + 13, "Enable features, bind keys and tune settings. Click a card to expand it.");

        search.draw(ui, x + w - 170, y + 22, 170, "Search modules...", true);
        int cx = x;
        if (ui.chip(cx, y + 24, "All", category == null)) category = null;
        cx += ui.chipWidth("All") + 4;
        for (Category c : Category.values()) {
            if (ui.chip(cx, y + 24, c.label, category == c)) category = c;
            cx += ui.chipWidth(c.label) + 4;
        }
        list.render(ui, x, y + 52, w, h - 52, ModuleManager.search(category, search.text));
    }

    @Override
    public boolean keyPressed(int code) {
        return list.keyPressed(code) || search.key(code);
    }

    @Override
    public boolean capturingInput() {
        return list.isCapturing() || search.focused;
    }
}
