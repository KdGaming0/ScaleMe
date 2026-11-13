package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.ScreenOverlays;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.1
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
//? if >=26.2
import net.minecraft.util.ARGB;

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    //? if >=26.2 {
    private static final String FIRE = "submitFire";
    //?} else
    //private static final String FIRE = "renderFire";

    @Inject(method = FIRE, at = @At("HEAD"))
    private static void scaleme$lowerFire(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
        poseStack.pushPose();
        poseStack.translate(0.0F, -ScreenOverlays.fireLower(), 0.0F);
    }

    @Inject(method = FIRE, at = @At("RETURN"))
    private static void scaleme$endLowerFire(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
        poseStack.popPose();
    }

    //? if >=26.2 {
    @ModifyConstant(method = "buildFireQuad", constant = @Constant(intValue = 0xE5FFFFFF))
    private static int scaleme$fireOpacity(int color) {
        return ARGB.multiplyAlpha(color, ScreenOverlays.fireOpacity());
    }
    //?} else {
    /*@ModifyConstant(method = "renderFire", constant = @Constant(floatValue = 0.9F))
    private static float scaleme$fireOpacity(float alpha) {
        return alpha * ScreenOverlays.fireOpacity();
    }
    *///?}

    //? if >=26.3 {
    @ModifyExpressionValue(method = "submit", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/renderer/state/level/PlayerRenderState;isOnFire:Z"))
    private boolean scaleme$previewFire(boolean onFire) {
        return onFire || scaleme$firePreviewed();
    }
    //?} elif >=26.2 {
    /*@ModifyExpressionValue(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isOnFire()Z"))
    private boolean scaleme$previewFire(boolean onFire) {
        return onFire || scaleme$firePreviewed();
    }
    *///?} elif >=26.1 {
    /*@ModifyExpressionValue(method = "renderScreenEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isOnFire()Z"))
    private boolean scaleme$previewFire(boolean onFire) {
        return onFire || scaleme$firePreviewed();
    }
    *///?}

    @Unique
    private static boolean scaleme$firePreviewed() {
        return ScreenOverlays.preview() == ScreenOverlays.Preview.FIRE;
    }
}
