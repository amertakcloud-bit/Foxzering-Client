package com.foxzeringc.client.gui.screens;

import com.foxzeringc.client.config.ConfigManager;
import com.foxzeringc.client.config.GeneralConfig;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.gui.pages.AboutPage;
import com.foxzeringc.client.gui.pages.HomePage;
import com.foxzeringc.client.gui.pages.HudPage;
import com.foxzeringc.client.gui.pages.ModulesPage;
import com.foxzeringc.client.gui.pages.Page;
import com.foxzeringc.client.gui.pages.SettingsPage;
import com.foxzeringc.client.gui.pages.ToolsPage;
import com.foxzeringc.client.keybind.KeybindManager;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.render.Icons;
import com.foxzeringc.client.render.Logo;
import com.foxzeringc.client.render.Theme;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * The FOXZERING main window: an icon rail on the left and a grid of rounded panels on the right,
 * matching the reference layout. Everything is drawn in "virtual" pixels so that the window is
 * fitted to the screen and multiplied by the user's GUI scale.
 */
public class FoxMainScreen extends Screen {
    public static final int WIN_W = 860;
    public static final int WIN_H = 520;
    private static final int RAIL = 54;

    private static final String[] NAV = {"Home", "HUD", "PvP", "Combat", "Visuals", "Movement", "Tools", "Settings", "About"};
    private static final String[] NAV_ICON = {"home", "hud", "pvp", "combat", "visuals", "movement", "tools", "settings", "about"};
    /** Nav indices after which a divider line is drawn. */
    private static final int[] DIVIDER_AFTER = {1, 5};

    private final Ui ui = new Ui();
    private final ModulesPage modulesPage = new ModulesPage();
    private final Page[] pages;
    private int current;
    private float pageT = 1f;
    private float scale = 1f;
    private float openAnim;
    private long lastNanos = System.nanoTime();

    public FoxMainScreen() {
        super(Component.literal("FOXZERING CLIENT"));
        pages = new Page[]{new HomePage(this::select), new HudPage(), modulesPage, modulesPage, modulesPage, modulesPage,
            new ToolsPage(), new SettingsPage(), new AboutPage()};
        GeneralConfig c = GeneralConfig.get();
        if (c.general.rememberLastPage) current = clampIndex(c.general.lastPage);
        applyCategory();
    }

    private static int clampIndex(int i) {
        return Math.max(0, Math.min(NAV.length - 1, i));
    }

    private void applyCategory() {
        if (current >= 2 && current <= 5) modulesPage.setCategory(Category.values()[current - 2]);
    }

