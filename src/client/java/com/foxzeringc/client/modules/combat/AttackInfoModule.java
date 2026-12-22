package com.foxzeringc.client.modules.combat;

import com.foxzeringc.client.hud.TextHudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.setting.BoolSetting;
import com.foxzeringc.client.utils.Compat;
import com.foxzeringc.client.utils.TextUtil;
import net.minecraft.client.player.LocalPlayer;

import java.util.List;

/** Shows the weapon cooldown and the session hit statistics. */
public final class AttackInfoModule extends TextHudModule {
    private final BoolSetting cooldown = add(new BoolSetting("cooldown", "Cooldown", "Show attack cooldown percentage", true));
    private final BoolSetting stats = add(new BoolSetting("stats", "Hit statistics", "Show confirmed hits / attacks", true));

    public AttackInfoModule() {
        super("attack_info", "Attack Information", "Shows attack cooldown and hit statistics.", Category.COMBAT, false, 0.01f, 0.52f);
    }

    @Override
    protected long refreshMillis() {
        return 50;
    }

    @Override
    protected void buildLines(List<String> out, boolean preview) {
        LocalPlayer p = Compat.mc().player;
        if (cooldown.on()) {
            int pct = p == null ? 100 : Math.round(Math.min(1f, p.getAttackStrengthScale(0f)) * 100f);
            out.add("Cooldown: " + pct + "%");
        }
        if (stats.on()) {
            int a = CombatTracker.attacks;
            int h = CombatTracker.hits;
            out.add("Hits: " + h + "/" + a + (a > 0 ? " (" + TextUtil.fmt(100.0 * h / a, 0) + "%)" : ""));
        }
    }
}
