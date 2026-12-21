package com.foxzeringc.client.gui.pages;

import com.foxzeringc.FoxzeringClient;
import com.foxzeringc.client.gui.components.ScrollArea;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.modules.ModuleManager;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Logo;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.Compat;
import com.foxzeringc.client.utils.TextUtil;
import net.minecraft.client.player.LocalPlayer;

/** Dashboard: logo, versions, live statistics, player information and quick module switches. */
public final class HomePage implements Page {
    private static final String[] QUICK = {
        "fps", "cps", "ping", "keystrokes", "armor_status", "potion_status",
        "combo_counter", "target_info", "hit_indicator", "toggle_sprint"
    };
    private final ScrollArea scroll = new ScrollArea();

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        scroll.begin(ui, x, y, w, h);
        int cw = w - 8;
        int top = scroll.originY();
        int cy = top;

        // banner
        ui.card(x, cy, cw, 66, false);
        ui.g.glow(x, cy, cw, 66, 6, Theme.accent(), Theme.glow() * 0.35f);
        Logo.mark(ui.g, x + 14, cy + 11, 44, true);
        ui.g.textSpaced("FOXZERING", x + 70, cy + 16, Colors.TEXT, 2, true);
        ui.g.textSpaced("CLIENT", x + 70, cy + 29, Theme.accent(), 4, false);
        ui.dim(x + 70, cy + 44, "Premium PvP client for Fabric");
        ui.g.textRight("Client " + Compat.modVersion(FoxzeringClient.MOD_ID), x + cw - 14, cy + 20, Colors.TEXT);
        ui.g.textRight("Minecraft " + Compat.mcVersion(), x + cw - 14, cy + 34, Colors.TEXT_DIM);
        cy += 74;

        // stat cards
        int gap = 8;
        int sw = (cw - gap * 3) / 4;
        boolean world = Compat.inWorld();
        int ping = Compat.ping();
        stat(ui, x, cy, sw, "FPS", String.valueOf(Compat.fps()));
        stat(ui, x + (sw + gap), cy, sw, "PING", !world || ping < 0 ? "--" : ping + " ms");
        stat(ui, x + (sw + gap) * 2, cy, sw, "SERVER", TextUtil.clip(Compat.serverLabel(), 18));
        stat(ui, x + (sw + gap) * 3, cy, sw, "ACTIVE MODULES", ModuleManager.enabledCount() + " / " + ModuleManager.all().size());
        cy += 52;

        // player + quick controls
        int colW = (cw - gap) / 2;
        int boxH = 128;
        ui.card(x, cy, colW, boxH, false);
        ui.heading(x + 12, cy + 10, colW - 24, "Player");
        playerInfo(ui, x + 12, cy + 28);
        ui.card(x + colW + gap, cy, cw - colW - gap, boxH, false);
        ui.heading(x + colW + gap + 12, cy + 10, cw - colW - gap - 24, "Quick controls");
        int qx = x + colW + gap + 12;
        int half = (cw - colW - gap - 24 - 10) / 2;
        for (int i = 0; i < QUICK.length; i++) {
            Module m = ModuleManager.byId(QUICK[i]);
            if (m == null) continue;
            int col = i / 5;
            int row = i % 5;
            int rx = qx + col * (half + 10);
            int ry = cy + 28 + row * 19;
            ui.g.text(TextUtil.clip(m.name, 16), rx, ry + 3, m.isEnabled() ? Colors.TEXT : Colors.TEXT_DIM);
            boolean nv = ui.toggle(rx + half - 26, ry + 1, "home:" + m.id, m.isEnabled());
            if (nv != m.isEnabled()) m.setEnabled(nv);
        }
        cy += boxH + 8;
        scroll.end(ui, cy - top);
    }

    private void stat(Ui ui, int x, int y, int w, String label, String value) {
        ui.card(x, y, w, 44, false);
        ui.g.text(label, x + 10, y + 9, Colors.TEXT_DIM);
        ui.g.textBold(value, x + 10, y + 24, Colors.TEXT);
    }

    private void playerInfo(Ui ui, int x, int y) {
        LocalPlayer p = Compat.mc().player;
        if (p == null) {
            ui.dim(x, y + 4, "Join a world to see live player data.");
            return;
        }
        String[][] rows = {
            {"Name", p.getName().getString()},
            {"Health", TextUtil.fmt(p.getHealth(), 1) + " / " + TextUtil.fmt(p.getMaxHealth(), 0)},
            {"Food", String.valueOf(p.getFoodData().getFoodLevel()) + " / 20"},
            {"XP level", String.valueOf(p.experienceLevel)},
            {"Position", TextUtil.fmt(p.getX(), 0) + ", " + TextUtil.fmt(p.getY(), 0) + ", " + TextUtil.fmt(p.getZ(), 0)},
        };
        for (int i = 0; i < rows.length; i++) {
            ui.dim(x, y + i * 18 + 3, rows[i][0]);
            ui.g.text(rows[i][1], x + 64, y + i * 18 + 3, Colors.TEXT);
        }
    }
}
