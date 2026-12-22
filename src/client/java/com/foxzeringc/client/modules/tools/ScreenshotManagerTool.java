package com.foxzeringc.client.modules.tools;

import com.foxzeringc.FoxzeringClient;
import com.foxzeringc.client.gui.components.ScrollArea;
import com.foxzeringc.client.gui.components.Ui;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.SystemUtil;
import com.foxzeringc.client.utils.TextUtil;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

/** Lists, opens and deletes screenshots from {@code .minecraft/screenshots}. Folder scans run off the render thread. */
public final class ScreenshotManagerTool implements Tool {
    private record Shot(String name, long size, long modified) {}

    private volatile List<Shot> shots = new ArrayList<>();
    private volatile boolean loading;
    private final ScrollArea scroll = new ScrollArea();
    private String pendingDelete = "";
    private String message = "";

    private Path folder() {
        return FabricLoader.getInstance().getGameDir().resolve("screenshots");
    }

    @Override
    public String name() {
        return "Screenshot Manager";
    }

    @Override
    public String description() {
        return "Browse, open and delete screenshots.";
    }

    @Override
    public String icon() {
        return "camera";
    }

    @Override
    public void onOpen() {
        refresh();
    }

    private void refresh() {
        if (loading) return;
        loading = true;
        Path dir = folder();
        CompletableFuture.runAsync(() -> {
            List<Shot> list = new ArrayList<>();
            if (Files.isDirectory(dir)) {
                try (Stream<Path> s = Files.list(dir)) {
                    s.filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png")).forEach(p -> {
                        try {
                            list.add(new Shot(p.getFileName().toString(), Files.size(p), Files.getLastModifiedTime(p).toMillis()));
                        } catch (IOException ignored) {
                            // file vanished while scanning
                        }
                    });
                } catch (IOException e) {
                    FoxzeringClient.LOGGER.warn("Could not list screenshots", e);
                }
            }
            list.sort((a, b) -> Long.compare(b.modified(), a.modified()));
            shots = list;
            loading = false;
        });
    }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        List<Shot> list = shots;
        long total = 0;
        for (Shot s : list) total += s.size();
        if (ui.button(x, y, 90, 20, "Refresh", "reset", false)) refresh();
        if (ui.button(x + 98, y, 130, 20, "Open folder", "folder", true)) {
            if (!Files.isDirectory(folder())) message = "No screenshots folder yet (press F2 in game).";
            else if (!SystemUtil.openFolder(folder())) message = "Could not open the folder.";
        }
        ui.g.text(loading ? "Scanning..." : list.size() + " screenshots, " + (total / 1024 / 1024) + " MB", x + 240, y + 6, Theme.textDim());
        if (!message.isEmpty()) ui.g.text(message, x, y + 26, Theme.accent());

        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT);
        scroll.begin(ui, x, y + 38, w, h - 38);
        int cy = scroll.originY();
        for (Shot s : list) {
            if (scroll.visible(cy, 26)) {
                ui.card(x, cy, w - 8, 24, false);
                ui.g.text(TextUtil.clip(s.name(), 30), x + 10, cy + 8, Theme.text());
                ui.g.text(fmt.format(new Date(s.modified())) + "   " + (s.size() / 1024) + " KB", x + 250, cy + 8, Theme.textDim());
                boolean armed = pendingDelete.equals(s.name());
                if (ui.button(x + w - 8 - 8 - 84, cy + 3, 84, 18, armed ? "Confirm" : "Delete", "trash", armed)) {
                    if (armed) {
                        try {
                            Files.deleteIfExists(folder().resolve(s.name()));
                            message = "Deleted " + s.name();
                        } catch (IOException e) {
                            message = "Could not delete: " + e.getMessage();
                        }
                        pendingDelete = "";
                        refresh();
                    } else {
                        pendingDelete = s.name();
                    }
                }
            }
            cy += 28;
        }
        if (list.isEmpty() && !loading) ui.dim(x + 4, cy + 4, "No screenshots found. Press F2 in game to take one.");
        scroll.end(ui, cy - scroll.originY());
    }
}
