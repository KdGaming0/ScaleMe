package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import com.github.kdgaming0.scaleme.util.ScreenOverlays;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Shadow;

//? if >=26.2
import net.minecraft.util.ARGB;
//? if >=26.3
import net.minecraft.client.renderer.state.level.PlayerRenderState;
//? if >=26.2 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
//?} elif >=1.21.10 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
*///?} else
//import net.minecraft.client.Minecraft;

// The fire overlay's method: submitFire from 26.2, renderFire(PoseStack, MultiBufferSource, sprite) from 1.21.10,
// renderFire(Minecraft, PoseStack) before.

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    //? if >=26.2 {
    @CompatHook(HookFeatures.FIRE_OVERLAY_HEIGHT)
    @WrapMethod(method = "submitFire", require = 0)
    private static void scaleme$lowerFire(PoseStack poseStack, SubmitNodeCollector collector, TextureAtlasSprite sprite,
                                          Operation<Void> original) {
        scaleme$lowered(poseStack, () -> original.call(poseStack, collector, sprite));
    }
    //?} elif >=1.21.10 {
    /*@CompatHook(HookFeatures.FIRE_OVERLAY_HEIGHT)
    @WrapMethod(method = "renderFire", require = 0)
    private static void scaleme$lowerFire(PoseStack poseStack, MultiBufferSource buffers, TextureAtlasSprite sprite,
                                          Operation<Void> original) {
        scaleme$lowered(poseStack, () -> original.call(poseStack, buffers, sprite));
    }
    *///?} else {
    /*@CompatHook(HookFeatures.FIRE_OVERLAY_HEIGHT)
    @WrapMethod(method = "renderFire", require = 0)
    private static void scaleme$lowerFire(Minecraft minecraft, PoseStack poseStack, Operation<Void> original) {
        scaleme$lowered(poseStack, () -> original.call(minecraft, poseStack));
    }
    *///?}

    @Unique
    private static void scaleme$lowered(PoseStack poseStack, Runnable fire) {
        float lower = ScreenOverlays.fireLower();
        if (lower == 0.0F) {
            fire.run();
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0F, -lower, 0.0F);
        try {
            fire.run();
        } finally {
            poseStack.popPose();
        }
    }

    //? if >=26.2 {
    @CompatHook(HookFeatures.FIRE_OVERLAY_OPACITY)
    @ModifyExpressionValue(method = "buildFireQuad", at = @At(value = "CONSTANT", args = "intValue=-436207617"), require = 0)
    private static int scaleme$fireOpacity(int color) {
        return ARGB.multiplyAlpha(color, ScreenOverlays.fireOpacity());
    }
    //?} else {
    /*@CompatHook(HookFeatures.FIRE_OVERLAY_OPACITY)
    @ModifyExpressionValue(method = "renderFire", at = @At(value = "CONSTANT", args = "floatValue=0.9F"), require = 0)
    private static float scaleme$fireOpacity(float alpha) {
        return alpha * ScreenOverlays.fireOpacity();
    }
    *///?}

    //? if >=26.3 {
    @CompatHook(MenuPreview.OVERLAY_HOOK)
    @ModifyExpressionValue(method = "submit", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/renderer/state/level/PlayerRenderState;isOnFire:Z"), require = 0)
    private boolean scaleme$previewFire(boolean onFire) {
        return onFire || scaleme$firePreviewed();
    }
    //?} elif >=26.2 {
    /*@CompatHook(MenuPreview.OVERLAY_HOOK)
    @ModifyExpressionValue(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isOnFire()Z"), require = 0)
    private boolean scaleme$previewFire(boolean onFire) {
        return onFire || scaleme$firePreviewed();
    }
    *///?} elif >=26.1 {
    /*@CompatHook(MenuPreview.OVERLAY_HOOK)
    @ModifyExpressionValue(method = "renderScreenEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isOnFire()Z"), require = 0)
    private boolean scaleme$previewFire(boolean onFire) {
        return onFire || scaleme$firePreviewed();
    }
    *///?}

    //? if >=26.3 {
    @CompatHook(HookFeatures.UNDERWATER_OVERLAY_OPACITY)
    @ModifyExpressionValue(method = "submit", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/renderer/state/level/PlayerRenderState;waterOverlay:Lnet/minecraft/client/renderer/state/level/PlayerRenderState$WaterOverlay;"),
            require = 0)
    private PlayerRenderState.WaterOverlay scaleme$underwater(PlayerRenderState.WaterOverlay overlay) {
        if (overlay == null && MenuPreview.overlay() == MenuPreview.Overlay.UNDERWATER)
            overlay = new PlayerRenderState.WaterOverlay(ARGB.colorFromFloat(0.1F, 1.0F, 1.0F, 1.0F), 0.0F, 0.0F);
        if (overlay == null || !ScaleMeConfig.modEnabled || ScaleMeConfig.underwaterOverlayOpacity == 100) return overlay;
        return new PlayerRenderState.WaterOverlay(ScreenOverlays.withOpacity(overlay.color(), ScreenOverlays.underwaterOpacity()),
                overlay.uOffset(), overlay.vOffset());
    }
    //?} else {
    /*// NeoForge draws the water in its own submitFluid (renderFluid before 26.2), which modded fluids share.
    //? if neoforge && >=26.2 {
    /^@ModifyExpressionValue(method = "submitFluid", at = @At(value = "CONSTANT", args = "floatValue=0.1F"), require = 0)
    ^///?} elif neoforge {
    /^@ModifyExpressionValue(method = "renderFluid", at = @At(value = "CONSTANT", args = "floatValue=0.1F"), require = 0)
    ^///?} elif >=26.2 {
    @ModifyExpressionValue(method = "submitWater", at = @At(value = "CONSTANT", args = "floatValue=0.1F"), require = 0)
    //?} else
    //@ModifyExpressionValue(method = "renderWater", at = @At(value = "CONSTANT", args = "floatValue=0.1F"), require = 0)
    @CompatHook(HookFeatures.UNDERWATER_OVERLAY_OPACITY)
    private static float scaleme$underwater(float alpha) {
        return alpha * ScreenOverlays.underwaterOpacity();
    }
    *///?}

    //? if >=26.2 <26.3 {
    /*@CompatHook(MenuPreview.OVERLAY_HOOK)
    @ModifyExpressionValue(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"), require = 0)
    private boolean scaleme$previewUnderwater(boolean inWater) {
        return inWater || MenuPreview.overlay() == MenuPreview.Overlay.UNDERWATER;
    }
    *///?} elif >=26.1 <26.2 {
    /*@CompatHook(MenuPreview.OVERLAY_HOOK)
    @ModifyExpressionValue(method = "renderScreenEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"), require = 0)
    private boolean scaleme$previewUnderwater(boolean inWater) {
        return inWater || MenuPreview.overlay() == MenuPreview.Overlay.UNDERWATER;
    }
    *///?}

    //? if >=26.3 {
    @CompatHook(HookFeatures.TOTEM_ANIMATION)
    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true, require = 0)
    private void scaleme$totemHidden(PlayerRenderState state, PoseStack poseStack, float partialTick,
                                     SubmitNodeCollector collector, CallbackInfo ci) {
        if (state.itemActivation != null && ScreenOverlays.totemHidden(state.itemActivation.ticks, partialTick))
            ci.cancel();
    }
    //?} elif >=1.21.10 {
    /*@Shadow
    private int itemActivationTicks;

    @CompatHook(HookFeatures.TOTEM_ANIMATION)
    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true, require = 0)
    private void scaleme$totemHidden(CallbackInfo ci, @Local(argsOnly = true) float partialTick) {
        if (MenuPreview.takeTotemReset()) itemActivationTicks = 0;
        if (itemActivationTicks > 0 && ScreenOverlays.totemHidden(itemActivationTicks, partialTick)) ci.cancel();
    }

    @CompatHook(HookFeatures.TOTEM_ANIMATION)
    @ModifyExpressionValue(method = "displayItemActivation", at = @At(value = "CONSTANT", args = "intValue=40"), require = 0)
    private int scaleme$totemStart(int ticks) {
        return ScreenOverlays.totemTicks();
    }
    *///?}

    //? if >=1.21.10 {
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

    // Vanilla scales it to 0.8 right after this move.
    @CompatHook(HookFeatures.TOTEM_ANIMATION)
    @WrapOperation(method = "renderItemActivationAnimation", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0), require = 0)
    private void scaleme$totemHeight(PoseStack poseStack, float x, float y, float z, Operation<Void> original) {
        original.call(poseStack, x, y + ScreenOverlays.totemHeight(z, 0.8F), z);
    }

    @CompatHook(HookFeatures.TOTEM_ANIMATION)
    @WrapOperation(method = "renderItemActivationAnimation", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", ordinal = 0), require = 0)
    private void scaleme$totemSize(PoseStack poseStack, float x, float y, float z, Operation<Void> original) {
        float size = ScreenOverlays.totemSize();
        original.call(poseStack, x * size, y * size, z * size);
    }
    //?}

    @Unique
    private static boolean scaleme$firePreviewed() {
        return MenuPreview.overlay() == MenuPreview.Overlay.FIRE;
    }
}
