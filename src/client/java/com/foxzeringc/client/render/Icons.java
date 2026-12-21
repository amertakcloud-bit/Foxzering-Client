package com.foxzeringc.client.render;

import java.util.HashMap;
import java.util.Map;

/**
 * Consistent outline icon set. Every icon is generated once as a 12x12 pixel mask
 * from simple primitives (lines, rectangles, rings) and drawn with horizontal runs.
 * No emoji and no textures are used.
 */
public final class Icons {
    public static final int SIZE = 12;
    private static final Map<String, boolean[][]> CACHE = new HashMap<>();

    private Icons() {}

    /** Draws a named icon at integer scale. */
    public static void draw(Gfx g, String name, int x, int y, int scale, int color) {
        boolean[][] m = mask(name);
        for (int row = 0; row < SIZE; row++) {
            int start = -1;
            for (int col = 0; col <= SIZE; col++) {
                boolean on = col < SIZE && m[row][col];
                if (on && start < 0) start = col;
                if (!on && start >= 0) {
                    g.fill(x + start * scale, y + row * scale, (col - start) * scale, scale, color);
                    start = -1;
                }
            }
        }
    }

    /** @return the (cached) mask for an icon; unknown names produce a plain square. */
    public static boolean[][] mask(String name) {
        return CACHE.computeIfAbsent(name, Icons::build);
    }

    // ------------------------------------------------------------------ builders

