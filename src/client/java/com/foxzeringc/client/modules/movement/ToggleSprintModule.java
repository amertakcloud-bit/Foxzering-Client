package com.foxzeringc.client.modules.movement;

import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.utils.Compat;
import net.minecraft.client.Minecraft;

/**
 * Turns on Minecraft's own "Toggle Sprint" accessibility option while enabled, so a single
 * press of the sprint key keeps you sprinting. It uses vanilla behaviour only and sends nothing
 * extra to the server. The previous value of the option is restored when the module is disabled.
 */
public final class ToggleSprintModule extends Module {
    private boolean previous;

    public ToggleSprintModule() {
        super("toggle_sprint", "Toggle Sprint", "Press the sprint key once to keep sprinting.", Category.MOVEMENT, false);
    }

    @Override
    protected void onEnable() {
        Minecraft mc = Compat.mc();
        previous = mc.options.toggleSprint().get();
        mc.options.toggleSprint().set(true);
    }

    @Override
    protected void onDisable() {
        Compat.mc().options.toggleSprint().set(previous);
    }

    @Override
    public void onTick(Minecraft mc) {
        if (!mc.options.toggleSprint().get()) mc.options.toggleSprint().set(true);
    }
}
