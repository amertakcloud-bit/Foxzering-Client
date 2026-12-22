package com.foxzeringc.client.gui.pages;

import com.foxzeringc.FoxzeringClient;
import com.foxzeringc.client.config.ConfigManager;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Logo;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.Compat;
import com.foxzeringc.client.utils.SystemUtil;
import net.fabricmc.loader.api.FabricLoader;

/** About page with version information and links to the config folder. */
public final class AboutPage implements Page {
    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        ui.g.textBold("About", x, y, Theme.text());
        int cw = w - 8;
        ui.card(x, y + 22, cw, 92, false);
        Logo.mark(ui.g, x + 16, y + 36, 56, true);
        ui.g.textSpaced("FOXZERING", x + 88, y + 40, Theme.text(), 2, true);
        ui.g.textSpaced("CLIENT", x + 88, y + 54, Theme.accent(), 4, false);
        ui.dim(x + 88, y + 72, "A premium black & red Fabric client for PvP players.");
        ui.dim(x + 88, y + 85, "Client-side only. No exploits, no server tricks.");

        int cy = y + 122;
        ui.card(x, cy, cw, 112, false);
        ui.heading(x + 12, cy + 10, cw - 24, "Environment");
        String[][] rows = {
            {"Client version", Compat.modVersion(FoxzeringClient.MOD_ID)},
            {"Minecraft", Compat.mcVersion()},
            {"Fabric Loader", Compat.modVersion("fabricloader")},
            {"Fabric API", Compat.modVersion("fabric-api")},
            {"Java", System.getProperty("java.version", "?")},
        };
        for (int i = 0; i < rows.length; i++) {
            ui.dim(x + 12, cy + 30 + i * 15, rows[i][0]);
            ui.g.text(rows[i][1], x + 120, cy + 30 + i * 15, Theme.text());
        }
        cy += 120;
        if (ui.button(x, cy, 150, 20, "Open config folder", "folder", false)) SystemUtil.openFolder(ConfigManager.dir());
        if (ui.button(x + 158, cy, 150, 20, "Open mods folder", "box", false)) {
            SystemUtil.openFolder(FabricLoader.getInstance().getGameDir().resolve("mods"));
        }
        ui.dim(x, cy + 30, "License: CC0-1.0. Configuration: " + ConfigManager.dir().getFileName() + "/ in .minecraft/config");
    }
}
