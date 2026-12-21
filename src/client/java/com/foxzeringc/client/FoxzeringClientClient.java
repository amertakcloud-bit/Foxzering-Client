package com.foxzeringc.client;

import com.foxzeringc.FoxzeringClient;
import com.foxzeringc.client.config.ConfigManager;
import com.foxzeringc.client.gui.screens.FoxMainScreen;
import com.foxzeringc.client.hud.HudManager;
import com.foxzeringc.client.keybind.KeybindManager;
import com.foxzeringc.client.modules.ModuleManager;
import com.foxzeringc.client.modules.combat.CombatTracker;
import com.foxzeringc.client.modules.tools.PerformanceMonitor;
import com.foxzeringc.client.modules.visuals.CrosshairModule;
import com.foxzeringc.client.render.Gfx;
import com.foxzeringc.client.utils.ClickTracker;
import com.foxzeringc.client.utils.Compat;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.InteractionResult;

/**
 * Client entrypoint. Wires modules, keybinds, configuration, HUD rendering and events together.
 * No mixins are used: everything is built on Fabric API events and HUD layers.
 */
public class FoxzeringClientClient implements ClientModInitializer {
	private static final Gfx CROSSHAIR_GFX = new Gfx();

	@Override
	public void onInitializeClient() {
		ModuleManager.init();
		KeybindManager.register();
		ConfigManager.load();

		// HUD: all draggable elements and overlays are drawn right before the chat layer.
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, FoxzeringClient.id("hud"),
			(graphics, tickCounter) -> HudManager.renderFrame(graphics));

		// Crosshair: swap the vanilla layer only while the Crosshair module wants to draw.
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (graphics, tickCounter) -> {
			CrosshairModule crosshair = ModuleManager.crosshair();
			if (crosshair != null && crosshair.overridesVanilla()) {
				crosshair.draw(CROSSHAIR_GFX.begin(graphics));
			} else {
				original.extractRenderState(graphics, tickCounter);
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			KeybindManager.tick(mc);
			if (mc.player != null && mc.level != null) {
				CombatTracker.tick(mc);
				ModuleManager.tick(mc);
			}
			PerformanceMonitor.tick();
			ConfigManager.tick();
		});

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			CombatTracker.onAttack(player, entity);
			return InteractionResult.PASS;
		});

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			ModuleManager.onWorldLeave();
			CombatTracker.reset();
			ClickTracker.reset();
		});

		// Open the menu from the title screen and the pause menu too (in-game it is handled by the key mapping).
		ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof TitleScreen || screen instanceof PauseScreen) {
				ScreenKeyboardEvents.beforeKeyPress(screen).register((s, keyEvent) -> {
					if (KeybindManager.isOpenKey(keyEvent)) Compat.openScreen(new FoxMainScreen());
				});
			}
		});

		// Modules that touch vanilla options are activated once the game has fully started.
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> ModuleManager.syncAll());

		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
			ConfigManager.saveNow();
			ModuleManager.shutdown();
		});

		FoxzeringClient.LOGGER.info("FOXZERING CLIENT initialised");
	}
}
