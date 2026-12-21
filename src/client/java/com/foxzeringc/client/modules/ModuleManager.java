package com.foxzeringc.client.modules;

import com.foxzeringc.FoxzeringClient;
import com.foxzeringc.client.hud.HudModule;
import com.foxzeringc.client.modules.combat.AttackInfoModule;
import com.foxzeringc.client.modules.combat.ComboCounterModule;
import com.foxzeringc.client.modules.combat.ReachDisplayModule;
import com.foxzeringc.client.modules.combat.TargetInfoModule;
import com.foxzeringc.client.modules.movement.MovementHudModule;
import com.foxzeringc.client.modules.movement.SprintStatusModule;
import com.foxzeringc.client.modules.movement.ToggleSneakModule;
import com.foxzeringc.client.modules.movement.ToggleSprintModule;
import com.foxzeringc.client.modules.pvp.ArmorDurabilityModule;
import com.foxzeringc.client.modules.pvp.ArmorStatusModule;
import com.foxzeringc.client.modules.pvp.CoordinatesModule;
import com.foxzeringc.client.modules.pvp.CpsModule;
import com.foxzeringc.client.modules.pvp.DirectionModule;
import com.foxzeringc.client.modules.pvp.FpsModule;
import com.foxzeringc.client.modules.pvp.KeystrokesModule;
import com.foxzeringc.client.modules.pvp.PingModule;
import com.foxzeringc.client.modules.pvp.PotionStatusModule;
import com.foxzeringc.client.modules.visuals.CrosshairModule;
import com.foxzeringc.client.modules.visuals.HitIndicatorModule;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Owns every module instance and offers lookup, search and lifecycle helpers. */
public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private static final List<HudModule> HUD_MODULES = new ArrayList<>();
    private static final Map<String, Module> BY_ID = new HashMap<>();
    private static CrosshairModule crosshair;

    private ModuleManager() {}

    /** Creates all modules. Must be called once at startup. */
    public static void init() {
        // PvP - player information
        register(new FpsModule());
        register(new CpsModule());
        register(new PingModule());
        register(new KeystrokesModule());
        register(new CoordinatesModule());
        register(new DirectionModule());
        register(new ArmorStatusModule());
        register(new ArmorDurabilityModule());
        register(new PotionStatusModule());
        // Combat information
        register(new ComboCounterModule());
        register(new TargetInfoModule());
        register(new ReachDisplayModule());
        register(new AttackInfoModule());
        // Visuals
        crosshair = new CrosshairModule();
        register(crosshair);
        register(new HitIndicatorModule());
        // Movement
        register(new ToggleSprintModule());
        register(new ToggleSneakModule());
        register(new SprintStatusModule());
        register(new MovementHudModule());
        FoxzeringClient.LOGGER.info("Registered {} modules ({} HUD elements)", MODULES.size(), HUD_MODULES.size());
    }

    private static void register(Module module) {
        if (BY_ID.containsKey(module.id)) throw new IllegalStateException("Duplicate module id " + module.id);
        MODULES.add(module);
        BY_ID.put(module.id, module);
        if (module instanceof HudModule hud) HUD_MODULES.add(hud);
    }

    /** @return all modules. */
    public static List<Module> all() {
        return Collections.unmodifiableList(MODULES);
    }

    /** @return all HUD modules. */
    public static List<HudModule> hudModules() {
        return Collections.unmodifiableList(HUD_MODULES);
    }

    /** @return the crosshair module. */
    public static CrosshairModule crosshair() {
        return crosshair;
    }

    /** @return module with the given id, or null. */
    public static Module byId(String id) {
        return BY_ID.get(id);
    }

    /** Filters modules by category (null = all) and a case-insensitive text query. */
    public static List<Module> search(Category category, String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) {
            if (category != null && m.category != category) continue;
            if (!q.isEmpty() && !m.name.toLowerCase(Locale.ROOT).contains(q)
                && !m.description.toLowerCase(Locale.ROOT).contains(q)) continue;
            out.add(m);
        }
        return out;
    }

    /** @return number of enabled modules. */
    public static int enabledCount() {
        int n = 0;
        for (Module m : MODULES) if (m.isEnabled()) n++;
        return n;
    }

    /** Makes every module's active state match its enabled flag (after loading a config). */
    public static void syncAll() {
        for (Module m : MODULES) m.syncActive();
    }

    /** Ticks enabled modules; failures are contained per module. */
    public static void tick(Minecraft mc) {
        for (Module m : MODULES) {
            if (!m.isEnabled()) continue;
            try {
                m.onTick(mc);
            } catch (RuntimeException e) {
                FoxzeringClient.LOGGER.error("Module {} threw in onTick and was disabled", m.id, e);
                m.setEnabled(false);
            }
        }
    }

    /** Notifies modules that the world was left. */
    public static void onWorldLeave() {
        for (Module m : MODULES) m.onWorldLeave();
    }

    /** Restores every module to its defaults. */
    public static void resetAll() {
        for (Module m : MODULES) m.resetToDefaults();
    }

    /** Runs disable hooks so vanilla options changed by modules are restored on exit. */
    public static void shutdown() {
        for (Module m : MODULES) m.deactivateForShutdown();
    }
}
