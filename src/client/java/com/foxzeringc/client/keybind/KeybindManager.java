package com.foxzeringc.client.keybind;

import com.foxzeringc.FoxzeringClient;
import com.foxzeringc.client.gui.screens.FoxMainScreen;
import com.foxzeringc.client.modules.Module;
import com.foxzeringc.client.modules.ModuleManager;
import com.foxzeringc.client.utils.Compat;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registers one vanilla {@link KeyMapping} for opening the GUI and one per module.
 *
 * <p>Using real key mappings means keybinds appear in Minecraft's Controls menu, are checked by
 * vanilla's own conflict highlighting, and respect the active screen. Module keys start unbound;
 * FOXZERING additionally refuses to bind the same key to two FOXZERING modules.</p>
 */
public final class KeybindManager {
    private static KeyMapping.Category category;
    private static KeyMapping openKey;
    private static final Map<String, KeyMapping> MODULE_KEYS = new HashMap<>();

    private KeybindManager() {}

    /** Registers all key mappings. Must run during client initialisation. */
    public static void register() {
        category = KeyMapping.Category.register(FoxzeringClient.id("main"));
        openKey = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.foxzering-client.open_gui", InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT, category));
        for (Module m : ModuleManager.all()) {
            KeyMapping km = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.foxzering-client.module." + m.id, InputConstants.Type.KEYBOARD, Compat.NO_KEY, category));
            MODULE_KEYS.put(m.id, km);
        }
    }

    /** @return the open-GUI mapping. */
    public static KeyMapping openKey() {
        return openKey;
    }

    /** @return true if the key event matches the open-GUI key. */
    public static boolean isOpenKey(KeyEvent event) {
        return openKey != null && openKey.matches(event);
    }

    /** Changes the open-GUI key. */
    public static void setOpenKey(int code) {
        applyKey(openKey, code);
        Compat.mc().options.save();
    }

    /** @return the key code currently assigned to the open-GUI key. */
    public static int openKeyCode() {
        return codeOf(openKey);
    }

    /** Pushes the key codes stored on modules into their key mappings (after loading a config). */
    public static void applyAll() {
        for (Module m : ModuleManager.all()) {
            KeyMapping km = MODULE_KEYS.get(m.id);
            if (km != null) applyKey(km, m.getKeyCode());
        }
        KeyMapping.resetMapping();
    }

    /** Copies key codes from the mappings back to modules (user may rebind in vanilla Controls). */
    public static void syncFromMappings() {
        for (Module m : ModuleManager.all()) {
            KeyMapping km = MODULE_KEYS.get(m.id);
            if (km != null) m.setKeyCode(codeOf(km));
        }
    }

    private static int codeOf(KeyMapping km) {
        if (km == null || km.isUnbound()) return Compat.NO_KEY;
        return InputConstants.getKey(km.saveString()).getValue();
    }

    private static void applyKey(KeyMapping km, int code) {
        km.setKey(Compat.isUnbound(code) ? InputConstants.UNKNOWN : InputConstants.Type.KEYBOARD.getOrCreate(code));
        KeyMapping.resetMapping();
    }

    /**
     * Binds a key to a module.
     *
     * @return null on success, otherwise the name of the FOXZERING function that already uses the key
     */
    public static String bind(Module module, int code) {
        if (!Compat.isUnbound(code)) {
            for (Module other : ModuleManager.all()) {
                if (other != module && other.getKeyCode() == code) return other.name;
            }
            if (code == openKeyCode()) return "Open GUI";
        }
        module.setKeyCode(code);
        KeyMapping km = MODULE_KEYS.get(module.id);
        if (km != null) applyKey(km, code);
        Compat.mc().options.save();
        com.foxzeringc.client.config.ConfigManager.markDirty();
        return null;
    }

    /** Lists conflicts of every kind (FOXZERING and vanilla) for the Keybind Manager tool. */
    public static List<String> findConflicts() {
        List<String> out = new ArrayList<>();
        Map<Integer, List<String>> byKey = new HashMap<>();
        for (Module m : ModuleManager.all()) {
            if (!Compat.isUnbound(m.getKeyCode())) byKey.computeIfAbsent(m.getKeyCode(), k -> new ArrayList<>()).add(m.name);
        }
        byKey.computeIfAbsent(openKeyCode(), k -> new ArrayList<>()).add("Open GUI");
        for (Map.Entry<Integer, List<String>> e : byKey.entrySet()) {
            if (e.getValue().size() > 1) out.add(Compat.keyName(e.getKey()) + ": " + String.join(", ", e.getValue()));
        }
        for (KeyMapping vanilla : Compat.mc().options.keyMappings) {
            if (vanilla.isUnbound() || MODULE_KEYS.containsValue(vanilla) || vanilla == openKey) continue;
            int code = codeOf(vanilla);
            List<String> ours = byKey.get(code);
            if (ours != null) {
                out.add(Compat.keyName(code) + ": " + String.join(", ", ours) + " / " + Component.translatable(vanilla.getName()).getString());
            }
        }
        return out;
    }

    /** Handles key presses once per client tick. */
    public static void tick(Minecraft mc) {
        while (openKey.consumeClick()) {
            if (mc.gui.screen() == null) Compat.openScreen(new FoxMainScreen());
        }
        for (Module m : ModuleManager.all()) {
            KeyMapping km = MODULE_KEYS.get(m.id);
            if (km == null) continue;
            while (km.consumeClick()) {
                if (mc.gui.screen() == null) m.toggle();
            }
        }
    }
}
