package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.util.LookedAt;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @WrapOperation(
            method = "handleKeybinds()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;cycle()Lnet/minecraft/client/CameraType;")
    )
    private CameraType scaleme$skipPerspective(CameraType current, Operation<CameraType> original) {
        CameraType next = original.call(current);

        CameraType skipped = switch (ScaleMeConfig.perspectiveCycle) {
            case VANILLA -> null;
            case SKIP_FRONT -> CameraType.THIRD_PERSON_FRONT;
            case SKIP_BACK -> CameraType.THIRD_PERSON_BACK;
        };

        CameraType shown = next == skipped ? original.call(next) : next;
        if (shown.isFirstPerson()) ThirdPersonCamera.resetZoom();
        return shown;
    }

    //? if >=1.21.10 {
    @Inject(method = "tick()V", at = @At("TAIL"))
    private void scaleme$rememberLookedAt(CallbackInfo ci) {
        LookedAt.tick((Minecraft) (Object) this);
    }
    //?}
}
