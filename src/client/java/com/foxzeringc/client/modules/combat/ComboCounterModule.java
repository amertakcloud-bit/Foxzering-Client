package com.foxzeringc.client.modules.combat;

import com.foxzeringc.client.hud.TextHudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.setting.BoolSetting;

import java.util.List;

/** Counts consecutive confirmed hits until the opponent hits back or three seconds pass. */
public final class ComboCounterModule extends TextHudModule {
    private final BoolSetting best = add(new BoolSetting("best", "Show best combo", "Also show the best combo of this session", true));

    public ComboCounterModule() {
        super("combo_counter", "Combo Counter", "Counts consecutive hits on your target.", Category.COMBAT, true, 0.01f, 0.40f);
    }

    @Override
    protected long refreshMillis() {
        return 50;
    }

    @Override
    protected void buildLines(List<String> out, boolean preview) {
        out.add("Combo: " + (preview && CombatTracker.combo == 0 ? 3 : CombatTracker.combo));
        if (best.on()) out.add("Best: " + (preview && CombatTracker.bestCombo == 0 ? 7 : CombatTracker.bestCombo));
    }
}
