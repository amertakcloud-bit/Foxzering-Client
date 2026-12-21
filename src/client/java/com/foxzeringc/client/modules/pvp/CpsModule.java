package com.foxzeringc.client.modules.pvp;

import com.foxzeringc.client.hud.TextHudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.setting.BoolSetting;
import com.foxzeringc.client.utils.ClickTracker;
import com.foxzeringc.client.utils.Compat;

import java.util.List;

/** Shows clicks per second for the left (and optionally right) mouse button. */
public final class CpsModule extends TextHudModule {
    private final BoolSetting right = add(new BoolSetting("right", "Show right click", "Also show right-click CPS", true));

    public CpsModule() {
        super("cps", "CPS Counter", "Displays clicks per second.", Category.PVP, true, 0.01f, 0.07f);
    }

    @Override
    protected long refreshMillis() {
        return 50;
    }

    @Override
    protected void buildLines(List<String> out, boolean preview) {
        boolean sample = preview && !Compat.inWorld();
        int l = sample ? 9 : ClickTracker.left();
        int r = sample ? 3 : ClickTracker.right();
        out.add(right.on() ? "CPS: " + l + " | " + r : "CPS: " + l);
    }
}
