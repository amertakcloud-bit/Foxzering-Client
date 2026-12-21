package com.foxzeringc.client.utils;

import com.foxzeringc.FoxzeringClient;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

/** Operating system helpers that do not depend on Minecraft APIs. */
public final class SystemUtil {
    private SystemUtil() {}

    /**
     * Opens a folder in the system file explorer without blocking the game thread.
     *
     * @return true if the process could be started
     */
    public static boolean openFolder(Path folder) {
        try {
            String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
            String target = folder.toAbsolutePath().toString();
            ProcessBuilder pb;
            if (os.contains("win")) pb = new ProcessBuilder("explorer.exe", target);
            else if (os.contains("mac")) pb = new ProcessBuilder("open", target);
            else pb = new ProcessBuilder("xdg-open", target);
            pb.start();
            return true;
        } catch (IOException | RuntimeException e) {
            FoxzeringClient.LOGGER.warn("Could not open folder {}: {}", folder, e.toString());
            return false;
        }
    }
}
