package com.foxzeringc.client.modules.visuals;

import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.modules.combat.CombatTracker;
import com.foxzeringc.client.modules.setting.ColorSetting;
import com.foxzeringc.client.modules.setting.NumberSetting;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Gfx;

/** Flashes a hit marker around the crosshair whenever one of your attacks is confirmed. */
public final class HitIndicatorModule extends Module {
    private final ColorSetting color = add(new ColorSetting("color", "Colour", "Marker colour", Colors.RED));
    private final NumberSetting size = add(new NumberSetting("size", "Size", "Marker length", 5, 2, 12, 1, 0));
    private final NumberSetting duration = add(new NumberSetting("duration", "Duration (ms)", "How long the marker stays", 300, 100, 800, 50, 0));

    public HitIndicatorModule() {
        super("hit_indicator", "Hit Indicator", "Flashes a marker around the crosshair on confirmed hits.", Category.VISUALS, true);
    }

    @Override
    public void renderOverlay(Gfx g, int guiW, int guiH) {
        long age = System.currentTimeMillis() - CombatTracker.lastHitMs;
        if (CombatTracker.lastHitMs == 0 || age > duration.val()) return;
        float fade = 1f - (float) (age / duration.val());
        int c = Colors.mulAlpha(color.argb(), fade);
        int cx = guiW / 2;
        int cy = guiH / 2;
        int off = 4 + Math.round((1f - fade) * 3f);
        int len = size.i();
        for (int k = 0; k < len; k++) {
            g.fill(cx - off - k - 1, cy - off - k - 1, 1, 1, c);
            g.fill(cx + off + k, cy - off - k - 1, 1, 1, c);
            g.fill(cx - off - k - 1, cy + off + k, 1, 1, c);
            g.fill(cx + off + k, cy + off + k, 1, 1, c);
        }
    }
}
