package com.foxzeringc.client.modules.visuals;

import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.modules.setting.BoolSetting;
import com.foxzeringc.client.modules.setting.ChoiceSetting;
import com.foxzeringc.client.modules.setting.ColorSetting;
import com.foxzeringc.client.modules.setting.NumberSetting;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.utils.Compat;
import net.minecraft.client.Minecraft;

/**
 * Replaces the vanilla crosshair with a customisable one (cross, dot, circle, cross + dot).
 * The vanilla crosshair layer is swapped through Fabric's HUD API, so no mixin is required.
 */
public final class CrosshairModule extends Module {
    private final ChoiceSetting style = add(new ChoiceSetting("style", "Style", "Shape of the crosshair", 0, "Cross", "Dot", "Circle", "Cross + Dot"));
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "Crosshair colour", Colors.RED));
    private final NumberSetting size = add(new NumberSetting("size", "Size", "Arm length / radius", 6, 2, 20, 1, 0));
    private final NumberSetting gap = add(new NumberSetting("gap", "Gap", "Space around the centre", 3, 0, 10, 1, 0));
    private final NumberSetting thickness = add(new NumberSetting("thickness", "Thickness", "Line width in pixels", 1, 1, 4, 1, 0));
    private final NumberSetting opacity = add(new NumberSetting("opacity", "Opacity", "Crosshair opacity", 1.0, 0.2, 1.0, 0.05, 2));
    private final BoolSetting outline = add(new BoolSetting("outline", "Outline", "Draw a black outline for contrast", true));

    public CrosshairModule() {
        super("crosshair", "Crosshair Customization", "Custom crosshair style, colour, size and gap.", Category.VISUALS, false);
    }

    /** @return true when this module should draw instead of the vanilla crosshair. */
    public boolean overridesVanilla() {
        Minecraft mc = Compat.mc();
        return isEnabled() && mc.player != null && mc.screen == null && !mc.options.hideGui
            && mc.options.getCameraType().isFirstPerson();
    }

    /** Draws the crosshair in the centre of the screen. */
    public void draw(Gfx g) {
        int cx = Compat.guiWidth() / 2;
        int cy = Compat.guiHeight() / 2;
        int col = Colors.mulAlpha(color.argb(), opacity.f());
        int out = Colors.mulAlpha(0xFF000000, opacity.f());
        int s = size.i();
        int gp = gap.i();
        int t = thickness.i();
        int half = t / 2;
        int mode = style.index();
        if (mode == 0 || mode == 3) {
            arm(g, cx - half, cy - gp - s, t, s, col, out);
            arm(g, cx - half, cy + gp, t, s, col, out);
            arm(g, cx - gp - s, cy - half, s, t, col, out);
            arm(g, cx + gp, cy - half, s, t, col, out);
        }
        if (mode == 1 || mode == 3) {
            int d = Math.max(t, 2);
            if (outline.on()) g.fill(cx - d / 2 - 1, cy - d / 2 - 1, d + 2, d + 2, out);
            g.fill(cx - d / 2, cy - d / 2, d, d, col);
        }
        if (mode == 2) ring(g, cx, cy, Math.max(2, s), t, col, out);
    }

    private void arm(Gfx g, int x, int y, int w, int h, int col, int out) {
        if (outline.on()) g.fill(x - 1, y - 1, w + 2, h + 2, out);
        g.fill(x, y, w, h, col);
    }

    private void ring(Gfx g, int cx, int cy, int r, int t, int col, int out) {
        for (int pass = outline.on() ? 0 : 1; pass < 2; pass++) {
            double ro = r + (pass == 0 ? 1 : 0) + t / 2.0 + 0.5;
            double ri = r - t / 2.0 - 0.5 - (pass == 0 ? 1 : 0);
            int c = pass == 0 ? out : col;
            if (pass == 1) {
                ro = r + t / 2.0 + 0.5;
                ri = r - t / 2.0 - 0.5;
            }
            for (int dy = -(int) Math.ceil(ro); dy <= (int) Math.ceil(ro); dy++) {
                double yy = dy + 0.5;
                if (Math.abs(yy) > ro) continue;
                int xo = (int) Math.round(Math.sqrt(ro * ro - yy * yy));
                if (Math.abs(yy) >= ri) {
                    g.fill(cx - xo, cy + dy, xo * 2, 1, c);
                } else {
                    int xi = (int) Math.round(Math.sqrt(ri * ri - yy * yy));
                    g.fill(cx - xo, cy + dy, xo - xi, 1, c);
                    g.fill(cx + xi, cy + dy, xo - xi, 1, c);
                }
            }
        }
    }
}
