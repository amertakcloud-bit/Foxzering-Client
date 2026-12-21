package com.foxzeringc.client.modules.pvp;

import com.foxzeringc.client.config.GeneralConfig;
import com.foxzeringc.client.hud.TextHudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.setting.BoolSetting;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.utils.Compat;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Shows exact armor durability numbers, coloured from green (new) to red (almost broken). */
public final class ArmorDurabilityModule extends TextHudModule {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] NAMES = {"Helmet", "Chest", "Legs", "Boots"};

    private final BoolSetting colored = add(new BoolSetting("colored", "Colour by durability", "Tint each line by remaining durability", true));
    private final float[] ratios = new float[4];

    public ArmorDurabilityModule() {
        super("armor_durability", "Armor Durability", "Shows numeric durability of each armor piece.", Category.PVP, false, 0.80f, 0.55f);
    }

    @Override
    protected void buildLines(List<String> out, boolean preview) {
        LocalPlayer p = Compat.mc().player;
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack s = p == null ? ItemStack.EMPTY : p.getItemBySlot(SLOTS[i]);
            ratios[i] = -1f;
            if (s.isEmpty() || !s.isDamageableItem()) {
                if (preview && (p == null || !anyWorn(p))) {
                    ratios[i] = 0.35f + i * 0.2f;
                    out.add(NAMES[i] + " " + Math.round(ratios[i] * 100) + "%");
                }
                continue;
            }
            int max = s.getMaxDamage();
            int left = max - s.getDamageValue();
            ratios[i] = left / (float) Math.max(1, max);
            out.add(NAMES[i] + " " + left + "/" + max + " (" + Math.round(ratios[i] * 100) + "%)");
        }
    }

    private boolean anyWorn(LocalPlayer p) {
        for (EquipmentSlot slot : SLOTS) if (!p.getItemBySlot(slot).isEmpty()) return true;
        return false;
    }

    @Override
    protected void drawContent(Gfx g, int x, int y, boolean preview) {
        List<String> list = lines(preview);
        boolean shadow = GeneralConfig.get().hud.shadow;
        int line = 0;
        for (int i = 0; i < SLOTS.length && line < list.size(); i++) {
            if (ratios[i] < 0f) continue;
            int c = colored.on() ? Colors.ratioColor(ratios[i]) : color.argb();
            g.text(list.get(line++), x, y + (line - 1) * 10, c, shadow);
        }
    }
}
