package com.foxzeringc.client.modules.pvp;

import com.foxzeringc.client.hud.HudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.setting.BoolSetting;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.Compat;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Shows worn armor (and optionally the held item) as item icons with a durability bar. */
public final class ArmorStatusModule extends HudModule {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final int ROW = 18;

    private final BoolSetting bar = add(new BoolSetting("bar", "Durability bar", "Draw a bar under each item", true));
    private final BoolSetting percent = add(new BoolSetting("percent", "Percentage", "Show durability in percent", true));
    private final BoolSetting hand = add(new BoolSetting("hand", "Held item", "Also show the main-hand item", false));

    public ArmorStatusModule() {
        super("armor_status", "Armor Status", "Shows your armor pieces with durability.", Category.PVP, true, 0.93f, 0.40f);
    }

    private ItemStack[] stacks() {
        LocalPlayer p = Compat.mc().player;
        ItemStack[] out = new ItemStack[hand.on() ? 5 : 4];
        for (int i = 0; i < SLOTS.length; i++) out[i] = p == null ? ItemStack.EMPTY : p.getItemBySlot(SLOTS[i]);
        if (hand.on()) out[4] = p == null ? ItemStack.EMPTY : p.getMainHandItem();
        return out;
    }

    @Override
    protected int contentWidth(Gfx g, boolean preview) {
        return 16 + (percent.on() ? 4 + g.width("100%") : 0);
    }

    @Override
    protected int contentHeight(boolean preview) {
        return (hand.on() ? 5 : 4) * ROW - 2;
    }

    @Override
    protected void drawContent(Gfx g, int x, int y, boolean preview) {
        ItemStack[] stacks = stacks();
        boolean any = false;
        for (ItemStack s : stacks) any |= !s.isEmpty();
        for (int i = 0; i < stacks.length; i++) {
            int ry = y + i * ROW;
            ItemStack s = stacks[i];
            if (s.isEmpty()) {
                if (preview && !any) g.roundOutline(x, ry, 16, 16, 3, Colors.alpha(Theme.accentDark(), 160));
                continue;
            }
            g.item(s, x, ry);
            float ratio = 1f;
            if (s.isDamageableItem() && s.getMaxDamage() > 0) {
                ratio = 1f - s.getDamageValue() / (float) s.getMaxDamage();
                int c = Colors.ratioColor(ratio);
                if (bar.on()) {
                    g.fill(x, ry + 15, 16, 1, 0xFF000000);
                    g.fill(x, ry + 15, Math.max(1, Math.round(16 * ratio)), 1, c);
                }
                if (percent.on()) g.text(Math.round(ratio * 100) + "%", x + 20, ry + 4, color.argb(), true);
            }
        }
    }
}
