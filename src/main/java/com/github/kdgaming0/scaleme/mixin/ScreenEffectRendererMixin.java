package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.ScreenOverlays;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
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
//? if >=26.3 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
//?}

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

    //? if >=26.3 {
    @ModifyExpressionValue(method = "submit", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/renderer/state/level/PlayerRenderState;waterOverlay:Lnet/minecraft/client/renderer/state/level/PlayerRenderState$WaterOverlay;"))
    private PlayerRenderState.WaterOverlay scaleme$underwater(PlayerRenderState.WaterOverlay overlay) {
        if (overlay == null && ScreenOverlays.preview() == ScreenOverlays.Preview.UNDERWATER)
            overlay = new PlayerRenderState.WaterOverlay(ARGB.colorFromFloat(0.1F, 1.0F, 1.0F, 1.0F), 0.0F, 0.0F);
        if (overlay == null || ScaleMeConfig.underwaterOverlayOpacity == 100) return overlay;
        return new PlayerRenderState.WaterOverlay(ScreenOverlays.withOpacity(overlay.color(), ScreenOverlays.underwaterOpacity()),
                overlay.uOffset(), overlay.vOffset());
    }
    //?} else {
    /*//? if >=26.2 {
    @ModifyConstant(method = "submitWater", constant = @Constant(floatValue = 0.1F))
    //?} else
    //@ModifyConstant(method = "renderWater", constant = @Constant(floatValue = 0.1F))
    private static float scaleme$underwater(float alpha) {
        return alpha * ScreenOverlays.underwaterOpacity();
    }
    *///?}

    //? if >=26.2 <26.3 {
    /*@ModifyExpressionValue(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean scaleme$previewUnderwater(boolean inWater) {
        return inWater || ScreenOverlays.preview() == ScreenOverlays.Preview.UNDERWATER;
    }
    *///?} elif >=26.1 <26.2 {
    /*@ModifyExpressionValue(method = "renderScreenEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean scaleme$previewUnderwater(boolean inWater) {
        return inWater || ScreenOverlays.preview() == ScreenOverlays.Preview.UNDERWATER;
    }
    *///?}

    //? if >=26.3 {
    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
    private void scaleme$totemHidden(PlayerRenderState state, PoseStack poseStack, float partialTick,
                                     SubmitNodeCollector collector, CallbackInfo ci) {
        if (state.itemActivation != null && ScreenOverlays.totemHidden(state.itemActivation.ticks, partialTick)) ci.cancel();
    }
    //?} elif >=1.21.10 {
    /*@Shadow
    private int itemActivationTicks;

    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
    private void scaleme$totemHidden(CallbackInfo ci, @Local(argsOnly = true) float partialTick) {
        if (itemActivationTicks > 0 && ScreenOverlays.totemHidden(itemActivationTicks, partialTick)) ci.cancel();
    }

    @ModifyConstant(method = "displayItemActivation", constant = @Constant(intValue = 40))
    private int scaleme$totemStart(int ticks) {
        return ScreenOverlays.totemTicks();
    }
    *///?}

    //? if >=1.21.10 {
    @ModifyConstant(method = "renderItemActivationAnimation", constant = @Constant(intValue = 40))
    private int scaleme$totemTicks(int ticks) {
        return ScreenOverlays.totemTicks();
    }

    @ModifyConstant(method = "renderItemActivationAnimation", constant = @Constant(floatValue = 40.0F))
    private float scaleme$totemLength(float length) {
        return ScreenOverlays.totemTicks();
    }

    // Vanilla scales it to 0.8 right after this move.
    @WrapOperation(method = "renderItemActivationAnimation", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0))
    private void scaleme$totemHeight(PoseStack poseStack, float x, float y, float z, Operation<Void> original) {
        original.call(poseStack, x, y + ScreenOverlays.totemHeight(z, 0.8F), z);
    }

    @WrapOperation(method = "renderItemActivationAnimation", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", ordinal = 0))
    private void scaleme$totemSize(PoseStack poseStack, float x, float y, float z, Operation<Void> original) {
        float size = ScreenOverlays.totemSize();
        original.call(poseStack, x * size, y * size, z * size);
    }
    //?}

    @Unique
    private static boolean scaleme$firePreviewed() {
        return ScreenOverlays.preview() == ScreenOverlays.Preview.FIRE;
    }
}
