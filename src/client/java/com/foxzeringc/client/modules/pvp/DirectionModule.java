package com.foxzeringc.client.modules.pvp;

import com.foxzeringc.client.hud.TextHudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.setting.BoolSetting;
import com.foxzeringc.client.utils.Compat;
import com.foxzeringc.client.utils.TextUtil;
import net.minecraft.client.player.LocalPlayer;

import java.util.List;

/** Shows the compass direction (and optionally yaw/pitch) the player is facing. */
public final class DirectionModule extends TextHudModule {
    private final BoolSetting angles = add(new BoolSetting("angles", "Show angles", "Show yaw and pitch", true));

    public DirectionModule() {
        super("direction", "Direction HUD", "Displays the compass direction you are facing.", Category.PVP, false, 0.01f, 0.22f);
    }

    @Override
    protected long refreshMillis() {
        return 50;
    }

    @Override
    protected void buildLines(List<String> out, boolean preview) {
        LocalPlayer p = Compat.mc().player;
        float yaw = p == null ? 180f : p.getYRot();
        float pitch = p == null ? 0f : p.getXRot();
        String dir = TextUtil.compass(yaw);
        float wrapped = ((yaw % 360f) + 540f) % 360f - 180f;
        out.add(angles.on()
            ? "Facing: " + dir + " (" + TextUtil.fmt(wrapped, 0) + " / " + TextUtil.fmt(pitch, 0) + ")"
            : "Facing: " + dir);
    }
}
