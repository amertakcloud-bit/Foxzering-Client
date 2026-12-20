package com.foxzeringc.client.gui;

import com.foxzeringc.client.module.ClientModule;
import com.foxzeringc.client.module.ModuleManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;

public final class FoxzeringScreen extends Screen {
    private static final int BG = 0xF0080808;
    private static final int PANEL = 0xFF121212;
    private static final int PANEL_ALT = 0xFF191919;
    private static final int RED = 0xFFE50914;
    private static final String[] TABS = {"Home", "HUD", "PvP", "Combat", "Visuals", "Movement", "Tools", "Settings", "About"};
    private String selected = "Home";
    private int scroll;

    public FoxzeringScreen() { super(Component.literal("FOXZERING CLIENT")); }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int w = width, h = height;
        g.fill(0, 0, w, h, BG);
        int left = Math.max(12, (w - 720) / 2);
        int top = Math.max(12, (h - 440) / 2);
        int panelW = Math.min(720, w - 24), panelH = Math.min(440, h - 24);
        g.fill(left, top, left + panelW, top + panelH, PANEL);
        g.fill(left, top, left + 190, top + panelH, 0xFF0D0D0D);
        g.fill(left, top, left + 190, top + 3, RED);
        g.drawString(font, Component.literal("FOXZERING"), left + 18, top + 18, RED, false);
        g.drawString(font, Component.literal("CLIENT  /  26.3"), left + 18, top + 32, 0xFF888888, false);
        int navY = top + 65;
        for (String tab : TABS) {
            boolean active = selected.equals(tab);
            if (active) g.fill(left + 10, navY - 5, left + 180, navY + 17, 0xFF251012);
            g.fill(left + 10, navY - 5, left + 13, navY + 17, active ? RED : 0xFF222222);
            g.drawString(font, Component.literal(tab), left + 24, navY + 1, active ? 0xFFFFFFFF : 0xFF999999, false);
            navY += 31;
        }
        int contentX = left + 212;
        g.drawString(font, Component.literal(selected.toUpperCase()), contentX, top + 20, 0xFFFFFFFF, false);
        g.drawString(font, Component.literal("A clean, lightweight client-side toolkit."), contentX, top + 36, 0xFF888888, false);
        if (selected.equals("Home")) renderHome(g, contentX, top + 75, panelW, panelH);
        else if (List.of("HUD", "PvP", "Combat", "Visuals", "Movement").contains(selected)) renderModules(g, contentX, top + 68, panelW, panelH);
        else renderInfo(g, contentX, top + 78);
        g.drawString(font, Component.literal("RIGHT SHIFT  •  CLOSE MENU"), left + 18, top + panelH - 22, 0xFF666666, false);
        super.render(g, mouseX, mouseY, delta);
    }

    private void renderHome(GuiGraphics g, int x, int y, int panelW, int panelH) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        int fps = mc.getFps();
        String server = mc.getCurrentServer() == null ? "Singleplayer / Offline" : mc.getCurrentServer().ip;
        drawCard(g, x, y, 140, 62, "FPS", Integer.toString(fps));
        drawCard(g, x + 152, y, 190, 62, "SERVER", server.length() > 22 ? server.substring(0, 22) + "…" : server);
        drawCard(g, x, y + 78, 342, 82, "CLIENT", "FOXZERING CLIENT  •  Minecraft 26.3\nFabric Edition");
        g.drawString(font, Component.literal("ACTIVE MODULES"), x, y + 180, 0xFFAAAAAA, false);
        int yy = y + 198;
        for (ClientModule module : ModuleManager.all()) if (module.enabled()) {
            g.fill(x, yy - 3, x + 8, yy + 5, RED);
            g.drawString(font, Component.literal(module.name()), x + 15, yy - 2, 0xFFDDDDDD, false);
            yy += 17;
        }
        if (yy == y + 198) g.drawString(font, Component.literal("No modules enabled"), x, yy, 0xFF777777, false);
    }

    private void drawCard(GuiGraphics g, int x, int y, int w, int h, String label, String value) {
        g.fill(x, y, x + w, y + h, PANEL_ALT);
        g.drawString(font, Component.literal(label), x + 10, y + 9, 0xFF888888, false);
        g.drawString(font, Component.literal(value), x + 10, y + 30, 0xFFFFFFFF, false);
    }

    private void renderModules(GuiGraphics g, int x, int y, int panelW, int panelH) {
        List<ClientModule> modules = ModuleManager.byCategory(selected);
        if (modules.isEmpty()) {
            g.drawString(font, Component.literal("No modules in this category yet."), x, y, 0xFF888888, false);
            return;
        }
        int maxRows = Math.max(1, (panelH - 100) / 54);
        int start = Math.min(scroll, Math.max(0, modules.size() - maxRows));
        int row = 0;
        for (int i = start; i < modules.size() && row < maxRows; i++, row++) {
            ClientModule m = modules.get(i);
            int yy = y + row * 54;
            g.fill(x, yy, x + Math.min(470, panelW - 230), yy + 46, PANEL_ALT);
            g.drawString(font, Component.literal(m.name()), x + 12, yy + 9, 0xFFFFFFFF, false);
            g.drawString(font, Component.literal(m.description()), x + 12, yy + 25, 0xFF888888, false);
            int bx = x + Math.min(385, panelW - 300);
            g.fill(bx, yy + 11, bx + 70, yy + 34, m.enabled() ? 0xFF4A1014 : 0xFF292929);
            g.drawString(font, Component.literal(m.enabled() ? "ON" : "OFF"), bx + 25, yy + 18, m.enabled() ? RED : 0xFFAAAAAA, false);
        }
    }

    private void renderInfo(GuiGraphics g, int x, int y) {
        String[] lines = switch (selected) {
            case "Tools" -> new String[]{"HUD editor and advanced tools will be added in the next development pass.", "Configuration is saved in .minecraft/config/foxzering/client.properties."};
            case "Settings" -> new String[]{"Theme: Black / Red", "Menu key: Right Shift", "Configuration: Auto-save enabled"};
            default -> new String[]{"FOXZERING CLIENT", "Fabric client-side project", "Built for Minecraft 26.3"};
        };
        int yy = y;
        for (String line : lines) { g.drawString(font, Component.literal(line), x, yy, 0xFFBBBBBB, false); yy += 20; }
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int left = Math.max(12, (width - 720) / 2);
        int top = Math.max(12, (height - 440) / 2);
        int navY = top + 65;
        for (String tab : TABS) {
            if (mouseX >= left + 8 && mouseX <= left + 188 && mouseY >= navY - 7 && mouseY <= navY + 19) {
                selected = tab; scroll = 0; return true;
            }
            navY += 31;
        }
        if (List.of("HUD", "PvP", "Combat", "Visuals", "Movement").contains(selected)) {
            int x = left + 212, y = top + 68;
            List<ClientModule> modules = ModuleManager.byCategory(selected);
            int maxRows = Math.max(1, (Math.min(440, height - 24) - 100) / 54);
            int start = Math.min(scroll, Math.max(0, modules.size() - maxRows));
            int row = 0;
            for (int i = start; i < modules.size() && row < maxRows; i++, row++) {
                int yy = y + row * 54;
                int bx = x + Math.min(385, Math.min(720, width - 24) - 300);
                if (mouseX >= bx && mouseX <= bx + 75 && mouseY >= yy + 7 && mouseY <= yy + 39) {
                    ClientModule module = modules.get(i);
                    ModuleManager.setEnabled(module, !module.enabled());
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (List.of("HUD", "PvP", "Combat", "Visuals", "Movement").contains(selected)) scroll = Math.max(0, scroll - (int)Math.signum(verticalAmount));
        return true;
    }
}
