package com.foxzeringc.client.config;

import com.foxzeringc.FoxzeringClient;
import com.foxzeringc.client.hud.HudModule;
import com.foxzeringc.client.keybind.KeybindManager;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.modules.ModuleManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

/**
 * Loads and saves the FOXZERING configuration in {@code .minecraft/config/foxzering/}.
 *
 * <ul>
 *   <li>{@code config.json}  - general / appearance / theme / animation / sound / HUD options</li>
 *   <li>{@code modules.json} - enabled state, keybind and settings of every module</li>
 *   <li>{@code hud.json}     - HUD element positions</li>
 *   <li>{@code profiles/}    - named snapshots of all three files</li>
 *   <li>{@code exports/}     - exported bundles (also the place to drop files for import)</li>
 * </ul>
 *
 * <p>Writes happen on a background thread through a temporary file and an atomic move, so a crash
 * can never leave half-written JSON. A corrupt file is renamed to {@code *.corrupt} and replaced by defaults.</p>
 */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "foxzering-config-io");
        t.setDaemon(true);
        return t;
    });
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private static volatile boolean dirty;
    private static volatile long lastChange;
    private static String lastMessage = "";

    private ConfigManager() {}

    /** @return the configuration directory (created if missing). */
    public static Path dir() {
        Path p = FabricLoader.getInstance().getConfigDir().resolve("foxzering");
        try {
            Files.createDirectories(p);
        } catch (IOException e) {
            FoxzeringClient.LOGGER.error("Cannot create config directory {}", p, e);
        }
        return p;
    }

    /** @return the profiles directory. */
    public static Path profilesDir() {
        return sub("profiles");
    }

    /** @return the exports directory. */
    public static Path exportsDir() {
        return sub("exports");
    }

    private static Path sub(String name) {
        Path p = dir().resolve(name);
        try {
            Files.createDirectories(p);
        } catch (IOException e) {
            FoxzeringClient.LOGGER.error("Cannot create directory {}", p, e);
        }
        return p;
    }

    /** @return the last status or error message produced by a config operation. */
    public static String lastMessage() {
        return lastMessage;
    }

    /** Requests a save soon (debounced in {@link #tick()}). */
    public static void markDirty() {
        dirty = true;
        lastChange = System.currentTimeMillis();
    }

    /** Saves when changes are pending and have been stable for two seconds. */
    public static void tick() {
        if (dirty && GeneralConfig.get().general.autoSave && System.currentTimeMillis() - lastChange > 2000) save();
    }

    // ------------------------------------------------------------------ load

    /** Loads all files; missing files are created from defaults. */
    public static void load() {
        Path dir = dir();
        GeneralConfig cfg = new GeneralConfig();
        JsonObject general = readObject(dir.resolve("config.json"));
        if (general != null) {
            try {
                GeneralConfig parsed = GSON.fromJson(general, GeneralConfig.class);
                if (parsed != null) cfg = parsed;
            } catch (JsonParseException e) {
                quarantine(dir.resolve("config.json"), e);
            }
        }
        GeneralConfig.set(cfg);
        applyModules(readObject(dir.resolve("modules.json")));
        applyHud(readObject(dir.resolve("hud.json")));
        finishApply();
        dirty = false;
        save();
    }

    private static JsonObject readObject(Path file) {
        if (!Files.isRegularFile(file)) return null;
        try {
            JsonElement el = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
            if (el.isJsonObject()) return el.getAsJsonObject();
            quarantine(file, new JsonParseException("root is not an object"));
        } catch (IOException | JsonParseException | IllegalStateException e) {
            quarantine(file, e);
        }
        return null;
    }

    private static void quarantine(Path file, Exception cause) {
        Path target = file.resolveSibling(file.getFileName() + ".corrupt");
        try {
            Files.move(file, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
            // nothing else we can do
        }
        lastMessage = "Corrupt file " + file.getFileName() + " replaced by defaults";
        FoxzeringClient.LOGGER.warn("{} ({}). Kept a copy as {}", lastMessage, cause.getMessage(), target.getFileName());
    }

    private static void applyModules(JsonObject root) {
        for (Module m : ModuleManager.all()) m.resetToDefaultsSilently();
        if (root == null || !root.has("modules") || !root.get("modules").isJsonObject()) return;
        JsonObject mods = root.getAsJsonObject("modules");
        for (Module m : ModuleManager.all()) {
            JsonElement e = mods.get(m.id);
            if (e != null && e.isJsonObject()) m.fromJson(e.getAsJsonObject());
        }
    }

    private static void applyHud(JsonObject root) {
        if (root == null || !root.has("elements") || !root.get("elements").isJsonObject()) return;
        JsonObject els = root.getAsJsonObject("elements");
        for (HudModule h : ModuleManager.hudModules()) {
            JsonElement e = els.get(h.id);
            if (e != null && e.isJsonObject()) h.positionFromJson(e.getAsJsonObject());
        }
    }

    private static void finishApply() {
        KeybindManager.applyAll();
        if (com.foxzeringc.client.utils.Compat.mc() != null && com.foxzeringc.client.utils.Compat.mc().options != null) {
            ModuleManager.syncAll();
        }
    }

    // ------------------------------------------------------------------ save

    private static JsonObject modulesJson() {
        JsonObject root = new JsonObject();
        root.addProperty("version", 1);
        JsonObject mods = new JsonObject();
        for (Module m : ModuleManager.all()) mods.add(m.id, m.toJson());
        root.add("modules", mods);
        return root;
    }

    private static JsonObject hudJson() {
        JsonObject root = new JsonObject();
        root.addProperty("version", 1);
        JsonObject els = new JsonObject();
        for (HudModule h : ModuleManager.hudModules()) els.add(h.id, h.positionToJson());
        root.add("elements", els);
        return root;
    }

    /** Serialises everything now and writes the files on the IO thread. */
    public static void save() {
        KeybindManager.syncFromMappings();
        dirty = false;
        Path dir = dir();
        String general = GSON.toJson(GeneralConfig.get());
        String modules = GSON.toJson(modulesJson());
        String hud = GSON.toJson(hudJson());
        IO.execute(() -> {
            write(dir.resolve("config.json"), general);
            write(dir.resolve("modules.json"), modules);
            write(dir.resolve("hud.json"), hud);
        });
    }

    /** Saves synchronously (used on shutdown). */
    public static void saveNow() {
        KeybindManager.syncFromMappings();
        dirty = false;
        Path dir = dir();
        write(dir.resolve("config.json"), GSON.toJson(GeneralConfig.get()));
        write(dir.resolve("modules.json"), GSON.toJson(modulesJson()));
        write(dir.resolve("hud.json"), GSON.toJson(hudJson()));
    }

    private static void write(Path file, String content) {
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.writeString(tmp, content, StandardCharsets.UTF_8);
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicFailed) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            FoxzeringClient.LOGGER.error("Could not write {}", file, e);
            lastMessage = "Could not write " + file.getFileName();
        }
    }

    // ------------------------------------------------------------------ bundles, profiles, import/export

    /** @return a JSON bundle of the complete configuration. */
    public static JsonObject bundle() {
        KeybindManager.syncFromMappings();
        JsonObject root = new JsonObject();
        root.addProperty("format", "foxzering-config");
        root.addProperty("formatVersion", 1);
        root.addProperty("clientVersion", com.foxzeringc.client.utils.Compat.modVersion(FoxzeringClient.MOD_ID));
        root.add("config", GSON.toJsonTree(GeneralConfig.get()));
        root.add("modules", modulesJson());
        root.add("hud", hudJson());
        return root;
    }

    /**
     * Applies a bundle.
     *
     * @return null on success or an error message
     */
    public static String applyBundle(JsonObject root) {
        if (root == null || !root.has("format") || !"foxzering-config".equals(root.get("format").getAsString())) {
            return "Not a FOXZERING configuration file";
        }
        try {
            if (root.has("config") && root.get("config").isJsonObject()) {
                GeneralConfig parsed = GSON.fromJson(root.get("config"), GeneralConfig.class);
                if (parsed != null) GeneralConfig.set(parsed);
            }
            applyModules(root.has("modules") && root.get("modules").isJsonObject() ? root.getAsJsonObject("modules") : null);
            applyHud(root.has("hud") && root.get("hud").isJsonObject() ? root.getAsJsonObject("hud") : null);
            finishApply();
            save();
            return null;
        } catch (JsonParseException | IllegalStateException | ClassCastException e) {
            FoxzeringClient.LOGGER.warn("Import failed", e);
            return "Invalid file: " + e.getMessage();
        }
    }

    private static String safeName(String name) {
        String n = name == null ? "" : name.trim().replaceAll("[^A-Za-z0-9_\\- ]", "").replace(' ', '_');
        return n.isEmpty() ? "profile" : n.substring(0, Math.min(32, n.length()));
    }

    /** Exports the whole configuration; @return the file written, or null on failure. */
    public static Path export() {
        Path file = exportsDir().resolve("foxzering-" + LocalDateTime.now().format(STAMP) + ".json");
        try {
            Files.writeString(file, GSON.toJson(bundle()), StandardCharsets.UTF_8);
            lastMessage = "Exported " + file.getFileName();
            return file;
        } catch (IOException e) {
            lastMessage = "Export failed: " + e.getMessage();
            return null;
        }
    }

    /** Imports a bundle file; @return null on success or an error message. */
    public static String importFile(Path file) {
        JsonObject root;
        try {
            JsonElement el = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
            root = el.isJsonObject() ? el.getAsJsonObject() : null;
        } catch (IOException | JsonParseException e) {
            lastMessage = "Cannot read " + file.getFileName();
            return lastMessage;
        }
        String err = applyBundle(root);
        lastMessage = err == null ? "Imported " + file.getFileName() : err;
        return err;
    }

    /** Saves the current configuration as a named profile. */
    public static boolean saveProfile(String name) {
        Path file = profilesDir().resolve(safeName(name) + ".json");
        try {
            Files.writeString(file, GSON.toJson(bundle()), StandardCharsets.UTF_8);
            lastMessage = "Saved profile " + file.getFileName();
            return true;
        } catch (IOException e) {
            lastMessage = "Could not save profile: " + e.getMessage();
            return false;
        }
    }

    /** Loads a profile by file name (including .json). */
    public static String loadProfile(String fileName) {
        return importFile(profilesDir().resolve(fileName));
    }

    /** Deletes a profile file. */
    public static boolean deleteProfile(String fileName) {
        try {
            return Files.deleteIfExists(profilesDir().resolve(fileName));
        } catch (IOException e) {
            lastMessage = "Could not delete " + fileName;
            return false;
        }
    }

    /** @return profile file names sorted alphabetically. */
    public static List<String> listProfiles() {
        return listJson(profilesDir());
    }

    /** @return exported bundle file names, newest first. */
    public static List<String> listExports() {
        List<String> l = listJson(exportsDir());
        java.util.Collections.reverse(l);
        return l;
    }

    private static List<String> listJson(Path folder) {
        List<String> out = new ArrayList<>();
        try (Stream<Path> s = Files.list(folder)) {
            s.filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
                .map(p -> p.getFileName().toString()).sorted().forEach(out::add);
        } catch (IOException e) {
            FoxzeringClient.LOGGER.warn("Cannot list {}", folder, e);
        }
        return out;
    }

    /** Restores every setting, module and HUD position to its default. */
    public static void resetAll() {
        GeneralConfig.set(new GeneralConfig());
        ModuleManager.resetAll();
        KeybindManager.applyAll();
        ModuleManager.syncAll();
        save();
        lastMessage = "All settings reset to defaults";
    }

    /** Restores only the general options (not modules). */
    public static void resetGeneral() {
        GeneralConfig.set(new GeneralConfig());
        markDirty();
    }
}
