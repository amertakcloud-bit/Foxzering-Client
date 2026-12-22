package com.foxzeringc.client.modules.tools;

import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.utils.Compat;

/** Shows details of the server (or singleplayer world) you are connected to. */
public final class ServerInformationTool implements Tool {
    @Override
    public String name() {
        return "Server Information";
    }

    @Override
    public String description() {
        return "Address, version, players and latency.";
    }

    @Override
    public String icon() {
        return "server";
    }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        int cw = w - 8;
        ui.card(x, y, cw, 132, false);
        ui.heading(x + 12, y + 10, cw - 24, "Connection");
        if (!Compat.inWorld()) {
            ui.dim(x + 12, y + 32, "Not connected. Join a server or world to see details.");
            return;
        }
        int ping = Compat.ping();
        int online = Compat.onlinePlayers();
        String version = Compat.serverVersion();
        String[][] rows = {
            {"Name", Compat.serverDisplayName()},
            {"Address", Compat.serverLabel()},
            {"Version", version.isEmpty() ? "n/a" : version},
            {"Players online", online < 0 ? "n/a" : String.valueOf(online)},
            {"Your ping", ping < 0 ? "n/a" : ping + " ms"},
            {"Client FPS", String.valueOf(Compat.fps())},
        };
        for (int i = 0; i < rows.length; i++) {
            ui.dim(x + 12, y + 30 + i * 15, rows[i][0]);
            ui.g.text(rows[i][1], x + 120, y + 30 + i * 15, Theme.text());
        }
    }
}
