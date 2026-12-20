package com.foxzeringc.client;

import com.foxzeringc.client.config.ClientConfig;
import com.foxzeringc.client.gui.FoxzeringScreen;
import com.foxzeringc.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class FoxzeringClientClient implements ClientModInitializer {
    private static KeyMapping openMenuKey;
    private static int tickCounter;

    @Override
    public void onInitializeClient() {
        ClientConfig.load();
        ModuleManager.registerDefaults();
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.foxzering-client.open_menu",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.foxzering-client"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new FoxzeringScreen());
                else if (client.screen instanceof FoxzeringScreen) client.setScreen(null);
            }
            ModuleManager.tick(client);
            if (++tickCounter >= 20) {
                tickCounter = 0;
                ClientConfig.save();
            }
        });

        HudRenderCallback.EVENT.register((graphics, tickDelta) -> {
            Minecraft client = Minecraft.getInstance();
            if (client.player == null || client.options.hideGui) return;
            int y = 8;
            if (ModuleManager.isEnabled("fps_hud")) {
                graphics.drawString(client.font, Component.literal("FPS " + client.getFps()), 8, y, 0xFFE50914, true);
                y += 11;
            }
            if (ModuleManager.isEnabled("coordinates")) {
                var p = client.player;
                String coords = String.format("XYZ %.1f / %.1f / %.1f", p.getX(), p.getY(), p.getZ());
                graphics.drawString(client.font, Component.literal(coords), 8, y, 0xFFFFFFFF, true);
                y += 11;
            }
            if (ModuleManager.isEnabled("direction")) {
                graphics.drawString(client.font, Component.literal("Facing " + client.player.getDirection().getName().toUpperCase()), 8, y, 0xFFFFFFFF, true);
            }
        });
    }
}
