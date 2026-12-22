package com.foxzeringc.client.mixin;

import com.foxzeringc.client.ui.screen.FoxzeringTitleScreen;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Since 26.2 setScreen lives on Gui: swap the vanilla title screen for ours. */
@Mixin(Gui.class)
public abstract class MinecraftMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen foxzering$replaceTitle(Screen screen) {
        return screen instanceof TitleScreen ? new FoxzeringTitleScreen() : screen;
    }
}
