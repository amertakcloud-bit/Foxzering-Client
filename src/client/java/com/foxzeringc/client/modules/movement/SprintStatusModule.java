package com.foxzeringc.client.modules.movement;

import com.foxzeringc.client.hud.TextHudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.setting.BoolSetting;
import com.foxzeringc.client.utils.Compat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.List;

/** Shows whether you are sprinting, sneaking, walking or standing still. */
public final class SprintStatusModule extends TextHudModule {
    private final BoolSetting toggleTag = add(new BoolSetting("toggle_tag", "Toggle tag", "Append [Toggle] when sticky keys are on", true));

    public SprintStatusModule() {
        super("sprint_status", "Sprint Status", "Shows your current movement state.", Category.MOVEMENT, true, 0.01f, 0.62f);
    }

    @Override
    protected long refreshMillis() {
        return 50;
    }

    @Override
    protected void buildLines(List<String> out, boolean preview) {
        Minecraft mc = Compat.mc();
        LocalPlayer p = mc.player;
        String state;
        if (p == null) state = "Sprinting";
        else if (p.isShiftKeyDown()) state = "Sneaking";
        else if (p.isSprinting()) state = "Sprinting";
        else if (p.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4) state = "Walking";
        else state = "Standing";
        String tag = "";
        if (toggleTag.on()) {
            boolean sprintToggle = mc.options.toggleSprint().get();
            boolean sneakToggle = mc.options.toggleCrouch().get();
            if ((state.equals("Sprinting") && sprintToggle) || (state.equals("Sneaking") && sneakToggle)) tag = " [Toggle]";
        }
        out.add(state + tag);
    }
}
