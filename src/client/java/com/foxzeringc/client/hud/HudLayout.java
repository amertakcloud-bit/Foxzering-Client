package com.foxzeringc.client.hud;

import com.foxzeringc.client.modules.ModuleManager;
import com.foxzeringc.client.render.Gfx;

import java.util.ArrayList;
import java.util.List;

/**
 * Default HUD layout and collision handling.
 *
 * <p>Elements are grouped into screen regions so that nothing is piled into one corner:</p>
 * <ul>
 *   <li>top-left: FPS / CPS / Ping / Coordinates (compact information group)</li>
 *   <li>top-centre: Direction (compass)</li>
 *   <li>left: Potion Status</li>
 *   <li>right: Armor Status / Armor Durability</li>
 *   <li>right of the crosshair: Combo / Reach / Attack information, Target info below it</li>
 *   <li>bottom-right: Keystrokes with Sprint Status and Movement HUD stacked above it</li>
 * </ul>
 *
 * <p>Elements the user never moved are re-arranged automatically whenever the window size, GUI scale,
 * element scale or the set of enabled elements changes. Elements the user placed keep their saved
 * (fractional) position and are only clamped to the screen.</p>
 */
public final class HudLayout {
    private static final int MARGIN = 6;
    private static final int GAP = 4;

    private static int lastW = -1;
    private static int lastH = -1;
    private static long lastSignature;
    private static boolean forced;

    private HudLayout() {}

    /** Forces a re-arrangement of automatic elements on the next frame. */
    public static void invalidate() {
        forced = true;
    }

    /** Re-arranges automatic elements if anything relevant changed since the last call. */
    public static void ensure(Gfx g, int w, int h) {
        long sig = 17;
        for (HudModule m : ModuleManager.hudModules()) {
            sig = sig * 31 + (m.isEnabled() ? 1 : 0) + Math.round(m.scale.val() * 10) * 7L + (m.isPlaced() ? 3 : 0);
        }
        if (forced || w != lastW || h != lastH || sig != lastSignature) {
            arrange(g, w, h);
            lastW = w;
            lastH = h;
            lastSignature = sig;
            forced = false;
        }
    }

    /** Throws away all manual positions and lays everything out again. */
    public static void arrangeAll(Gfx g, int w, int h) {
        for (HudModule m : ModuleManager.hudModules()) m.clearPlacement();
        com.foxzeringc.client.config.ConfigManager.markDirty();
        arrange(g, w, h);
        forced = false;
    }

    private static int[] size(Gfx g, HudModule m, int w, int h) {
        return m.bounds(g, true, w, h);
    }

    private static HudModule get(String id) {
        return ModuleManager.byId(id) instanceof HudModule m ? m : null;
    }

    private static void arrange(Gfx g, int w, int h) {
        List<HudModule> auto = new ArrayList<>();
        // top-left info group
        int y = MARGIN;
        for (String id : new String[]{"fps", "cps", "ping", "coordinates"}) y = stack(g, w, h, id, MARGIN, y, 0, auto);
        // top-centre compass
        HudModule dir = get("direction");
        if (dir != null && !dir.isPlaced() && dir.isEnabled()) {
            int[] b = size(g, dir, w, h);
            dir.setAutoPosition((w - b[2]) / 2, 16, w, h);
            auto.add(dir);
        }
        // left: potion list below the info group
        int py = Math.max(Math.round(h * 0.30f), y + 8);
        stack(g, w, h, "potion_status", MARGIN, py, 0, auto);
        // right: armor group
        int ry = Math.round(h * 0.28f);
        for (String id : new String[]{"armor_status", "armor_durability"}) ry = stack(g, w, h, id, w - MARGIN, ry, 1, auto);
        // next to the crosshair: combat information
        int cy = h / 2 - 20;
        for (String id : new String[]{"combo_counter", "reach_display", "attack_info"}) cy = stack(g, w, h, id, w / 2 + 28, cy, 0, auto);
        // below the crosshair: target
        HudModule target = get("target_info");
        if (target != null && !target.isPlaced() && target.isEnabled()) {
            int[] b = size(g, target, w, h);
            target.setAutoPosition((w - b[2]) / 2, h / 2 + 30, w, h);
            auto.add(target);
        }
        // bottom-right: movement stack growing upwards from the bottom edge
        int by = h - MARGIN;
        for (String id : new String[]{"keystrokes", "movement_hud", "sprint_status"}) by = stackUp(g, w, h, id, w - MARGIN, by, auto);
        // any other (future) element goes below the top-left group
        int extra = y;
        for (HudModule m : ModuleManager.hudModules()) {
            if (!m.isPlaced() && m.isEnabled() && !auto.contains(m)) extra = stack(g, w, h, m.id, MARGIN + 140, extra, 0, auto);
        }
        resolve(g, w, h, auto);
        // disabled elements wait in a tray above the editor panel so their ghosts never overlap live elements
        int tx = MARGIN;
        int rowBottom = h - 100;
        int rowTop = rowBottom;
        for (HudModule m : ModuleManager.hudModules()) {
            if (m.isEnabled() || m.isPlaced()) continue;
            int[] b = size(g, m, w, h);
            if (tx + b[2] > w - MARGIN) {
                tx = MARGIN;
                rowBottom = rowTop - GAP;
                rowTop = rowBottom;
            }
            m.setAutoPosition(tx, rowBottom - b[3], w, h);
            rowTop = Math.min(rowTop, rowBottom - b[3]);
            tx += b[2] + GAP;
        }
    }

