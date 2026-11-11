package com.github.kdgaming0.scaleme.mixin;

// Camera.calculateHudFov exists since 26.1. Older versions set the hand FOV in GameRendererMixin.
//? if >=26.1 {

import com.github.kdgaming0.scaleme.util.HandAnimations;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @ModifyArg(
            method = "calculateHudFov(F)F",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;modifyFovBasedOnDeathOrFluid(FF)F"),
            index = 1
    )
    private float scaleme$handFov(float baseFov) {
        return HandAnimations.handFov(baseFov);
    }
}
//?}
