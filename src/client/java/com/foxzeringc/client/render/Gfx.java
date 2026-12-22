package com.foxzeringc.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.foxzeringc.client.utils.Compat;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Thin drawing toolkit on top of {@link GuiGraphicsExtractor}.
 *
 * <p>All FOXZERING rendering (GUI and HUD) goes through this class, so the Minecraft
 * rendering API is touched in exactly one place. Shapes use integer pixel geometry:
 * rounded rectangles are built from horizontal spans, which keeps the number of draw
 * calls small and needs no custom shaders.</p>
 */
public final class Gfx {
    /** Height of one text line in pixels. */
    public static final int FONT_H = 10;

    private GuiGraphicsExtractor g;
    private Font font;

    /** Binds this toolkit to the graphics object of the current frame. */
    public Gfx begin(GuiGraphicsExtractor graphics) {
        this.g = graphics;
        this.font = Minecraft.getInstance().font;
        return this;
    }

    /** @return the wrapped vanilla graphics object. */
    public GuiGraphicsExtractor raw() {
        return g;
    }

    // ---------------------------------------------------------------- basic shapes

    /** Filled rectangle. */
    public void fill(int x, int y, int w, int h, int color) {
        if (w <= 0 || h <= 0) return;
        g.fill(x, y, x + w, y + h, color);
    }

    /** Vertical gradient rectangle. */
    public void gradientV(int x, int y, int w, int h, int top, int bottom) {
        if (w <= 0 || h <= 0) return;
        g.fillGradient(x, y, x + w, y + h, top, bottom);
    }

    /** One pixel outline rectangle. */
    public void outline(int x, int y, int w, int h, int color) {
        if (w <= 0 || h <= 0) return;
        fill(x, y, w, 1, color);
        fill(x, y + h - 1, w, 1, color);
        fill(x, y + 1, 1, h - 2, color);
        fill(x + w - 1, y + 1, 1, h - 2, color);
    }

    private static int inset(int row, int h, int r) {
        int i = row < r ? row : (row >= h - r ? h - 1 - row : -1);
        if (i < 0) return 0;
        double dy = r - i - 0.5;
        return (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
    }

    private static int clampRadius(int w, int h, int r) {
        return Math.max(0, Math.min(r, Math.min(w, h) / 2));
    }

    /** Filled rounded rectangle. */
    public void roundRect(int x, int y, int w, int h, int r, int color) {
        r = clampRadius(w, h, r);
        if (r <= 0) {
            fill(x, y, w, h, color);
            return;
        }
        for (int i = 0; i < r; i++) {
            int in = inset(i, h, r);
            fill(x + in, y + i, w - 2 * in, 1, color);
            fill(x + in, y + h - 1 - i, w - 2 * in, 1, color);
        }
        fill(x, y + r, w, h - 2 * r, color);
    }

    /** One pixel rounded outline. */
    public void roundOutline(int x, int y, int w, int h, int r, int color) {
        r = clampRadius(w, h, r);
        if (r <= 0) {
            outline(x, y, w, h, color);
            return;
        }
        for (int i = 0; i < r; i++) {
            int o = inset(i, h, r);
            if (i == 0) {
                fill(x + o, y, w - 2 * o, 1, color);
                fill(x + o, y + h - 1, w - 2 * o, 1, color);
            } else {
                int prev = inset(i - 1, h, r);
                int seg = Math.max(prev - o, 1);
                fill(x + o, y + i, seg, 1, color);
                fill(x + w - o - seg, y + i, seg, 1, color);
                fill(x + o, y + h - 1 - i, seg, 1, color);
                fill(x + w - o - seg, y + h - 1 - i, seg, 1, color);
            }
        }
        fill(x, y + r, 1, h - 2 * r, color);
        fill(x + w - 1, y + r, 1, h - 2 * r, color);
    }

    /** Soft glow made of fading rounded outlines around a rectangle. */
    public void glow(int x, int y, int w, int h, int r, int color, float strength) {
        if (strength <= 0.01f) return;
        int layers = 4;
        for (int k = 1; k <= layers; k++) {
            float f = 1f - (k - 1) / (float) layers;
            int c = Colors.mulAlpha(color, strength * 0.28f * f * f);
            roundOutline(x - k, y - k, w + 2 * k, h + 2 * k, r + k, c);
        }
    }

    /** Fills an arbitrary (even concave) polygon given as x,y pairs. */
    public void polygon(float[] pts, int color) {
        int n = pts.length / 2;
        float minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            minY = Math.min(minY, pts[i * 2 + 1]);
            maxY = Math.max(maxY, pts[i * 2 + 1]);
        }
        float[] xs = new float[n];
        for (int y = (int) Math.floor(minY); y <= (int) Math.ceil(maxY); y++) {
            float cy = y + 0.5f;
            int count = 0;
            for (int i = 0; i < n; i++) {
                int j = (i + 1) % n;
                float y1 = pts[i * 2 + 1], y2 = pts[j * 2 + 1];
                if ((y1 <= cy && y2 > cy) || (y2 <= cy && y1 > cy)) {
                    float t = (cy - y1) / (y2 - y1);
                    xs[count++] = pts[i * 2] + t * (pts[j * 2] - pts[i * 2]);
                }
            }
            java.util.Arrays.sort(xs, 0, count);
            for (int k = 0; k + 1 < count; k += 2) {
                int x1 = Math.round(xs[k]);
                int x2 = Math.round(xs[k + 1]);
                fill(x1, y, x2 - x1, 1, color);
            }
        }
    }

