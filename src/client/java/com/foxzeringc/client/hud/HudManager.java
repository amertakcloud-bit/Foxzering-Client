package com.foxzeringc.client.hud;

import com.foxzeringc.client.config.GeneralConfig;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.modules.ModuleManager;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.utils.ClickTracker;
import com.foxzeringc.client.utils.Compat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Draws all enabled HUD elements and overlays once per frame through the Fabric HUD API. */
public final class HudManager {
    private static final Gfx GFX = new Gfx();

    private HudManager() {}

    /** HUD render entry point registered with {@code HudElementRegistry}. */
    public static void renderFrame(GuiGraphicsExtractor graphics) {
        Minecraft mc = Compat.mc();
        if (mc.player == null || mc.level == null) return;
        if (mc.gui.screen() != null && !GeneralConfig.get().general.hudWhileScreenOpen) return;

        ClickTracker.poll();
        Gfx g = GFX.begin(graphics);
        int w = Compat.guiWidth();
        int h = Compat.guiHeight();

        HudLayout.ensure(g, w, h);
        for (HudModule m : ModuleManager.hudModules()) {
            if (m.isEnabled()) m.renderHud(g, false, w, h, 1f);
        }
        for (Module m : ModuleManager.all()) {
            if (m.isEnabled() && !(m instanceof HudModule)) {
                try {
                    m.renderOverlay(g, w, h);
                } catch (RuntimeException e) {
                    com.foxzeringc.FoxzeringClient.LOGGER.error("Overlay of {} failed and was disabled", m.id, e);
                    m.setEnabled(false);
                }
            }
        }
    }
}
