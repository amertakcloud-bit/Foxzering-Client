package com.foxzeringc.client.modules.movement;

import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.utils.Compat;
import net.minecraft.client.Minecraft;

/**
 * Turns on Minecraft's own "Toggle Sneak" option while enabled. Vanilla behaviour only;
 * the previous option value is restored on disable.
 */
public final class ToggleSneakModule extends Module {
    private boolean previous;

    public ToggleSneakModule() {
        super("toggle_sneak", "Toggle Sneak", "Press the sneak key once to keep sneaking.", Category.MOVEMENT, false);
    }

    @Override
    protected void onEnable() {
        Minecraft mc = Compat.mc();
        previous = mc.options.toggleCrouch().get();
        mc.options.toggleCrouch().set(true);
    }

    @Override
    protected void onDisable() {
        Compat.mc().options.toggleCrouch().set(previous);
    }

    @Override
    public void onTick(Minecraft mc) {
        if (!mc.options.toggleCrouch().get()) mc.options.toggleCrouch().set(true);
    }
}
