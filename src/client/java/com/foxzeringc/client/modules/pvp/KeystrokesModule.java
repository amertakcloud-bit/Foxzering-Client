package com.foxzeringc.client.modules.pvp;

import com.foxzeringc.client.hud.HudModule;
import com.foxzeringc.client.modules.Category;
import com.foxzeringc.client.modules.setting.BoolSetting;
import com.foxzeringc.client.render.Colors;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.render.Theme;
import com.foxzeringc.client.utils.ClickTracker;
import com.foxzeringc.client.utils.Compat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

/** WASD, space bar and mouse buttons overlay with smooth press animation. */
public final class KeystrokesModule extends HudModule {
    private static final int KEY = 18;
    private static final int MOUSE_H = 26;
    private static final int GAP = 2;

    private final BoolSetting space = add(new BoolSetting("space", "Space bar", "Show the jump key", true));
    private final BoolSetting mouse = add(new BoolSetting("mouse", "Mouse buttons", "Show LMB/RMB with CPS", true));
    private final float[] anim = new float[8];
    private long lastFrame;

    public KeystrokesModule() {
        super("keystrokes", "Keystrokes", "Shows pressed movement keys and mouse buttons.", Category.PVP, true, 0.01f, 0.55f);
    }

    @Override
    protected boolean defaultBackground() {
        return false;
    }

    @Override
    protected int contentWidth(Gfx g, boolean preview) {
        return KEY * 3 + GAP * 2;
    }

    @Override
    protected int contentHeight(boolean preview) {
        int h = KEY * 2 + GAP;
        if (space.on()) h += GAP + 10;
        if (mouse.on()) h += GAP + MOUSE_H;
        return h;
    }

    private void keyBox(Gfx g, int i, int x, int y, int w, int h, String label, boolean down, String sub) {
        float target = down ? 1f : 0f;
        anim[i] += (target - anim[i]) * 0.35f;
        int bg = Colors.lerp(0xC0121212, Colors.alpha(Theme.accent(), 0xE0), anim[i]);
        g.roundRect(x, y, w, h, 3, bg);
        g.roundOutline(x, y, w, h, 3, Colors.lerp(Colors.alpha(Theme.accentDark(), 150), 0xFFFFFFFF, anim[i] * 0.6f));
        int tc = Colors.lerp(textColor(), 0xFFFFFFFF, anim[i]);
        if (sub == null) {
            g.textCentered(label, x + w / 2, y + (h - 9) / 2, tc);
        } else {
            g.textCentered(label, x + w / 2, y + 3, tc);
            g.textCentered(sub, x + w / 2, y + 14, Colors.alpha(tc, 200));
        }
    }

    @Override
    protected void drawContent(Gfx g, int x, int y, boolean preview) {
        Minecraft mc = Compat.mc();
        Options o = mc.options;
        boolean live = mc.gui.screen() == null;
        int cx = x + KEY + GAP;
        keyBox(g, 0, cx, y, KEY, KEY, "W", live && o.keyUp.isDown(), null);
        int row2 = y + KEY + GAP;
        keyBox(g, 1, x, row2, KEY, KEY, "A", live && o.keyLeft.isDown(), null);
        keyBox(g, 2, cx, row2, KEY, KEY, "S", live && o.keyDown.isDown(), null);
        keyBox(g, 3, cx + KEY + GAP, row2, KEY, KEY, "D", live && o.keyRight.isDown(), null);
        int ny = row2 + KEY + GAP;
        if (space.on()) {
            keyBox(g, 4, x, ny, KEY * 3 + GAP * 2, 10, "", live && o.keyJump.isDown(), null);
            g.fill(x + KEY, ny + 4, KEY + GAP * 2, 1, Colors.lerp(textColor(), 0xFFFFFFFF, anim[4]));
            ny += 10 + GAP;
        }
        if (mouse.on()) {
            int w = (KEY * 3 + GAP * 2 - GAP) / 2;
            keyBox(g, 5, x, ny, w, MOUSE_H, "LMB", live && o.keyAttack.isDown(), ClickTracker.left() + " CPS");
            keyBox(g, 6, x + w + GAP, ny, w, MOUSE_H, "RMB", live && o.keyUse.isDown(), ClickTracker.right() + " CPS");
        }
    }
}
