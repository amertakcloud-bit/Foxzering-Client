package com.foxzeringc.client.modules.pvp;

import com.foxzeringc.client.hud.TextHudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.setting.BoolSetting;
import com.foxzeringc.client.utils.Compat;

import java.util.List;

/** Shows the current frames per second. */
public final class FpsModule extends TextHudModule {
    private final BoolSetting label = add(new BoolSetting("label", "Show label", "Prefix the value with FPS:", true));

    public FpsModule() {
        super("fps", "FPS Counter", "Displays your current frames per second.", Category.PVP, true, 0.01f, 0.02f);
    }

    @Override
    protected long refreshMillis() {
        return 250;
    }

    @Override
    protected void buildLines(List<String> out, boolean preview) {
        int fps = preview && !Compat.inWorld() ? 144 : Compat.fps();
        out.add(label.on() ? "FPS: " + fps : String.valueOf(fps));
    }
}