    /** Places one element at the stack cursor; align 0 = left edge at x, 1 = right edge at x. Returns the next y. */
    private static int stack(Gfx g, int w, int h, String id, int x, int y, int align, List<HudModule> auto) {
        HudModule m = get(id);
        if (m == null || m.isPlaced() || !m.isEnabled()) return y;
        int[] b = size(g, m, w, h);
        m.setAutoPosition(align == 1 ? x - b[2] : x, y, w, h);
        auto.add(m);
        return y + b[3] + GAP;
    }

    /** Places one element right-aligned with its bottom edge at {@code bottom}. Returns the next (higher) bottom. */
    private static int stackUp(Gfx g, int w, int h, String id, int rightX, int bottom, List<HudModule> auto) {
        HudModule m = get(id);
        if (m == null || m.isPlaced() || !m.isEnabled()) return bottom;
        int[] b = size(g, m, w, h);
        m.setAutoPosition(rightX - b[2], bottom - b[3], w, h);
        auto.add(m);
        return bottom - b[3] - GAP;
    }

    /** Pushes automatic elements away from anything they still overlap (e.g. on very small screens). */
    private static void resolve(Gfx g, int w, int h, List<HudModule> auto) {
        for (HudModule m : auto) {
            for (int iter = 0; iter < 24; iter++) {
                int[] a = m.bounds(g, true, w, h);
                int shift = 0;
                for (HudModule o : ModuleManager.hudModules()) {
                    if (o == m || !o.isEnabled()) continue;
                    if (auto.indexOf(o) > auto.indexOf(m) && !o.isPlaced()) continue;
                    int[] b = o.bounds(g, true, w, h);
                    if (overlaps(a, b)) shift = Math.max(shift, b[1] + b[3] + GAP - a[1]);
                }
                if (shift <= 0) break;
                int ny = a[1] + shift;
                if (ny + a[3] > h) ny = Math.max(0, h - a[3]);
                if (ny == a[1]) break;
                m.setAutoPosition(a[0], ny, w, h);
            }
        }
    }

    private static boolean overlaps(int[] a, int[] b) {
        return a[0] < b[0] + b[2] && b[0] < a[0] + a[2] && a[1] < b[1] + b[3] && b[1] < a[1] + a[3];
    }

    /** @return pairs of enabled elements that currently overlap. */
    public static List<HudModule[]> collisions(Gfx g, int w, int h) {
        List<HudModule[]> out = new ArrayList<>();
        List<HudModule> on = new ArrayList<>();
        for (HudModule m : ModuleManager.hudModules()) if (m.isEnabled()) on.add(m);
        for (int i = 0; i < on.size(); i++) {
            int[] a = on.get(i).bounds(g, true, w, h);
            for (int j = i + 1; j < on.size(); j++) {
                if (overlaps(a, on.get(j).bounds(g, true, w, h))) out.add(new HudModule[]{on.get(i), on.get(j)});
            }
        }
        return out;
    }
}
