package com.foxzeringc.client.modules.movement;

import com.foxzeringc.client.hud.TextHudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.utils.Compat;
import com.foxzeringc.client.utils.TextUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.List;

/** Shows horizontal speed in blocks per second (measured from position changes). */
public final class MovementHudModule extends TextHudModule {
    private double lastX;
    private double lastZ;
    private boolean hasLast;
    private double speed;

    public MovementHudModule() {
        super("movement_hud", "Movement HUD", "Shows your speed in blocks per second.", Category.MOVEMENT, false, 0.01f, 0.67f);
    }

    @Override
    public void onTick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null) return;
        if (hasLast) {
            double dx = p.getX() - lastX;
            double dz = p.getZ() - lastZ;
            double now = Math.sqrt(dx * dx + dz * dz) * 20.0;
            speed += (now - speed) * 0.4;
        }
        lastX = p.getX();
        lastZ = p.getZ();
        hasLast = true;
    }

    @Override
    public void onWorldLeave() {
        hasLast = false;
        speed = 0;
    }

    @Override
    protected long refreshMillis() {
        return 50;
    }

    @Override
    protected void buildLines(List<String> out, boolean preview) {
        LocalPlayer p = Compat.mc().player;
        out.add("Speed: " + TextUtil.fmt(p == null ? 5.6 : speed, 2) + " b/s");
    }
}