    /** Switches page (also used by the Home dashboard shortcuts). */
    public void select(int index) {
        int next = clampIndex(index);
        if (next != current || (next >= 2 && next <= 5)) pageT = 0f;
        current = next;
        applyCategory();
        GeneralConfig.get().general.lastPage = current;
        ConfigManager.markDirty();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private float fit() {
        float user = GeneralConfig.get().appearance.guiScale;
        float fitScale = Math.min((width - 16f) / WIN_W, (height - 16f) / WIN_H);
        return Math.max(0.35f, Math.min(user, fitScale));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        long now = System.nanoTime();
        float dt = (now - lastNanos) / 1.0e9f;
        lastNanos = now;
        Theme.update(dt);
        scale = fit();
        boolean anim = GeneralConfig.get().animation.enabled;
        openAnim += (1f - openAnim) * Math.min(1f, dt * (anim ? 10f : 100f));
        pageT = Math.min(1f, pageT + dt * (anim ? 6f : 100f));

        float vw = width / scale;
        float vh = height / scale;
        ui.begin(graphics, mouseX / scale, mouseY / scale, dt);
        Gfx g = ui.g;
        g.fill(0, 0, width, height, Colors.alpha(0xFF000000, Math.round(255 * GeneralConfig.get().appearance.backgroundDim * openAnim)));

        g.push(0, 0, scale);
        try {
            int wx = Math.round((vw - WIN_W) / 2f);
            int wy = Math.round((vh - WIN_H) / 2f) + Math.round((1f - openAnim) * 16f);
            drawWindow(wx, wy);
            ui.drawTooltip(Math.round(vw), Math.round(vh));
        } finally {
            g.pop();
            ui.end();
        }
    }

    private void drawWindow(int x, int y) {
        Gfx g = ui.g;
        int r = Theme.radius() + 6;
        float pulse = GeneralConfig.get().animation.glowPulse
            ? 0.75f + 0.25f * (float) Math.sin(System.currentTimeMillis() / 700.0) : 1f;
        g.glow(x, y, WIN_W, WIN_H, r, Theme.accent(), Theme.glow() * pulse * 0.8f);
        g.roundRect(x, y + 3, WIN_W, WIN_H, r, Colors.alpha(0xFF000000, Theme.isLight() ? 30 : 90));
        g.roundRect(x, y, WIN_W, WIN_H, r, Theme.bg());
        g.roundOutline(x, y, WIN_W, WIN_H, r, Theme.border());

        drawRail(x + 10, y + 10, WIN_H - 20);

        int cx = x + 10 + RAIL + 10;
        int cy = y + 12;
        int cw = WIN_W - (cx - x) - 14;
        int ch = WIN_H - 24;
        float slide = (1f - pageT) * 10f;
        g.push(0, slide, 1f);
        try {
            pages[current].render(ui, cx, cy, cw, ch);
        } finally {
            g.pop();
        }
        if (pageT < 1f) g.fill(cx - 4, cy - 4, cw + 8, ch + 8, Colors.alpha(Theme.bg(), Math.round(255 * (1f - pageT) * (1f - pageT))));

        if (ui.iconButton(x + WIN_W - 22, y + 4, 16, "close", "Close")) onClose();
    }

    private void drawRail(int x, int y, int h) {
        Gfx g = ui.g;
        int r = Theme.radius() + 2;
        g.roundRect(x, y + 2, RAIL, h, r, Colors.alpha(0xFF000000, Theme.isLight() ? 14 : 60));
        g.roundRect(x, y, RAIL, h, r, Theme.panel());
        g.roundOutline(x, y, RAIL, h, r, Theme.border());
        Logo.mark(g, x + (RAIL - 30) / 2, y + 12, 30, true);

        int ny = y + 56;
        g.fill(x + 12, ny - 6, RAIL - 24, 1, Theme.border());
        for (int i = 0; i < NAV.length; i++) {
            int bx = x + (RAIL - 36) / 2;
            boolean sel = i == current;
            boolean hov = ui.hover(bx, ny, 36, 36);
            float a = ui.anim("nav." + i, sel ? 1f : 0f);
            float hv = ui.anim("navh." + i, hov ? 1f : 0f);
            int rr = Math.max(4, Theme.radius() - 2);
            if (hv > 0.01f) g.roundRect(bx, ny, 36, 36, rr, Colors.alpha(Theme.hover(), Math.round(255 * hv)));
            if (a > 0.01f) {
                g.roundRect(bx, ny, 36, 36, rr, Colors.alpha(Theme.accent(), Math.round(255 * a)));
                g.glow(bx, ny, 36, 36, rr, Theme.accent(), Theme.glow() * a * 0.8f);
            }
            int ic = Colors.lerp(Colors.lerp(Theme.textDim(), Theme.text(), hv), Theme.onAccent(), a);
            Icons.drawSized(g, NAV_ICON[i], bx + 9, ny + 9, 18, ic);
            if (hov) ui.tooltip = NAV[i];
            if (ui.click(bx, ny, 36, 36)) select(i);
            ny += 42;
            for (int d : DIVIDER_AFTER) {
                if (d == i) {
                    g.fill(x + 12, ny - 3, RAIL - 24, 1, Theme.border());
                    ny += 8;
                }
            }
        }

        // theme toggle (bottom)
        int tx = x + (RAIL - 36) / 2;
        int ty = y + h - 46;
        boolean light = Theme.isLight();
        boolean hov = ui.hover(tx, ty, 36, 36);
        float hv = ui.anim("theme.hover", hov ? 1f : 0f);
        g.roundRect(tx, ty, 36, 36, 18, Colors.lerp(Theme.secondary(), Theme.hover(), hv));
        Icons.drawSized(g, light ? "sun" : "moon", tx + 9, ty + 9, 18, Colors.lerp(Theme.textDim(), Theme.accent(), hv));
        if (hov) ui.tooltip = light ? "Switch to dark mode" : "Switch to light mode";
        if (ui.click(tx, ty, 36, 36)) Theme.toggleMode();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            ui.clicked = true;
            ui.down = true;
        } else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            ui.rightClicked = true;
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            ui.down = false;
            ui.released = true;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        ui.wheel += (float) scrollY;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int code = event.key();
        if (pages[current].keyPressed(code)) return true;
        if (pages[current].capturingInput()) return true;
        if (code == InputConstants.KEY_ESCAPE || KeybindManager.isOpenKey(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        ConfigManager.markDirty();
        ui.clearAnims();
        super.onClose();
    }
}
