package com.foxzeringc.client.gui.screens;

import com.foxzeringc.FoxzeringClient;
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
import com.foxzeringc.client.render.Icons;
import com.foxzeringc.client.render.Logo;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.Compat;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * The FOXZERING main window: sidebar navigation and the active page.
 *
 * <p>All drawing happens in "virtual" pixels: the window is fitted to the screen and multiplied by
 * the user's GUI scale, so the layout never overflows on small windows.</p>
 */
public class FoxMainScreen extends Screen {
    private static final int WIN_W = 760;
    private static final int WIN_H = 440;
    private static final int SIDEBAR = 150;

    private static final String[] NAV = {"Home", "HUD", "PvP", "Combat", "Visuals", "Movement", "Tools", "Settings", "About"};
    private static final String[] NAV_ICON = {"home", "hud", "pvp", "combat", "visuals", "movement", "tools", "settings", "about"};

    private final Ui ui = new Ui();
    private final ModulesPage modulesPage = new ModulesPage();
    private final Page[] pages;
    private int current;
    private float scale = 1f;
    private float openAnim;
    private long lastNanos = System.nanoTime();

    public FoxMainScreen() {
        super(Component.literal("FOXZERING CLIENT"));
        pages = new Page[]{new HomePage(), new HudPage(), modulesPage, modulesPage, modulesPage, modulesPage,
            new ToolsPage(), new SettingsPage(), new AboutPage()};
        GeneralConfig c = GeneralConfig.get();
        if (c.general.rememberLastPage) select(c.general.lastPage);
    }

    private void select(int index) {
        current = Math.max(0, Math.min(NAV.length - 1, index));
        if (current >= 2 && current <= 5) modulesPage.setCategory(Category.values()[current - 2]);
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
        scale = fit();
        openAnim += (1f - openAnim) * Math.min(1f, dt * (GeneralConfig.get().animation.enabled ? 10f : 100f));

        float vw = width / scale;
        float vh = height / scale;
        ui.begin(graphics, mouseX / scale, mouseY / scale, dt);
        var g = ui.g;

        g.fill(0, 0, width, height, Colors.alpha(0xFF000000, Math.round(255 * GeneralConfig.get().appearance.backgroundDim * openAnim)));

        g.push(0, 0, scale);
        try {
            int wx = Math.round((vw - WIN_W) / 2f);
            int wy = Math.round((vh - WIN_H) / 2f) + Math.round((1f - openAnim) * 14f);
            drawWindow(wx, wy);
            ui.drawTooltip(Math.round(vw), Math.round(vh));
        } finally {
            g.pop();
            ui.end();
        }
    }

    private void drawWindow(int x, int y) {
        var g = ui.g;
        int r = Theme.radius() + 4;
        float pulse = GeneralConfig.get().animation.glowPulse
            ? 0.75f + 0.25f * (float) Math.sin(System.currentTimeMillis() / 700.0) : 1f;
        g.glow(x, y, WIN_W, WIN_H, r, Theme.accent(), Theme.glow() * pulse);
        g.roundRect(x, y, WIN_W, WIN_H, r, Colors.BG_MAIN);
        g.roundOutline(x, y, WIN_W, WIN_H, r, Colors.alpha(Theme.accentDark(), 200));

        // sidebar
        g.roundRect(x + 6, y + 6, SIDEBAR, WIN_H - 12, Math.max(2, r - 2), Colors.BG_SECONDARY);
        Logo.mark(g, x + 16, y + 16, 30, true);
        g.textSpaced("FOXZERING", x + 52, y + 19, Colors.TEXT, 1, true);
        g.textSpaced("CLIENT", x + 52, y + 31, Theme.accent(), 3, false);
        g.fill(x + 16, y + 56, SIDEBAR - 22, 1, Colors.BORDER);

        float barY = ui.anim("nav.bar", y + 66 + current * 28);
        g.roundRect(x + 10, Math.round(barY) + 4, 3, 18, 1, Theme.accent());
        for (int i = 0; i < NAV.length; i++) {
            int ny = y + 66 + i * 28;
            boolean sel = i == current;
            boolean hov = ui.hover(x + 10, ny, SIDEBAR - 8, 26);
            float a = ui.anim("nav." + i, sel ? 1f : (hov ? 0.5f : 0f));
            if (a > 0.01f) g.roundRect(x + 14, ny, SIDEBAR - 16, 26, Math.max(3, Theme.radius() - 2), Colors.alpha(Theme.accentDark(), Math.round(140 * a)));
            int col = Colors.lerp(Colors.TEXT_DIM, Colors.TEXT, a);
            Icons.draw(g, NAV_ICON[i], x + 24, ny + 7, 1, sel ? Theme.accent() : col);
            g.text(NAV[i], x + 44, ny + 9, col);
            if (ui.click(x + 10, ny, SIDEBAR - 8, 26)) select(i);
        }
        g.text("v" + Compat.modVersion(FoxzeringClient.MOD_ID), x + 16, y + WIN_H - 22, Colors.TEXT_DIM);
        g.text("MC " + Compat.mcVersion(), x + 16, y + WIN_H - 34, Colors.alpha(Colors.TEXT_DIM, 150));

        // close button
        if (ui.iconButton(x + WIN_W - 28, y + 12, 18, "close", "Close")) onClose();

        // content
        int cx = x + SIDEBAR + 22;
        int cy = y + 18;
        int cw = WIN_W - SIDEBAR - 22 - 16;
        int ch = WIN_H - 18 - 14;
        pages[current].render(ui, cx, cy, cw - 24, ch);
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
