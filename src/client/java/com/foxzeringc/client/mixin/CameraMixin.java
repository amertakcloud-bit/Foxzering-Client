package com.foxzeringc.client.mixin;

import com.foxzeringc.client.module.qol.ZoomModule;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public final class CameraMixin {

    @Inject(method = "calculateFov(F)F", at = @At("RETURN"), cancellable = true)
    private void foxzering$onCalculateFov(float partialTick, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(ZoomModule.applyZoomFov(cir.getReturnValue()));
    }
}
