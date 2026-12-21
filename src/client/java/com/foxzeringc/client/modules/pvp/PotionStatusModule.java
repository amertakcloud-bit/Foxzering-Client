package com.foxzeringc.client.modules.pvp;

import com.foxzeringc.client.config.GeneralConfig;
import com.foxzeringc.client.hud.TextHudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.setting.BoolSetting;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.utils.Compat;
import com.foxzeringc.client.utils.TextUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.ArrayList;
import java.util.List;

/** Lists active potion effects with level and remaining time. */
public final class PotionStatusModule extends TextHudModule {
    private final BoolSetting tint = add(new BoolSetting("tint", "Effect colours", "Colour each line with the effect colour", true));
    private final List<Integer> colors = new ArrayList<>();

    public PotionStatusModule() {
        super("potion_status", "Potion Status", "Shows active effects and their remaining time.", Category.PVP, true, 0.01f, 0.32f);
    }

    @Override
    protected long refreshMillis() {
        return 200;
    }

    @Override
    protected void buildLines(List<String> out, boolean preview) {
        colors.clear();
        LocalPlayer p = Compat.mc().player;
        if (p != null) {
            for (MobEffectInstance e : p.getActiveEffects()) {
                String time = e.isInfiniteDuration() ? "**:**" : TextUtil.ticksToClock(e.getDuration());
                String name = e.getEffect().value().getDisplayName().getString();
                out.add(name + " " + TextUtil.roman(e.getAmplifier() + 1) + " (" + time + ")");
                colors.add(e.getEffect().value().getColor() | 0xFF000000);
            }
        }
        if (out.isEmpty() && (preview || p == null)) {
            out.add("Speed II (3:20)");
            colors.add(0xFF7CAFC6);
            out.add("Strength I (1:05)");
            colors.add(0xFF932423);
        }
    }

    @Override
    protected void drawContent(Gfx g, int x, int y, boolean preview) {
        List<String> list = lines(preview);
        boolean shadow = GeneralConfig.get().hud.shadow;
        for (int i = 0; i < list.size(); i++) {
            int c = tint.on() && i < colors.size() ? lighten(colors.get(i)) : color.argb();
            g.text(list.get(i), x, y + i * 10, c, shadow);
        }
    }

    /** Effect colours can be very dark; blend them towards white so the text stays readable. */
    private static int lighten(int argb) {
        return com.foxzeringc.client.render.Colors.lerp(argb, 0xFFFFFFFF, 0.45f);
    }
}
