package com.foxzeringc.client.gui.pages;

import com.foxzeringc.client.gui.components.ModuleList;
import com.foxzeringc.client.gui.components.TextField;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.modules.ModuleManager;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.render.Icons;
import com.foxzeringc.client.render.Theme;

/** Module browser: scrolling module cards on the left, category filter and search panel on the right. */
public final class ModulesPage implements Page {
    private static final int SIDE_W = 214;

    private Category category;
    private final TextField search = new TextField(24);
    private final ModuleList list = new ModuleList();

    /** Selects the category filter (null = all). */
    public void setCategory(Category category) {
        this.category = category;
    }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        Gfx g = ui.g;
        int listW = w - SIDE_W - 10;
        g.textBold(category == null ? "All modules" : category.label, x, y + 2, Theme.text());
        g.text("Enable features, bind keys and tune settings. Click a card to expand it.", x, y + 18, Theme.textDim());
        list.render(ui, x, y + 40, listW, h - 40, ModuleManager.search(category, search.text));

        int sx = x + listW + 10;
        ui.card(sx, y, SIDE_W, h, false);
        g.textBold("Filter", sx + 16, y + 14, Theme.text());
        search.draw(ui, sx + 12, y + 36, SIDE_W - 24, "Search modules...", true);
        int ry = y + 66;
        ry = row(ui, sx, ry, "All modules", "grid", null, ModuleManager.all().size());
        for (Category c : Category.values()) ry = row(ui, sx, ry, c.label, c.icon, c, ModuleManager.search(c, "").size());
        int on = 0;
        for (Module m : ModuleManager.all()) if (m.isEnabled()) on++;
        g.text(on + " enabled", sx + 16, y + h - 22, Theme.textDim());
    }

    private int row(Ui ui, int sx, int ry, String label, String icon, Category c, int count) {
        Gfx g = ui.g;
        boolean sel = category == c;
        boolean hov = ui.hover(sx + 10, ry, SIDE_W - 20, 36);
        float a = ui.anim("cat:" + label, sel ? 1f : 0f);
        float hv = ui.anim("cath:" + label, hov ? 1f : 0f);
        int r = Math.max(6, Theme.radius() - 2);
        if (hv > 0.01f && !sel) g.roundRect(sx + 10, ry, SIDE_W - 20, 36, r, Theme.secondary());
        if (a > 0.01f) g.roundRect(sx + 10, ry, SIDE_W - 20, 36, r, com.foxzeringc.client.render.Colors.alpha(Theme.accent(), Math.round(255 * a)));
        int ic = com.foxzeringc.client.render.Colors.lerp(Theme.textDim(), Theme.onAccent(), a);
        Icons.drawSized(g, icon, sx + 20, ry + 10, 16, ic);
        g.text(label, sx + 44, ry + 13, com.foxzeringc.client.render.Colors.lerp(Theme.text(), Theme.onAccent(), a));
        g.textRight(String.valueOf(count), sx + SIDE_W - 22, ry + 13, com.foxzeringc.client.render.Colors.lerp(Theme.textDim(), Theme.onAccent(), a));
        if (ui.click(sx + 10, ry, SIDE_W - 20, 36)) category = c;
        return ry + 40;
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
