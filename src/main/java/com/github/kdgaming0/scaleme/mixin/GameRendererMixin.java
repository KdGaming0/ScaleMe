package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.util.PreviewViewport;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}
//? if >=26.1 {
import net.minecraft.client.renderer.Projection;
//?} elif >=1.21.10 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.CachedPerspectiveProjectionMatrixBuffer;
import org.joml.Matrix4f;
*///?}
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
*///?}

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    // The settings menu's preview viewport. 26.1 builds every perspective in Projection (ProjectionMixin); before,
    // the world's is built here and the hands' in CachedPerspectiveProjectionMatrixBufferMixin.
    //? if >=26.1 {
    @Shadow
    @Final
    private Projection hudProjection;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void scaleme$rememberHandProjection(CallbackInfo ci) {
        PreviewViewport.setHandProjection(hudProjection);
    }
    //?} elif >=1.21.10 {
    /*@Shadow
    @Final
    private CachedPerspectiveProjectionMatrixBuffer hud3dProjectionMatrixBuffer;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void scaleme$rememberHandProjection(CallbackInfo ci) {
        PreviewViewport.setHandProjection(hud3dProjectionMatrixBuffer);
    }

    @WrapOperation(
            method = "getProjectionMatrix(F)Lorg/joml/Matrix4f;",
            at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4f;perspective(FFFF)Lorg/joml/Matrix4f;")
    )
    private Matrix4f scaleme$fitViewToPreview(Matrix4f matrix, float fovy, float aspect, float zNear, float zFar, Operation<Matrix4f> original) {
        if (!PreviewViewport.active()) return original.call(matrix, fovy, aspect, zNear, zFar);
        return PreviewViewport.fitView(original.call(matrix, fovy, aspect * PreviewViewport.widthFraction(), zNear, zFar));
    }
    *///?}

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
