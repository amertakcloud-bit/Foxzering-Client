package com.foxzeringc.client.modules.pvp;

import com.foxzeringc.client.hud.TextHudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.utils.Compat;

import java.util.List;

/** Shows the latency reported by the server for the local player. */
public final class PingModule extends TextHudModule {
    public PingModule() {
        super("ping", "Ping Display", "Displays your latency to the server.", Category.PVP, true, 0.01f, 0.12f);
    }

    @Override
    protected long refreshMillis() {
        return 500;
    }

    @Override
    protected void buildLines(List<String> out, boolean preview) {
        int ping = preview && !Compat.inWorld() ? 42 : Compat.ping();
        out.add(ping < 0 ? "Ping: --" : "Ping: " + ping + " ms");
    }
}
