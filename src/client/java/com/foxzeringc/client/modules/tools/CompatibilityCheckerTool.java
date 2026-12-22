package com.foxzeringc.client.modules.tools;

import com.foxzeringc.client.render.Theme;
import com.foxzeringc.FoxzeringClient;
import com.foxzeringc.client.config.ConfigManager;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.keybind.KeybindManager;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Icons;
import com.foxzeringc.client.utils.Compat;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** Runs environment checks (Java, Minecraft, Fabric API, conflicting mods, config health). */
public final class CompatibilityCheckerTool implements Tool {
    private enum Status { OK, WARN, FAIL }

    private record Check(String name, Status status, String detail) {}

    private static final String[][] KNOWN_ISSUES = {
        {"optifabric", "OptiFabric (OptiFine bridge) is not supported and may break HUD rendering."},
        {"optifine", "OptiFine is not a Fabric mod and is unsupported."},
    };

    private final List<Check> checks = new ArrayList<>();

    @Override
    public String name() {
        return "Compatibility Checker";
    }

    @Override
    public String description() {
        return "Checks Java, Fabric API, mods and config health.";
    }

    @Override
    public String icon() {
        return "shield";
    }

    @Override
    public void onOpen() {
        run();
    }

    private void run() {
        checks.clear();
        FabricLoader loader = FabricLoader.getInstance();
        int java = Runtime.version().feature();
        checks.add(new Check("Java version", java >= 25 ? Status.OK : Status.FAIL, "Java " + java + (java >= 25 ? "" : " (25 or newer required)")));
        String mc = Compat.mcVersion();
        checks.add(new Check("Minecraft version", mc.startsWith("26.3") ? Status.OK : Status.WARN,
            mc + (mc.startsWith("26.3") ? "" : " (built for 26.3)")));
        boolean api = loader.isModLoaded("fabric-api");
        checks.add(new Check("Fabric API", api ? Status.OK : Status.FAIL, api ? Compat.modVersion("fabric-api") : "Missing - install Fabric API"));
        checks.add(new Check("Fabric Loader", Status.OK, Compat.modVersion("fabricloader")));
        boolean issue = false;
        for (String[] k : KNOWN_ISSUES) {
            if (loader.isModLoaded(k[0])) {
                issue = true;
                checks.add(new Check("Conflicting mod: " + k[0], Status.WARN, k[1]));
            }
        }
        if (!issue) checks.add(new Check("Known conflicts", Status.OK, "None detected"));
        boolean writable = Files.isWritable(ConfigManager.dir());
        checks.add(new Check("Config folder", writable ? Status.OK : Status.FAIL, writable ? "Writable" : "Not writable: " + ConfigManager.dir()));
        int keyConflicts = KeybindManager.findConflicts().size();
        checks.add(new Check("Keybinds", keyConflicts == 0 ? Status.OK : Status.WARN, keyConflicts == 0 ? "No conflicts" : keyConflicts + " conflict(s) - see Keybind Manager"));
        long total = loader.getAllMods().stream().filter(m -> m.getContainingMod().isEmpty()).count();
        checks.add(new Check("Loaded mods", Status.OK, total + " mods, FOXZERING " + Compat.modVersion(FoxzeringClient.MOD_ID)));
    }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        if (ui.button(x, y, 110, 20, "Run again", "reset", true)) run();
        int cy = y + 30;
        for (Check c : checks) {
            ui.card(x, cy, w - 8, 28, false);
            int col = c.status() == Status.OK ? Colors.GREEN : (c.status() == Status.WARN ? Colors.YELLOW : Colors.RED);
            Icons.draw(ui.g, c.status() == Status.OK ? "check" : (c.status() == Status.WARN ? "about" : "close"), x + 10, cy + 8, 1, col);
            ui.g.text(c.name(), x + 30, cy + 6, Theme.text());
            ui.g.text(c.detail(), x + 30, cy + 17, Theme.textDim());
            cy += 32;
        }
    }
}
