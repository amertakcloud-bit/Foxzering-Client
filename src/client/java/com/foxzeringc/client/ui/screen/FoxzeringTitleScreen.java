package com.foxzeringc.client.ui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.foxzeringc.client.ui.render.FontManager;
import com.foxzeringc.client.ui.render.UiRenderer;
import com.foxzeringc.client.ui.theme.Theme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Bento layout: white frame, icon rail and rounded dark cards. */
public class FoxzeringTitleScreen extends Screen {
    private record Tile(float x, float y, float w, float h, String icon, String label, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private final List<Tile> tiles = new ArrayList<>();

    public FoxzeringTitleScreen() {
        super(Component.literal("Foxzering Client"));
    }

    private void layout() {
        tiles.clear();
        float s = factor();
        float fw = 520, fh = 340;
        float x = (width * s - fw) / 2, y = (height * s - fh) / 2;
        // rail
        tiles.add(new Tile(x + 8, y + 56, 40, 40, "settings", "", () -> minecraft.gui.setScreen(new FoxzeringSettingsScreen())));
        tiles.add(new Tile(x + 8, y + 104, 40, 40, "hud", "", () -> minecraft.gui.setScreen(new HudEditorScreen())));
        tiles.add(new Tile(x + 8, y + 152, 40, 40, "image", "", () -> minecraft.gui.setScreen(new ScreenshotManagerScreen(this))));
        tiles.add(new Tile(x + 8, y + 284, 40, 40, "power", "", () -> minecraft.stop()));
        // cards
        tiles.add(new Tile(x + 56, y + 8, 312, 200, "play", "Singleplayer", () -> minecraft.gui.setScreen(new SelectWorldScreen(this))));
        tiles.add(new Tile(x + 376, y + 8, 136, 200, "users", "Multiplayer", () -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this))));
        tiles.add(new Tile(x + 56, y + 216, 152, 116, "grid", "Modules", () -> minecraft.gui.setScreen(new FoxzeringSettingsScreen())));
        tiles.add(new Tile(x + 216, y + 216, 152, 116, "settings", "Options", () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options))));
        tiles.add(new Tile(x + 376, y + 216, 136, 116, "image", "Screenshots", () -> minecraft.gui.setScreen(new ScreenshotManagerScreen(this))));
    }

    /** Logical units per GUI unit, so the frame always fits the window. */
    private float factor() {
        return Math.max(1.0f, Math.max(540f / width, 360f / height));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        layout();
        float s = factor();
        Theme.ThemePreset theme = Theme.getActive();
        UiRenderer ui = UiRenderer.getInstance();
        graphics.fill(0, 0, width, height, 0xFF121212);
        ui.beginFrame(graphics, Math.round(width * s), Math.round(height * s), (float) minecraft.getWindow().getGuiScale() / s);
        try {
            float x = (width * s - 520) / 2, y = (height * s - 340) / 2;
            ui.drawRoundedRect(x, y, 520, 340, 18, 0xFFFFFFFF);
            ui.drawRoundedRect(x + 8, y + 8, 40, 324, 12, theme.surface());
            ui.drawIcon("logo", x + 14, y + 16, 28, 0xFFFFFFFF);
            for (Tile t : tiles) {
                boolean hover = t.contains(mouseX * s, mouseY * s);
                if (t.label().isEmpty()) {
                    if (hover) ui.drawRoundedRect(t.x() + 4, t.y() + 4, 32, 32, 9, theme.surfaceElevated());
                    ui.drawIcon(t.icon(), t.x() + 10, t.y() + 10, 20, theme.textPrimary());
                } else {
                    ui.drawRoundedRect(t.x(), t.y(), t.w(), t.h(), 14, hover ? theme.surfaceElevated() : theme.surface());
                    ui.drawIcon(t.icon(), t.x() + 14, t.y() + 14, 24, theme.textPrimary());
                    ui.drawRoundedRect(t.x() + 10, t.y() + t.h() - 34, t.w() - 20, 24, 12, theme.accent());
                    ui.drawText(FontManager.INTER_SEMIBOLD, 12, t.x() + t.w() / 2, t.y() + t.h() - 22, t.label(),
                            theme.canvas(), UiRenderer.ALIGN_CENTER | UiRenderer.ALIGN_MIDDLE);
                }
            }
        } finally {
            ui.endFrame();
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        layout();
        float s = factor();
        for (Tile t : tiles) {
            if (event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT && t.contains(event.x() * s, event.y() * s)) {
                t.action().run();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
