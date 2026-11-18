package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.HandAnimations;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import com.github.kdgaming0.scaleme.preview.PreviewViewport;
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
//? if <1.21.10 {
/*import com.github.kdgaming0.scaleme.util.ScreenOverlays;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Shadow;
import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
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

    @CompatHook(MenuPreview.VIEW_HOOK)
    @Inject(require = 0, method = "<init>", at = @At("TAIL"))
    private void scaleme$rememberHandProjection(CallbackInfo ci) {
        PreviewViewport.setHandProjection(hudProjection);
    }
    //?} elif >=1.21.10 {
    /*@Shadow
    @Final
    private CachedPerspectiveProjectionMatrixBuffer hud3dProjectionMatrixBuffer;

    @CompatHook(MenuPreview.VIEW_HOOK)
    @Inject(require = 0, method = "<init>", at = @At("TAIL"))
    private void scaleme$rememberHandProjection(CallbackInfo ci) {
        PreviewViewport.setHandProjection(hud3dProjectionMatrixBuffer);
    }

    @CompatHook(MenuPreview.VIEW_HOOK)
    @WrapOperation(require = 0,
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
        return HandAnimations.handBobbing();
    }
    //?} else {
    /*@WrapWithCondition(
            method = "renderItemInHand",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lcom/mojang/blaze3d/vertex/PoseStack;F)V")
    )
    private boolean scaleme$handBobbing(GameRenderer renderer, PoseStack poseStack, float partialTicks) {
        return HandAnimations.handBobbing();
    }

    //? if >=1.21.2 {
    @ModifyExpressionValue(method = "getFov", at = @At(value = "CONSTANT", args = "floatValue=70.0F"))
    private float scaleme$handFov(float baseFov, @Local(argsOnly = true) boolean useFovSetting) {
        if (useFovSetting) return baseFov;
        return HandAnimations.handFov(baseFov);
    }
    //?} else {
    /^@ModifyExpressionValue(method = "getFov", at = @At(value = "CONSTANT", args = "doubleValue=70.0"))
    private double scaleme$handFov(double baseFov, @Local(argsOnly = true) boolean useFovSetting) {
        if (useFovSetting) return baseFov;
        return HandAnimations.handFov((float) baseFov);
    }
    ^///?}
    *///?}

    //? if <1.21.10 {
    /*@Shadow
    private int itemActivationTicks;

    @CompatHook(HookFeatures.TOTEM_ANIMATION)
    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true, require = 0)
    private void scaleme$totemHidden(CallbackInfo ci, @Local(argsOnly = true) float partialTick) {
        if (itemActivationTicks > 0 && ScreenOverlays.totemHidden(itemActivationTicks, partialTick)) ci.cancel();
    }

    @CompatHook(HookFeatures.TOTEM_ANIMATION)
    @ModifyExpressionValue(method = "displayItemActivation", at = @At(value = "CONSTANT", args = "intValue=40"), require = 0)
    private int scaleme$totemStart(int ticks) {
        return ScreenOverlays.totemTicks();
    }

    @CompatHook(HookFeatures.TOTEM_ANIMATION)
    @ModifyExpressionValue(method = "renderItemActivationAnimation", at = @At(value = "CONSTANT", args = "intValue=40"), require = 0)
    private int scaleme$totemTicks(int ticks) {
        return ScreenOverlays.totemTicks();
    }

    @CompatHook(HookFeatures.TOTEM_ANIMATION)
    @ModifyExpressionValue(method = "renderItemActivationAnimation", at = @At(value = "CONSTANT", args = "floatValue=40.0F"), require = 0)
    private float scaleme$totemLength(float length) {
        return ScreenOverlays.totemTicks();
    }

    // Vanilla scales it to at most 225 pixels right after this move. GUI y grows downwards.
    @CompatHook(HookFeatures.TOTEM_ANIMATION)
    @WrapOperation(method = "renderItemActivationAnimation", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0), require = 0)
    private void scaleme$totemHeight(PoseStack poseStack, float x, float y, float z, Operation<Void> original) {
        float screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        original.call(poseStack, x, y - ScreenOverlays.totemHeightOnGui(screenHeight, 225.0F), z);
    }

    @CompatHook(HookFeatures.TOTEM_ANIMATION)
    @WrapOperation(method = "renderItemActivationAnimation", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", ordinal = 0), require = 0)
    private void scaleme$totemSize(PoseStack poseStack, float x, float y, float z, Operation<Void> original) {
        float size = ScreenOverlays.totemSize();
        original.call(poseStack, x * size, y * size, z * size);
    }
    *///?}
}
