package com.foxzeringc.client.module;

import com.foxzeringc.client.config.ClientConfig;
import net.minecraft.client.Minecraft;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final List<ClientModule> MODULES = new ArrayList<>();
    private ModuleManager() {}

    public static void registerDefaults() {
        if (!MODULES.isEmpty()) return;
        add("fps_hud", "FPS Counter", "HUD", "បង្ហាញ FPS បច្ចុប្បន្ន", true);
        add("coordinates", "Coordinates", "HUD", "បង្ហាញទីតាំង XYZ របស់អ្នក", true);
        add("direction", "Direction", "HUD", "បង្ហាញទិសដៅដែលអ្នកកំពុងមើល", false);
        add("keystrokes", "Keystrokes", "HUD", "ស្ថានភាពប៊ូតុងចលនា (កំពុងរៀបចំ)", false);
        add("cps", "CPS Counter", "HUD", "រាប់ការចុចក្នុងមួយវិនាទី (កំពុងរៀបចំ)", false);
        add("armor_status", "Armor Status", "HUD", "បង្ហាញស្ថានភាពគ្រឿងសឹក (កំពុងរៀបចំ)", false);
        add("potion_status", "Potion Status", "HUD", "បង្ហាញឥទ្ធិពល Potion (កំពុងរៀបចំ)", false);
        add("hit_indicator", "Hit Indicator", "PvP", "សញ្ញាបង្ហាញពេលវាយត្រូវ (កំពុងរៀបចំ)", false);
        add("combo_counter", "Combo Counter", "PvP", "រាប់ Combo (កំពុងរៀបចំ)", false);
        add("toggle_sprint", "Toggle Sprint", "Movement", "ប្តូរស្ថានភាព Sprint (កំពុងរៀបចំ)", false);
    }

    private static void add(String id, String name, String category, String description, boolean defaultValue) {
        boolean enabled = ClientConfig.getBoolean("module." + id, defaultValue);
        MODULES.add(new ClientModule(id, name, category, description, enabled));
    }
    public static List<ClientModule> all() { return Collections.unmodifiableList(MODULES); }
    public static List<ClientModule> byCategory(String category) {
        return MODULES.stream().filter(m -> m.category().equals(category)).toList();
    }
    public static ClientModule get(String id) { return MODULES.stream().filter(m -> m.id().equals(id)).findFirst().orElse(null); }
    public static boolean isEnabled(String id) { ClientModule m = get(id); return m != null && m.enabled(); }
    public static void setEnabled(ClientModule module, boolean enabled) {
        module.setEnabled(enabled);
        ClientConfig.set("module." + module.id(), Boolean.toString(enabled));
        ClientConfig.save();
    }
    public static void tick(Minecraft client) { /* Reserved for active client-side module tick handlers. */ }
}
