package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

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
}