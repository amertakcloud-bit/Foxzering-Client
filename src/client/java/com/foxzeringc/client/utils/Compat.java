package com.foxzeringc.client.utils;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Single access point for Minecraft APIs that tend to move between versions
 * (screen handling, connection info, sounds, key names).
 *
 * <p>If a Minecraft update breaks compilation, this class is the first place to look:
 * the rest of the client only talks to Minecraft through this class, {@code Gfx}
 * and a handful of stable calls.</p>
 */
public final class Compat {
    /** Value used for "no key bound". */
    public static final int NO_KEY = InputConstants.UNKNOWN.getValue();

    private Compat() {}

    /** @return the running Minecraft instance. */
    public static Minecraft mc() {
        return Minecraft.getInstance();
    }

    /** Opens a screen (26.2+ moved {@code setScreen} to the {@code Gui} object). */
    public static void openScreen(Screen screen) {
        mc().gui.setScreen(screen);
    }

    /** @return the screen currently shown, or {@code null} when playing. */
    public static Screen currentScreen() {
        return mc().gui.screen();
    }

    /** @return GUI-scaled window width. */
    public static int guiWidth() {
        return mc().getWindow().getGuiScaledWidth();
    }

    /** @return GUI-scaled window height. */
    public static int guiHeight() {
        return mc().getWindow().getGuiScaledHeight();
    }

    /** @return true when a world is loaded and the local player exists. */
    public static boolean inWorld() {
        Minecraft mc = mc();
        return mc.player != null && mc.level != null;
    }

    /** @return the current frames per second. */
    public static int fps() {
        return mc().getFps();
    }

    /** @return latency in ms of the local player, or -1 when unknown. */
    public static int ping() {
        Minecraft mc = mc();
        if (mc.player == null || mc.getConnection() == null) return -1;
        PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
        return info == null ? -1 : info.getLatency();
    }

    /** @return a human readable name of the current server. */
    public static String serverLabel() {
        Minecraft mc = mc();
        if (mc.player == null) return "Not connected";
        ServerData data = mc.getCurrentServer();
        if (data != null) return data.ip;
        return mc.getSingleplayerServer() != null ? "Singleplayer" : "Unknown";
    }

    /** @return the display name configured for the server, or the label. */
    public static String serverDisplayName() {
        ServerData data = mc().getCurrentServer();
        if (data != null && data.name != null && !data.name.isEmpty()) return data.name;
        return serverLabel();
    }

    /** Plays the UI click sound. */
    public static void clickSound(float pitch) {
        mc().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, pitch));
    }

    /** @return true if the key code means "unbound". */
    public static boolean isUnbound(int code) {
        return code == NO_KEY || code < 0;
    }

    /** @return a short upper-case name for a key code. */
    public static String keyName(int code) {
        if (isUnbound(code)) return "NONE";
        try {
            String name = InputConstants.Type.KEYBOARD.getOrCreate(code).getDisplayName().getString();
            return name.toUpperCase(Locale.ROOT);
        } catch (Throwable t) {
            return "KEY " + code;
        }
    }

    /** @return the version of a loaded mod, or "unknown". */
    public static String modVersion(String modId) {
        Optional<ModContainer> mod = FabricLoader.getInstance().getModContainer(modId);
        return mod.map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("unknown");
    }

    /** @return the Minecraft version string. */
    public static String mcVersion() {
        return modVersion("minecraft");
    }

    /** Snapshot of a resource pack for the Resource Pack Manager tool. */
    public record PackInfo(String id, String title, boolean selected, boolean required) {}

    /** @return all available resource packs; selected ones are listed in priority order (lowest first). */
    public static List<PackInfo> packs() {
        PackRepository repo = mc().getResourcePackRepository();
        List<String> selected = new ArrayList<>(repo.getSelectedIds());
        List<PackInfo> out = new ArrayList<>();
        for (String id : selected) {
            Pack p = repo.getPack(id);
            if (p != null) out.add(new PackInfo(p.getId(), p.getTitle().getString(), true, p.isRequired()));
        }
        for (Pack p : repo.getAvailablePacks()) {
            if (!selected.contains(p.getId())) out.add(new PackInfo(p.getId(), p.getTitle().getString(), false, p.isRequired()));
        }
        return out;
    }

    /** Applies a new pack selection (ordered ids) and reloads resources. */
    public static void applyPacks(List<String> orderedIds) {
        Minecraft mc = mc();
        PackRepository repo = mc.getResourcePackRepository();
        repo.setSelected(orderedIds);
        mc.options.updateResourcePacks(repo);
        mc.reloadResourcePacks();
    }

    /** @return number of players in the current tab list, or -1. */
    public static int onlinePlayers() {
        Minecraft mc = mc();
        return mc.getConnection() == null ? -1 : mc.getConnection().getOnlinePlayers().size();
    }

    /** @return the server version text, or an empty string. */
    public static String serverVersion() {
        ServerData data = mc().getCurrentServer();
        return data == null || data.version == null ? "" : data.version.getString();
    }
}
