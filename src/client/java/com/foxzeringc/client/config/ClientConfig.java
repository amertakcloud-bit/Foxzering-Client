package com.foxzeringc.client.config;

import com.foxzeringc.FoxzeringClient;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ClientConfig {
    private static final Properties VALUES = new Properties();
    private static final Path FILE = Path.of("config", "foxzering", "client.properties");
    private ClientConfig() {}
    public static synchronized void load() {
        try {
            Files.createDirectories(FILE.getParent());
            if (Files.exists(FILE)) try (InputStream in = Files.newInputStream(FILE)) { VALUES.load(in); }
        } catch (IOException e) { FoxzeringClient.LOGGER.error("Could not load Foxzering config", e); }
    }
    public static synchronized boolean getBoolean(String key, boolean fallback) {
        return Boolean.parseBoolean(VALUES.getProperty(key, Boolean.toString(fallback)));
    }
    public static synchronized void set(String key, String value) { VALUES.setProperty(key, value); }
    public static synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) { VALUES.store(out, "FOXZERING CLIENT configuration"); }
        } catch (IOException e) { FoxzeringClient.LOGGER.error("Could not save Foxzering config", e); }
    }
}
