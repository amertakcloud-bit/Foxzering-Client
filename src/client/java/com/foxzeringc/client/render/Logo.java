package com.foxzeringc.client.render;

/**
 * The FOXZERING logo: a geometric fox mask (two ears, cheeks, chin point) with
 * negative-space eyes, drawn procedurally so it scales cleanly and needs no texture.
 */
public final class Logo {
    private static final float[] HEAD = {2, 2, 11, 8, 21, 8, 30, 2, 28, 17, 16, 30, 4, 17};
    private static final float[] EAR_L = {5, 6, 9.5f, 9, 6, 12.5f};
    private static final float[] EAR_R = {27, 6, 22.5f, 9, 26, 12.5f};
    private static final float[] EYE_L = {7, 16, 14, 18.5f, 9, 21};
    private static final float[] EYE_R = {25, 16, 18, 18.5f, 23, 21};
    private static final float[] NOSE = {14, 25, 18, 25, 16, 28.5f};
    private static final float[] SNOUT = {16, 20, 21, 24, 16, 30, 11, 24};

    private Logo() {}

    private static float[] scaled(float[] src, float s, float ox, float oy) {
        float[] out = new float[src.length];
        for (int i = 0; i < src.length; i += 2) {
            out[i] = ox + src[i] * s;
            out[i + 1] = oy + src[i + 1] * s;
        }
        return out;
    }

    /** Draws only the fox mark in a square of {@code size} pixels. */
    public static void mark(Gfx g, int x, int y, int size, boolean withGlow) {
        float s = size / 32f;
        if (withGlow) {
            g.glow(x + size / 6, y + size / 6, size * 2 / 3, size * 2 / 3, size / 3, Theme.accent(), Theme.glow());
        }
        g.polygon(scaled(HEAD, s, x, y), Theme.accent());
        g.polygon(scaled(SNOUT, s, x, y), Colors.alpha(0xFFFFFFFF, 235));
        g.polygon(scaled(EAR_L, s, x, y), Theme.accentDark());
        g.polygon(scaled(EAR_R, s, x, y), Theme.accentDark());
        g.polygon(scaled(EYE_L, s, x, y), Colors.BG_MAIN);
        g.polygon(scaled(EYE_R, s, x, y), Colors.BG_MAIN);
        g.polygon(scaled(NOSE, s, x, y), Colors.BG_MAIN);
    }

    /** Draws the mark followed by the spaced "FOXZERING" wordmark and a small subtitle. */
    public static int full(Gfx g, int x, int y, int markSize, boolean subtitle) {
        mark(g, x, y, markSize, true);
        int tx = x + markSize + 8;
        int ty = y + (subtitle ? markSize / 2 - 10 : markSize / 2 - 4);
        g.textSpaced("FOXZERING", tx, ty, Colors.TEXT, 1, true);
        if (subtitle) g.textSpaced("CLIENT", tx, ty + 11, Theme.accent(), 3, false);
        return tx + g.width("FOXZERING") + 9 * 2;
    }
}
