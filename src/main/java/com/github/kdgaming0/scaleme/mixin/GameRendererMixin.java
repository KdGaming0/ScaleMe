package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=26.1 {
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
*///?}

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    //? if >=26.1 {
    @WrapWithCondition(
            method = "renderItemInHand",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V"
            )
    )
    private boolean scaleme$handBobbing(GameRenderer renderer, CameraRenderState cameraState, PoseStack poseStack) {
        return !ScaleMeConfig.customHandEnabled || ScaleMeConfig.handBobbing;
    }
    //?} else {
    /*@WrapWithCondition(
            method = "renderItemInHand",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lcom/mojang/blaze3d/vertex/PoseStack;F)V")
    )
    private boolean scaleme$handBobbing(GameRenderer renderer, PoseStack poseStack, float partialTicks) {
        return !ScaleMeConfig.customHandEnabled || ScaleMeConfig.handBobbing;
    }

    //? if >=1.21.2 {
    @ModifyExpressionValue(method = "getFov", at = @At(value = "CONSTANT", args = "floatValue=70.0F"))
    private float scaleme$handFov(float baseFov, @Local(argsOnly = true) boolean useFovSetting) {
        if (useFovSetting || !ScaleMeConfig.customHandEnabled) return baseFov;
        return ScaleMeConfig.handFov;
    }
    //?} else {
    /^@ModifyExpressionValue(method = "getFov", at = @At(value = "CONSTANT", args = "doubleValue=70.0"))
    private double scaleme$handFov(double baseFov, @Local(argsOnly = true) boolean useFovSetting) {
        if (useFovSetting || !ScaleMeConfig.customHandEnabled) return baseFov;
        return ScaleMeConfig.handFov;
    }
    ^///?}
    *///?}
}
