package com.foxzeringc.client.ui.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/** Backend-independent renderer (works on OpenGL and Vulkan). */
public final class UiRenderer {
    public static final int ALIGN_LEFT = 1, ALIGN_CENTER = 2, ALIGN_RIGHT = 4;
    public static final int ALIGN_TOP = 8, ALIGN_MIDDLE = 16, ALIGN_BOTTOM = 32, ALIGN_BASELINE = 64;
    private static final UiRenderer INSTANCE = new UiRenderer();
    private GuiGraphicsExtractor g;
    private float alpha = 1.0f;

    public static UiRenderer getInstance() {
        return INSTANCE;
    }

    public void beginFrame(GuiGraphicsExtractor graphics, int width, int height, float pixelRatio) {
        g = graphics;
        alpha = 1.0f;
        float scale = pixelRatio / (float) Minecraft.getInstance().getWindow().getGuiScale();
        g.pose().pushMatrix();
        g.pose().scale(scale, scale);
    }

    public void endFrame() {
        if (g != null) {
            g.pose().popMatrix();
            g = null;
        }
    }

    private int tint(int argb, float coverage) {
        int a = Math.round((argb >>> 24) * alpha * coverage);
        return (a << 24) | (argb & 0xFFFFFF);
    }

    private void fill(int x1, int y1, int x2, int y2, int color) {
        if (x2 > x1 && y2 > y1 && (color >>> 24) != 0) g.fill(x1, y1, x2, y2, color);
    }

    public void drawRect(float x, float y, float w, float h, int argb) {
        fill(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h), tint(argb, 1));
    }

    private static float inset(int row, int height, float radius) {
        float d = radius - Math.min(row + 0.5f, height - row - 0.5f);
        return d <= 0 ? 0 : radius - (float) Math.sqrt(Math.max(0, radius * radius - d * d));
    }

    public void drawRoundedRect(float x, float y, float w, float h, float radius, int argb) {
        int left = Math.round(x), top = Math.round(y), width = Math.round(w), height = Math.round(h);
        float r = Math.min(radius, Math.min(width, height) / 2f);
        for (int row = 0; row < height; row++) {
            float in = inset(row, height, r);
            int whole = (int) Math.ceil(in);
            fill(left + whole, top + row, left + width - whole, top + row + 1, tint(argb, 1));
            if (whole > in) {
                int edge = tint(argb, whole - in);
                fill(left + whole - 1, top + row, left + whole, top + row + 1, edge);
                fill(left + width - whole, top + row, left + width - whole + 1, top + row + 1, edge);
            }
        }
    }

    public void drawRoundedRectOutline(float x, float y, float w, float h, float radius, float stroke, int argb) {
        int left = Math.round(x), top = Math.round(y), width = Math.round(w), height = Math.round(h);
        int s = Math.max(1, Math.round(stroke)), color = tint(argb, 1);
        float r = Math.min(radius, Math.min(width, height) / 2f);
        for (int row = 0; row < height; row++) {
            int in = Math.round(inset(row, height, r));
            int next = Math.round(inset(row < height / 2 ? row - 1 : row + 1, height, r));
            if (row < s || row >= height - s) {
                fill(left + in, top + row, left + width - in, top + row + 1, color);
            } else {
                int run = Math.max(s, next - in);
                fill(left + in, top + row, left + in + run, top + row + 1, color);
                fill(left + width - in - run, top + row, left + width - in, top + row + 1, color);
            }
        }
    }

    public void drawCircle(float cx, float cy, float radius, int argb) {
        drawRoundedRect(cx - radius, cy - radius, radius * 2, radius * 2, radius, argb);
    }

    public void drawCircleOutline(float cx, float cy, float radius, float stroke, int argb) {
        drawRoundedRectOutline(cx - radius, cy - radius, radius * 2, radius * 2, radius, stroke, argb);
    }

    public void drawLine(float x1, float y1, float x2, float y2, float stroke, int argb) {
        float length = (float) Math.hypot(x2 - x1, y2 - y1);
        int s = Math.max(1, Math.round(stroke));
        g.pose().pushMatrix();
        g.pose().translate(x1, y1);
        g.pose().rotate((float) Math.atan2(y2 - y1, x2 - x1));
        fill(0, -s / 2, Math.round(length), -s / 2 + s, tint(argb, 1));
        g.pose().popMatrix();
    }

    private static Component styled(String font, String text) {
        Identifier id = Identifier.fromNamespaceAndPath("foxzering-client", font);
        return Component.literal(text).withStyle(Style.EMPTY.withFont(new FontDescription.Resource(id)));
    }

    public void drawText(String font, float size, float x, float y, String text, int argb, int align) {
        if (text == null || text.isEmpty()) return;
        int color = tint(argb, 1);
        if ((color >>> 24) == 0) return;
        float width = measureText(font, size, text);
        if ((align & ALIGN_CENTER) != 0) x -= width / 2;
        if ((align & ALIGN_RIGHT) != 0) x -= width;
        if ((align & ALIGN_MIDDLE) != 0) y -= size / 2;
        if ((align & (ALIGN_BOTTOM | ALIGN_BASELINE)) != 0) y -= size;
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(size / 16f, size / 16f);
        g.text(Minecraft.getInstance().font, styled(font, text), 0, 0, color, false);
        g.pose().popMatrix();
    }

    public float measureText(String font, float size, String text) {
        if (text == null || text.isEmpty()) return 0;
        return Minecraft.getInstance().font.width(styled(font, text)) * size / 16f;
    }

    /** Outline icon from textures/icon/<name>.png (white, tinted by argb). */
    public void drawIcon(String name, float x, float y, int size, int argb) {
        Identifier id = Identifier.fromNamespaceAndPath("foxzering-client", "textures/icon/" + name + ".png");
        g.blit(RenderPipelines.GUI_TEXTURED, id, Math.round(x), Math.round(y), 0, 0, size, size, 96, 96, 96, 96, tint(argb, 1));
    }

    public void drawImage(Identifier id, float x, float y, float w, float h, int texW, int texH) {
        g.blit(RenderPipelines.GUI_TEXTURED, id, Math.round(x), Math.round(y), 0, 0, Math.round(w), Math.round(h),
                texW, texH, texW, texH, tint(0xFFFFFFFF, 1));
    }

    public void pushScissor(float x, float y, float w, float h) {
        g.enableScissor((int) x, (int) y, (int) (x + Math.max(0, w)), (int) (y + Math.max(0, h)));
    }

    public void popScissor() {
        g.disableScissor();
    }

    public void pushTransform(float a, float scale, float cx, float cy) {
        alpha = AnimationUtil.clamp(a, 0.0f, 1.0f);
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().scale(scale, scale);
        g.pose().translate(-cx, -cy);
    }

    public void popTransform() {
        g.pose().popMatrix();
        alpha = 1.0f;
    }
}
