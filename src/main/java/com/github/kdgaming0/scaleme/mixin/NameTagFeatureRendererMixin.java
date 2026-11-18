package com.github.kdgaming0.scaleme.mixin;

//? if >=1.21.10 <26.3 {
/*import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.util.NameTagStyle;
import net.minecraft.client.renderer.feature.NameTagFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//? if >=26.2 {
import com.llamalad7.mixinextras.sugar.Local;
//?} else {
/^import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
^///?}
//? if >=26.1 <26.2 {
/^import org.joml.Matrix4fc;
^///?} elif <26.1
//import org.joml.Matrix4f;

// Name tag style from 1.21.10 to 26.2; see SubmitNodeCollectionMixin.
@Mixin(NameTagFeatureRenderer.class)
public abstract class NameTagFeatureRendererMixin {
    //? if >=26.2 {
    @CompatHook(HookFeatures.NAME_TAG_SHADOW)
    @ModifyArg(method = "prepareText", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Font;prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;"),
            index = 4, require = 0)
    private static boolean scaleme$shadow(boolean shadow, @Local(argsOnly = true) NameTagFeatureRenderer.Submit submit) {
        return shadow || NameTagStyle.shadow(submit.color());
    }
    //?} else {
    /^//? if >=26.1 {
    @Unique
    private static final String DRAW = "Lnet/minecraft/client/gui/Font;drawInBatch(Lnet/minecraft/network/chat/Component;FFIZLorg/joml/Matrix4fc;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)V";
    @Unique
    private static final String RENDER = "renderTranslucent";
    //?} else {
    /^¹@Unique
    private static final String DRAW = "Lnet/minecraft/client/gui/Font;drawInBatch(Lnet/minecraft/network/chat/Component;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)V";
    @Unique
    private static final String RENDER = "render";
    ¹^///?}

    // The see-through copies are drawn first. With Through Walls off they are drawn like the sneaking tag, so walls hide them.
    @CompatHook(HookFeatures.NAME_TAGS_THROUGH_WALLS)
    @ModifyArg(method = RENDER, at = @At(value = "INVOKE", target = DRAW, ordinal = 0), index = 7, require = 0)
    private Font.DisplayMode scaleme$throughWalls(Font.DisplayMode mode) {
        return NameTagStyle.throughWalls() ? mode : Font.DisplayMode.NORMAL;
    }

    @CompatHook(HookFeatures.NAME_TAG_SHADOW)
    @WrapOperation(method = RENDER, at = @At(value = "INVOKE", target = DRAW, ordinal = 1), require = 0)
    private void scaleme$shadow(Font font, Component text, float x, float y, int color, boolean shadow,
                                //? if >=26.1 {
                                Matrix4fc pose,
                                //?} else
                                //Matrix4f pose,
                                MultiBufferSource buffers, Font.DisplayMode mode, int background, int light, Operation<Void> original) {
        original.call(font, text, x, y, color, shadow || NameTagStyle.shadow(color), pose, buffers, mode, background, light);
    }
    ^///?}
}
*///?}
