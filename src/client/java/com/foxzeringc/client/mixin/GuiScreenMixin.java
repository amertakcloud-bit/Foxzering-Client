package com.foxzeringc.client.mixin;

import com.foxzeringc.client.ui.screen.FoxzeringTitleScreen;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiScreenMixin {

    @Shadow
    public abstract void setScreen(@Nullable Screen screen);

    @Inject(method = "setScreen(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("HEAD"), cancellable = true)
    private void foxzering$onSetScreen(@Nullable Screen screen, CallbackInfo ci) {
        if (screen instanceof TitleScreen && !(screen instanceof FoxzeringTitleScreen)) {
            this.setScreen(new FoxzeringTitleScreen());
            ci.cancel();
        }
    }
}
