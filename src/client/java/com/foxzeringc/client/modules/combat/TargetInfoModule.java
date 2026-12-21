package com.foxzeringc.client.modules.combat;

import com.foxzeringc.client.config.GeneralConfig;
import com.foxzeringc.client.hud.HudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.setting.BoolSetting;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.TextUtil;
import net.minecraft.world.entity.LivingEntity;

/** Target HUD: name, health bar and armor value of the entity you last attacked. */
public final class TargetInfoModule extends HudModule {
    private static final int W = 112;

    private final BoolSetting armor = add(new BoolSetting("armor", "Armor value", "Show the target's armor points", true));

    public TargetInfoModule() {
        super("target_info", "Target Information", "Shows health and name of your current target.", Category.COMBAT, true, 0.42f, 0.62f);
    }

    @Override
    protected int contentWidth(Gfx g, boolean preview) {
        return W;
    }

    @Override
    protected int contentHeight(boolean preview) {
        return armor.on() ? 30 : 21;
    }

    @Override
    public void renderHud(Gfx g, boolean preview, int guiW, int guiH, float alpha) {
        if (!preview && CombatTracker.target == null) return;
        super.renderHud(g, preview, guiW, guiH, alpha);
    }

    @Override
    protected void drawContent(Gfx g, int x, int y, boolean preview) {
        LivingEntity t = CombatTracker.target;
        String name = t == null ? "Target Player" : t.getName().getString();
        float hp = t == null ? 14f : t.getHealth();
        float max = t == null ? 20f : Math.max(1f, t.getMaxHealth());
        float ratio = Math.max(0f, Math.min(1f, hp / max));
        boolean shadow = GeneralConfig.get().hud.shadow;
        g.text(TextUtil.clip(name, 18), x, y, color.argb(), shadow);
        g.textRight(TextUtil.fmt(hp, 1), x + W, y, Colors.ratioColor(ratio));
        g.roundRect(x, y + 11, W, 6, 2, 0xFF050505);
        int fill = Math.round((W - 2) * ratio);
        if (fill > 0) g.roundRect(x + 1, y + 12, fill, 4, 1, Colors.lerp(Theme.accentDark(), Theme.accent(), ratio));
        if (armor.on()) {
            int a = t == null ? 12 : t.getArmorValue();
            g.text("Armor: " + a, x, y + 20, Colors.TEXT_DIM, shadow);
        }
    }
}
