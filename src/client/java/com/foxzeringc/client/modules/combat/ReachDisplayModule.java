package com.foxzeringc.client.modules.combat;

import com.foxzeringc.client.hud.TextHudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.setting.NumberSetting;
import com.foxzeringc.client.utils.TextUtil;

import java.util.List;

/** Shows the distance of your most recent confirmed hit (eye to hitbox). Information only. */
public final class ReachDisplayModule extends TextHudModule {
    private final NumberSetting decimals = add(new NumberSetting("decimals", "Decimals", "Digits after the decimal point", 2, 0, 3, 1, 0));

    public ReachDisplayModule() {
        super("reach_display", "Reach Display", "Shows the distance of your last hit.", Category.COMBAT, true, 0.01f, 0.47f);
    }

    @Override
    protected long refreshMillis() {
        return 50;
    }

    @Override
    protected void buildLines(List<String> out, boolean preview) {
        double r = CombatTracker.lastReach;
        if (r < 0) {
            out.add(preview ? "Reach: 2.87" : "Reach: --");
        } else {
            out.add("Reach: " + TextUtil.fmt(r, decimals.i()));
        }
    }
}