    // ---------------------------------------------------------------- text

    /** Draws text (optionally with vanilla shadow). */
    public void text(String s, int x, int y, int color, boolean shadow) {
        g.text(font, Compat.ui(s, false), x, y, color, shadow);
    }

    /** Draws text without shadow. */
    public void text(String s, int x, int y, int color) {
        text(s, x, y, color, false);
    }

    /** Draws horizontally centred text. */
    public void textCentered(String s, int cx, int y, int color) {
        text(s, cx - width(s) / 2, y, color, false);
    }

    /** Draws right aligned text. */
    public void textRight(String s, int rx, int y, int color) {
        text(s, rx - width(s), y, color, false);
    }

    /** Draws text with the bold FOXZERING font. */
    public void textBold(String s, int x, int y, int color) {
        g.text(font, Compat.ui(s, true), x, y, color, false);
    }

    /** @return pixel width of the string in the bold font. */
    public int widthBold(String s) {
        return font.width(Compat.ui(s, true));
    }

    /** Draws text with extra spacing between letters. */
    public void textSpaced(String s, int x, int y, int color, int spacing, boolean bold) {
        int cx = x;
        for (int i = 0; i < s.length(); i++) {
            String ch = String.valueOf(s.charAt(i));
            if (bold) textBold(ch, cx, y, color);
            else text(ch, cx, y, color, false);
            cx += (bold ? widthBold(ch) : width(ch)) + spacing;
        }
    }

    /** @return the pixel width of the string. */
    public int width(String s) {
        return font.width(Compat.ui(s, false));
    }

    /** Draws a whole texture (any size) scaled into w x h, tinted by {@code color}, with smooth filtering. */
    public void texture(Identifier id, int x, int y, int w, int h, int texSize, int color) {
        g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0f, 0f, w, h, texSize, texSize, texSize, texSize, color);
    }

    // ---------------------------------------------------------------- transforms / clipping

    /** Pushes a translate+scale transform. Must be paired with {@link #pop()}. */
    public void push(float tx, float ty, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(tx, ty);
        g.pose().scale(scale, scale);
    }

    /** Pops the last transform. */
    public void pop() {
        g.pose().popMatrix();
    }

    /** Starts clipping to a rectangle. Must be paired with {@link #endClip()}. */
    public void clip(int x, int y, int w, int h) {
        g.enableScissor(x, y, x + Math.max(0, w), y + Math.max(0, h));
    }

    /** Ends clipping. */
    public void endClip() {
        g.disableScissor();
    }

    // ---------------------------------------------------------------- items

    /** Draws an item icon (16x16). */
    public void item(ItemStack stack, int x, int y) {
        g.item(stack, x, y);
    }
}