    private static boolean[][] build(String name) {
        boolean[][] m = new boolean[SIZE][SIZE];
        switch (name) {
            case "home" -> {
                line(m, 0, 6, 5, 1); line(m, 6, 1, 11, 6);
                line(m, 2, 6, 2, 10); line(m, 9, 6, 9, 10); line(m, 2, 10, 9, 10);
                rect(m, 4, 7, 4, 4);
            }
            case "hud" -> {
                rect(m, 0, 1, 12, 10); line(m, 0, 4, 11, 4); line(m, 4, 4, 4, 10); rect(m, 6, 6, 4, 3);
            }
            case "pvp" -> {
                line(m, 0, 0, 9, 9); line(m, 11, 0, 2, 9);
                line(m, 7, 8, 10, 11); line(m, 4, 8, 1, 11);
                line(m, 8, 7, 10, 9); line(m, 3, 7, 1, 9);
            }
            case "combat" -> {
                ring(m, 5.5, 5.5, 3.0); set(m, 5, 5); set(m, 6, 6); line(m, 5, 0, 5, 2); line(m, 6, 0, 6, 2); line(m, 5, 9, 5, 11); line(m, 6, 9, 6, 11);
                line(m, 0, 5, 2, 5); line(m, 0, 6, 2, 6); line(m, 9, 5, 11, 5); line(m, 9, 6, 11, 6);
            }
            case "visuals" -> {
                ellipse(m, 5.5, 5.5, 5.6, 3.6); ring(m, 5.5, 5.5, 1.5);
            }
            case "movement" -> {
                line(m, 1, 1, 5, 5); line(m, 5, 5, 1, 10); line(m, 6, 1, 10, 5); line(m, 10, 5, 6, 10);
            }
            case "tools" -> {
                line(m, 0, 2, 11, 2); line(m, 0, 9, 11, 9); rect(m, 7, 0, 3, 5); rect(m, 2, 7, 3, 5);
            }
            case "settings" -> {
                ring(m, 5.5, 5.5, 4.2); ring(m, 5.5, 5.5, 1.6);
                line(m, 5, 0, 5, 1); line(m, 6, 0, 6, 1); line(m, 5, 10, 5, 11); line(m, 6, 10, 6, 11);
                line(m, 0, 5, 1, 5); line(m, 0, 6, 1, 6); line(m, 10, 5, 11, 5); line(m, 10, 6, 11, 6);
                set(m, 1, 1); set(m, 10, 1); set(m, 1, 10); set(m, 10, 10);
            }
            case "about" -> {
                ring(m, 5.5, 5.5, 5.2); line(m, 5, 5, 5, 9); line(m, 6, 5, 6, 9); line(m, 5, 2, 6, 2);
            }
            case "search" -> {
                ring(m, 4.5, 4.5, 3.8); line(m, 7, 7, 11, 11); line(m, 7, 8, 10, 11);
            }
            case "close" -> {
                line(m, 1, 1, 10, 10); line(m, 10, 1, 1, 10);
            }
            case "check" -> {
                line(m, 1, 6, 4, 9); line(m, 4, 9, 10, 2);
            }
            case "chevron_down" -> {
                line(m, 1, 3, 5, 7); line(m, 6, 7, 10, 3);
            }
            case "chevron_right" -> {
                line(m, 3, 1, 7, 5); line(m, 7, 6, 3, 10);
            }
            case "plus" -> {
                line(m, 5, 1, 5, 10); line(m, 6, 1, 6, 10); line(m, 1, 5, 10, 5); line(m, 1, 6, 10, 6);
            }
            case "folder" -> {
                line(m, 0, 2, 4, 2); line(m, 4, 2, 5, 3); line(m, 5, 3, 11, 3);
                rect(m, 0, 2, 12, 9);
            }
            case "camera" -> {
                rect(m, 0, 3, 12, 8); line(m, 3, 3, 4, 1); line(m, 4, 1, 7, 1); line(m, 7, 1, 8, 3);
                ring(m, 5.5, 7.0, 2.2);
            }
            case "keyboard" -> {
                rect(m, 0, 2, 12, 8);
                line(m, 2, 4, 3, 4); line(m, 5, 4, 6, 4); line(m, 8, 4, 9, 4);
                line(m, 2, 7, 9, 7);
            }
            case "gauge" -> {
                ring(m, 5.5, 6.0, 5.0); line(m, 5, 6, 8, 3); line(m, 5, 7, 5, 7);
                for (int y = 7; y < SIZE; y++) for (int x = 0; x < SIZE; x++) if (y > 9 && (x < 2 || x > 9)) m[y][x] = false;
            }
            case "server" -> {
                rect(m, 0, 0, 12, 5); rect(m, 0, 6, 12, 5);
                line(m, 2, 2, 3, 2); line(m, 2, 8, 3, 8); line(m, 8, 2, 9, 2); line(m, 8, 8, 9, 8);
            }
            case "box" -> {
                rect(m, 1, 3, 10, 8); line(m, 1, 3, 3, 0); line(m, 3, 0, 8, 0); line(m, 8, 0, 10, 3);
                line(m, 5, 3, 5, 6); line(m, 6, 3, 6, 6);
            }
            case "save" -> {
                rect(m, 0, 0, 12, 12); rect(m, 2, 0, 7, 4); rect(m, 2, 7, 8, 5);
            }
            case "download" -> {
                line(m, 5, 0, 5, 7); line(m, 6, 0, 6, 7); line(m, 2, 5, 5, 8); line(m, 9, 5, 6, 8);
                line(m, 0, 11, 11, 11); line(m, 0, 8, 0, 11); line(m, 11, 8, 11, 11);
            }
            case "upload" -> {
                line(m, 5, 8, 5, 1); line(m, 6, 8, 6, 1); line(m, 2, 4, 5, 1); line(m, 9, 4, 6, 1);
                line(m, 0, 11, 11, 11); line(m, 0, 8, 0, 11); line(m, 11, 8, 11, 11);
            }
            case "trash" -> {
                line(m, 0, 2, 11, 2); line(m, 4, 2, 4, 0); line(m, 4, 0, 7, 0); line(m, 7, 0, 7, 2);
                rect(m, 1, 2, 10, 10); line(m, 4, 5, 4, 9); line(m, 7, 5, 7, 9);
            }
            case "reset" -> {
                ring(m, 5.5, 6.0, 4.5);
                for (int y = 0; y < 5; y++) for (int x = 6; x < SIZE; x++) m[y][x] = false;
                line(m, 6, 1, 9, 1); line(m, 6, 1, 8, 3); line(m, 6, 1, 8, 0);
            }
            case "shield" -> {
                line(m, 0, 1, 5, 0); line(m, 6, 0, 11, 1); line(m, 0, 1, 0, 6); line(m, 11, 1, 11, 6);
                line(m, 0, 6, 5, 11); line(m, 11, 6, 6, 11); line(m, 3, 5, 5, 7); line(m, 5, 7, 8, 3);
            }
            case "layers" -> {
                line(m, 5, 0, 0, 3); line(m, 6, 0, 11, 3); line(m, 0, 3, 5, 6); line(m, 11, 3, 6, 6);
                line(m, 0, 6, 5, 9); line(m, 11, 6, 6, 9); line(m, 0, 9, 5, 11); line(m, 11, 9, 6, 11);
            }
            case "bolt" -> {
                line(m, 6, 0, 1, 6); line(m, 1, 6, 5, 6); line(m, 5, 6, 4, 11); line(m, 4, 11, 10, 4);
                line(m, 10, 4, 6, 4); line(m, 6, 4, 9, 0); line(m, 9, 0, 6, 0);
            }
            case "target" -> {
                ring(m, 5.5, 5.5, 5.0); ring(m, 5.5, 5.5, 2.2);
            }
            default -> rect(m, 1, 1, 10, 10);
        }
        return m;
    }

    private static void set(boolean[][] m, int x, int y) {
        if (x >= 0 && y >= 0 && x < SIZE && y < SIZE) m[y][x] = true;
    }

    private static void line(boolean[][] m, int x0, int y0, int x1, int y1) {
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1;
        int err = dx + dy;
        while (true) {
            set(m, x0, y0);
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 >= dy) { err += dy; x0 += sx; }
            if (e2 <= dx) { err += dx; y0 += sy; }
        }
    }

    private static void rect(boolean[][] m, int x, int y, int w, int h) {
        for (int i = 0; i < w; i++) { set(m, x + i, y); set(m, x + i, y + h - 1); }
        for (int j = 0; j < h; j++) { set(m, x, y + j); set(m, x + w - 1, y + j); }
    }

    private static void ellipse(boolean[][] m, double cx, double cy, double rx, double ry) {
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                double nx = (x + 0.5 - cx) / rx, ny = (y + 0.5 - cy) / ry;
                if (Math.abs(Math.hypot(nx, ny) - 1.0) < 0.2) m[y][x] = true;
            }
        }
    }

    private static void ring(boolean[][] m, double cx, double cy, double r) {
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                double d = Math.hypot(x + 0.5 - cx - 0.0, y + 0.5 - cy - 0.0);
                if (Math.abs(d - r) < 0.55) m[y][x] = true;
            }
        }
    }
}
