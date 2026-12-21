package com.foxzeringc.client.render;

/** FOXZERING brand palette and ARGB colour helpers. */
public final class Colors {
    public static final int BG_MAIN = 0xFF080808;
    public static final int BG_SECONDARY = 0xFF121212;
    public static final int CARD = 0xFF191919;
    public static final int CARD_HOVER = 0xFF202020;
    public static final int RED = 0xFFE50914;
    public static final int DARK_RED = 0xFF8B0000;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int TEXT_DIM = 0xFFA0A0A0;
    public static final int BORDER = 0xFF2A2A2A;
    public static final int GREEN = 0xFF3DDC84;
    public static final int YELLOW = 0xFFFFC107;

    private Colors() {}

    /** Replaces the alpha channel of a colour. */
    public static int alpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0xFFFFFF);
    }

    /** Multiplies the alpha channel of a colour. */
    public static int mulAlpha(int color, float factor) {
        int a = (color >>> 24);
        return alpha(color, Math.round(a * Math.max(0f, Math.min(1f, factor))));
    }

    /** Linear interpolation between two ARGB colours. */
    public static int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = (int) (((a >>> 24) & 255) + ((((b >>> 24) & 255) - ((a >>> 24) & 255)) * t));
        int ar = (int) (((a >> 16) & 255) + ((((b >> 16) & 255) - ((a >> 16) & 255)) * t));
        int ag = (int) (((a >> 8) & 255) + ((((b >> 8) & 255) - ((a >> 8) & 255)) * t));
        int ab = (int) ((a & 255) + (((b & 255) - (a & 255)) * t));
        return (aa << 24) | (ar << 16) | (ag << 8) | ab;
    }

    /** Colour for a 0..1 health/durability ratio (red to green). */
    public static int ratioColor(float ratio) {
        ratio = Math.max(0f, Math.min(1f, ratio));
        return ratio < 0.5f ? lerp(0xFFE50914, 0xFFFFC107, ratio * 2f) : lerp(0xFFFFC107, 0xFF3DDC84, (ratio - 0.5f) * 2f);
    }

    /** Formats a colour as #RRGGBB. */
    public static String hex(int color) {
        return String.format("#%06X", color & 0xFFFFFF);
    }
}
