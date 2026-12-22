package com.foxzeringc.client.modules.pvp;

import com.foxzeringc.client.hud.TextHudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.setting.ChoiceSetting;
import com.foxzeringc.client.modules.setting.NumberSetting;
import com.foxzeringc.client.utils.Compat;
import com.foxzeringc.client.utils.TextUtil;
import net.minecraft.client.player.LocalPlayer;

import java.util.List;

/** Shows the player's block coordinates. Disabled by default because some servers forbid it. */
public final class CoordinatesModule extends TextHudModule {
    private final NumberSetting decimals = add(new NumberSetting("decimals", "Decimals", "Digits after the decimal point", 0, 0, 2, 1, 0));
    private final ChoiceSetting layout = add(new ChoiceSetting("layout", "Layout", "One line or three lines", 1, "Single line", "Stacked"));

    public CoordinatesModule() {
        super("coordinates", "Coordinates", "Displays your X, Y and Z position.", Category.PVP, false, 0.01f, 0.17f);
    }

    @Override
    protected void buildLines(List<String> out, boolean preview) {
        LocalPlayer p = Compat.mc().player;
        double x = p == null ? 128.5 : p.getX();
        double y = p == null ? 64.0 : p.getY();
        double z = p == null ? -42.5 : p.getZ();
        int d = decimals.i();
        if (layout.index() == 0) {
            out.add("XYZ: " + TextUtil.fmt(x, d) + " " + TextUtil.fmt(y, d) + " " + TextUtil.fmt(z, d));
        } else {
            out.add("X: " + TextUtil.fmt(x, d));
            out.add("Y: " + TextUtil.fmt(y, d));
            out.add("Z: " + TextUtil.fmt(z, d));
        }
    }
}
