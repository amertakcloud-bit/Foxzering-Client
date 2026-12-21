package com.foxzeringc.client.hud;

import com.foxzeringc.client.config.GeneralConfig;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.render.Gfx;

import java.util.ArrayList;
import java.util.List;

/**
 * HUD element made of text lines. Lines are rebuilt at most every {@link #refreshMillis()}
 * milliseconds so that string formatting does not run every frame.
 */
public abstract class TextHudModule extends HudModule {
    private final List<String> cache = new ArrayList<>();
    private long lastBuild;
    private boolean lastPreview;

    protected TextHudModule(String id, String name, String description, Category category,
                            boolean defaultEnabled, float defaultFx, float defaultFy) {
        super(id, name, description, category, defaultEnabled, defaultFx, defaultFy);
    }

    /** Fills {@code out} with the lines to show. In preview mode sample data must be used. */
    protected abstract void buildLines(List<String> out, boolean preview);

    /** @return minimum time between line rebuilds. */
    protected long refreshMillis() {
        return 100;
    }

    /** @return the lines (rebuilt when stale). */
    protected List<String> lines(boolean preview) {
        long now = System.currentTimeMillis();
        if (now - lastBuild >= refreshMillis() || preview != lastPreview) {
            cache.clear();
            buildLines(cache, preview);
            if (cache.isEmpty()) cache.add(name);
            lastBuild = now;
            lastPreview = preview;
        }
        return cache;
    }

    @Override
    protected int contentWidth(Gfx g, boolean preview) {
        int w = 0;
        for (String s : lines(preview)) w = Math.max(w, g.width(s));
        return w;
    }

    @Override
    protected int contentHeight(boolean preview) {
        return lines(preview).size() * 10 - 1;
    }

    @Override
    protected void drawContent(Gfx g, int x, int y, boolean preview) {
        List<String> list = lines(preview);
        boolean shadow = GeneralConfig.get().hud.shadow;
        for (int i = 0; i < list.size(); i++) {
            g.text(list.get(i), x, y + i * 10, color.argb(), shadow);
        }
    }
}
