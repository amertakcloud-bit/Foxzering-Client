package com.foxzeringc.client.gui.screens;

import com.foxzeringc.client.config.ConfigManager;
import com.foxzeringc.client.config.GeneralConfig;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.hud.HudLayout;
import com.foxzeringc.client.hud.HudModule;
import com.foxzeringc.client.render.Icons;
import com.foxzeringc.client.modules.ModuleManager;
import com.foxzeringc.client.modules.setting.ColorSetting;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.TextUtil;
import com.foxzeringc.client.utils.Compat;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Drag-and-drop HUD editor drawn over the live game view.
 *
 * <ul>
 *   <li>Left-drag an element to move it (it snaps to screen edges and the centre).</li>
 *   <li>Scroll over an element, or use the slider, to resize it.</li>
 *   <li>Right-click an element to enable or disable it.</li>
 *   <li>Arrow keys nudge the selected element by one pixel.</li>
 * </ul>
 */
public class HudEditorScreen extends Screen {
    private final Ui ui = new Ui();
    private long lastNanos = System.nanoTime();
    private HudModule selected;
    private boolean dragging;
    private int grabX;
    private int grabY;
    private boolean snappedV;
    private boolean snappedH;
    private String status = "";
    private List<HudModule[]> collisions = List.of();

    public HudEditorScreen() {
        super(Component.literal("FOXZERING HUD Editor"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        long now = System.nanoTime();
        float dt = (now - lastNanos) / 1.0e9f;
        lastNanos = now;
        Theme.update(dt);
        ui.begin(graphics, mouseX, mouseY, dt);
        Gfx g = ui.g;
        int w = width;
        int h = height;
        HudLayout.ensure(g, w, h);
        collisions = HudLayout.collisions(g, w, h);
        GeneralConfig.Hud cfg = GeneralConfig.get().hud;

        g.fill(0, 0, w, h, Colors.alpha(0xFF000000, 90));
        if (cfg.showGrid) {
            g.fill(w / 2, 0, 1, h, Colors.alpha(Theme.accent(), snappedV ? 160 : 40));
            g.fill(0, h / 2, w, 1, Colors.alpha(Theme.accent(), snappedH ? 160 : 40));
        }

        List<HudModule> all = ModuleManager.hudModules();
        int mx0 = (int) ui.mx;
        int my0 = (int) ui.my;
        for (HudModule m : all) {
            if (m.isEnabled()) {
                m.renderHud(g, true, w, h, 1f);
            } else {
                int[] b = m.bounds(g, true, w, h);
                g.roundOutline(b[0], b[1], b[2], b[3], 3, Colors.alpha(Colors.TEXT_DIM, 90));
                if (g.width(m.name) < b[2] - 4) g.textCentered(m.name, b[0] + b[2] / 2, b[1] + b[3] / 2 - 4, Colors.alpha(Colors.TEXT_DIM, 200));
                else if (mx0 >= b[0] && my0 >= b[1] && mx0 < b[0] + b[2] && my0 < b[1] + b[3]) ui.tooltip = m.name + " (disabled)";
            }
        }
        if (!collisions.isEmpty()) {
            int pulse = 120 + Math.round(100 * (float) Math.abs(Math.sin(System.currentTimeMillis() / 300.0)));
            for (HudModule[] pair : collisions) {
                for (HudModule m : pair) {
                    int[] b = m.bounds(g, true, w, h);
                    g.roundOutline(b[0] - 2, b[1] - 2, b[2] + 4, b[3] + 4, 4, Colors.alpha(Colors.RED, pulse));
                }
            }
        }
        if (selected != null) drawSelection(g, selected);

        boolean overUi = drawChrome(g, w, h);

        if (!overUi || dragging) handlePointer(g, w, h, all);
        if (!ui.down) {
            dragging = false;
            snappedV = false;
            snappedH = false;
        }
        ui.drawTooltip(w, h);
        ui.end();
    }

    private void drawSelection(Gfx g, HudModule m) {
        int[] b = m.bounds(g, true, width, height);
        g.glow(b[0], b[1], b[2], b[3], 3, Theme.accent(), Theme.glow());
        g.roundOutline(b[0] - 1, b[1] - 1, b[2] + 2, b[3] + 2, 3, Theme.accent());
        for (int i = 0; i < 4; i++) {
            int hx = b[0] - 2 + (i % 2) * (b[2] - 2);
            int hy = b[1] - 2 + (i / 2) * (b[3] - 2);
            g.fill(hx, hy, 4, 4, Theme.text());
        }
        g.text(m.name, b[0], Math.max(2, b[1] - 12), Theme.accent(), true);
    }

    /** Draws the top bar and bottom panel. Returns true when the mouse is over one of them. */
    private boolean drawChrome(Gfx g, int w, int h) {
        // top bar
        int barW = Math.min(w - 20, 640);
        int bx = (w - barW) / 2;
        g.roundRect(bx, 8, barW, 32, 12, Colors.alpha(Theme.panel(), 240));
        g.roundOutline(bx, 8, barW, 32, 12, Theme.border());
        g.textBold("HUD Editor", bx + 14, 20, Theme.accent());
        g.text("Drag to move  |  Scroll to resize  |  Right-click to toggle", bx + 100, 20, Theme.textDim());
        boolean over = ui.hover(bx, 8, barW, 32);
        if (ui.button(bx + barW - 62 - 112, 13, 106, 22, "Auto-arrange", "layers", false)) {
            HudLayout.arrangeAll(g, w, h);
            selected = null;
            status = "Default layout restored";
        }
        if (ui.button(bx + barW - 62, 13, 54, 22, "Done", "check", true)) onClose();
        if (!collisions.isEmpty()) {
            HudModule[] first = collisions.get(0);
            String msg = "Overlap: " + first[0].name + " and " + first[1].name + (collisions.size() > 1 ? "  (+" + (collisions.size() - 1) + " more)" : "");
            int mw = g.width(msg) + 44;
            int mx = (w - mw) / 2;
            g.roundRect(mx, 46, mw, 22, 11, Colors.alpha(Colors.RED, 230));
            Icons.drawSized(g, "warning", mx + 10, 51, 12, 0xFFFFFFFF);
            g.text(msg, mx + 28, 53, 0xFFFFFFFF);
        }

        // bottom panel
        int pw = Math.min(w - 20, 660);
        int ph = 78;
        int px = (w - pw) / 2;
        int py = h - ph - 10;
        g.roundRect(px, py, pw, ph, 14, Colors.alpha(Theme.panel(), 245));
        g.roundOutline(px, py, pw, ph, 14, Theme.border());
        over |= ui.hover(px, py, pw, ph);

        if (selected == null) {
            g.text("Click an element to select it, then adjust it here.", px + 12, py + 12, Theme.textDim());
            if (ui.button(px + 12, py + 44, 130, 22, "Reset all positions", "reset", false)) {
                for (HudModule m : ModuleManager.hudModules()) m.resetPosition();
                status = "All positions reset";
            }
            if (ui.button(px + 150, py + 44, 80, 22, "Save", "save", false)) save();
        } else {
            HudModule m = selected;
            g.textBold(m.name, px + 12, py + 9, Theme.text());
            boolean on = ui.toggle(px + pw - 12 - 26, py + 8, "he.on", m.isEnabled());
            if (on != m.isEnabled()) m.setEnabled(on);
            g.textRight(on ? "Enabled" : "Disabled", px + pw - 46, py + 10, Theme.textDim());

            g.text("Scale", px + 14, py + 31, Theme.textDim());
            double s = ui.slider("he.scale", px + 54, py + 29, 110, m.scale.val(), m.scale.min, m.scale.max);
            if (Math.abs(s - m.scale.val()) > 1e-9) m.scale.set(s);
            g.text(TextUtil.fmt(m.scale.val(), 1) + "x", px + 172, py + 31, Theme.text());

            g.text("Colour", px + 214, py + 31, Theme.textDim());
            int c = ui.swatches("he.color", px + 260, py + 29, ColorSetting.PALETTE, m.color.argb());
            if ((c & 0xFFFFFF) != (m.color.argb() & 0xFFFFFF)) m.color.set(c);

            g.text("Opacity", px + 410, py + 31, Theme.textDim());
            double op = ui.slider("he.opacity", px + 462, py + 29, 100, m.opacity.val(), m.opacity.min, m.opacity.max);
            if (Math.abs(op - m.opacity.val()) > 1e-9) m.opacity.set(op);
            g.text(Math.round(m.opacity.val() * 100) + "%", px + 570, py + 31, Theme.text());

            if (ui.button(px + 12, py + 48, 100, 22, "Reset element", "reset", false)) {
                m.resetPosition();
                status = m.name + " reset";
            }
            if (ui.button(px + 120, py + 48, 80, 22, "Save", "save", true)) save();
            if (ui.button(px + 208, py + 48, 120, 22, "Deselect", "close", false)) selected = null;
        }
        if (!status.isEmpty()) g.textRight(status, px + pw - 12, py + ph - 14, Theme.accent());
        return over;
    }

    private void save() {
        ConfigManager.saveNow();
        status = "Saved to hud.json";
    }

    private void handlePointer(Gfx g, int w, int h, List<HudModule> all) {
        int mx = (int) ui.mx;
        int my = (int) ui.my;
        if (ui.clicked) {
            HudModule hit = null;
            for (int i = all.size() - 1; i >= 0 && hit == null; i--) {
                HudModule m = all.get(i);
                int[] b = m.bounds(g, true, w, h);
                if (mx >= b[0] && my >= b[1] && mx < b[0] + b[2] && my < b[1] + b[3]) hit = m;
            }
            ui.clicked = false;
            selected = hit;
            if (hit != null) {
                int[] b = hit.bounds(g, true, w, h);
                grabX = mx - b[0];
                grabY = my - b[1];
                dragging = true;
            }
        }
        if (ui.rightClicked) {
            ui.rightClicked = false;
            for (int i = all.size() - 1; i >= 0; i--) {
                HudModule m = all.get(i);
                int[] b = m.bounds(g, true, w, h);
                if (mx >= b[0] && my >= b[1] && mx < b[0] + b[2] && my < b[1] + b[3]) {
                    m.toggle();
                    selected = m;
                    break;
                }
            }
        }
        if (ui.wheel != 0) {
            HudModule target = selected;
            for (HudModule m : all) {
                int[] b = m.bounds(g, true, w, h);
                if (mx >= b[0] && my >= b[1] && mx < b[0] + b[2] && my < b[1] + b[3]) target = m;
            }
            if (target != null) {
                target.scale.set(target.scale.val() + Math.signum(ui.wheel) * 0.1);
                selected = target;
            }
            ui.wheel = 0;
        }
        if (dragging && ui.down && selected != null) {
            int[] b = selected.bounds(g, true, w, h);
            int nx = mx - grabX;
            int ny = my - grabY;
            snappedV = false;
            snappedH = false;
            GeneralConfig.Hud cfg = GeneralConfig.get().hud;
            if (cfg.snapping) {
                int d = cfg.snapDistance;
                int[] xs = {0, (w - b[2]) / 2, w - b[2]};
                int[] ys = {0, (h - b[3]) / 2, h - b[3]};
                for (int i = 0; i < xs.length; i++) {
                    if (Math.abs(nx - xs[i]) <= d) {
                        nx = xs[i];
                        snappedV = i == 1;
                    }
                    if (Math.abs(ny - ys[i]) <= d) {
                        ny = ys[i];
                        snappedH = i == 1;
                    }
                }
            }
            selected.setPixelPosition(nx, ny, w, h);
        }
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
        if (selected != null) {
            int dx = code == InputConstants.KEY_LEFT ? -1 : (code == InputConstants.KEY_RIGHT ? 1 : 0);
            int dy = code == InputConstants.KEY_UP ? -1 : (code == InputConstants.KEY_DOWN ? 1 : 0);
            if (dx != 0 || dy != 0) {
                int[] b = selected.bounds(ui.g, true, width, height);
                selected.setPixelPosition(b[0] + dx, b[1] + dy, width, height);
                return true;
            }
        }
        if (code == InputConstants.KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        ConfigManager.save();
        Compat.openScreen(new FoxMainScreen());
    }
}
