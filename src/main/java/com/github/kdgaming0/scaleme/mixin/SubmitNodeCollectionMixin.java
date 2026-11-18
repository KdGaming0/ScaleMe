package com.github.kdgaming0.scaleme.mixin;

//? if >=26.2 {
import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.util.NameTagStyle;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.phase.TranslucentFeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.TranslucentSubmit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//? if >=26.3 {
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import org.spongepowered.asm.mixin.Unique;
//?} else {
/*import net.minecraft.client.renderer.feature.NameTagFeatureRenderer;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;
import org.spongepowered.asm.mixin.Final;
*///?}

@Mixin(SubmitNodeCollection.class)
public abstract class SubmitNodeCollectionMixin {
    @CompatHook(HookFeatures.NAME_TAG_BACKGROUND)
    @ModifyExpressionValue(method = "submitNameTag", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/state/OptionsRenderState;getBackgroundOpacity(F)F"), require = 0)
    private float scaleme$backgroundOpacity(float opacity) {
        return NameTagStyle.backgroundOpacity(opacity);
    }

    //? if >=26.3 {
    @Unique
    private static final String NAME_TAG_PART = "Lnet/minecraft/client/renderer/SubmitNodeCollection;nameTag(Lorg/joml/Matrix4f;FFLnet/minecraft/util/FormattedCharSequence;IIILnet/minecraft/client/gui/Font$DisplayMode;)Lnet/minecraft/client/renderer/feature/TextFeatureRenderer$Submit;";

    @Shadow
    protected abstract void submitNameTagPart(TextFeatureRenderer.Submit nameTag);

    @CompatHook(HookFeatures.NAME_TAGS_THROUGH_WALLS)
    @ModifyArg(method = "submitNameTag", at = @At(value = "INVOKE", target = NAME_TAG_PART, ordinal = 1), index = 7, require = 0)
    private Font.DisplayMode scaleme$throughWalls(Font.DisplayMode mode) {
        return NameTagStyle.throughWalls() ? mode : Font.DisplayMode.NORMAL;
    }

    @CompatHook(HookFeatures.NAME_TAGS_THROUGH_WALLS)
    @WrapOperation(method = "submitNameTag", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/phase/TranslucentFeatureRenderPhase;submit(Lnet/minecraft/client/renderer/feature/submit/TranslucentSubmit;)V"),
            require = 0)
    private void scaleme$throughWallsPhase(TranslucentFeatureRenderPhase phase, TranslucentSubmit submit, Operation<Void> original) {
        if (NameTagStyle.throughWalls()) original.call(phase, submit);
        else submitNameTagPart((TextFeatureRenderer.Submit) submit);
    }

    @CompatHook(HookFeatures.NAME_TAG_SHADOW)
    @ModifyArg(method = "nameTag", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/TextFeatureRenderer$Content$Text;<init>(FFLnet/minecraft/util/FormattedCharSequence;ZIII)V"),
            index = 3, require = 0)
    private static boolean scaleme$shadow(boolean shadow, @Local(argsOnly = true, ordinal = 1) int color) {
        return shadow || NameTagStyle.shadow(color);
    }
    //?} else {
    /*@Shadow
    @Final
    public SimpleFeatureRenderPhase nameTags;

    // The faint copy is drawn like the sneaking one, in the normal phase, so walls hide it and the background stays.
    // 26.2's text shadow is set in NameTagFeatureRendererMixin.
    @CompatHook(HookFeatures.NAME_TAGS_THROUGH_WALLS)
    @ModifyArg(method = "submitNameTag", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/NameTagFeatureRenderer$Submit;<init>(Lorg/joml/Matrix4fc;FFLnet/minecraft/network/chat/Component;IIILnet/minecraft/client/gui/Font$DisplayMode;)V",
            ordinal = 1), index = 7, require = 0)
    private Font.DisplayMode scaleme$throughWalls(Font.DisplayMode mode) {
        return NameTagStyle.throughWalls() ? mode : Font.DisplayMode.NORMAL;
    }

    @CompatHook(HookFeatures.NAME_TAGS_THROUGH_WALLS)
    @WrapOperation(method = "submitNameTag", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/phase/TranslucentFeatureRenderPhase;submit(Lnet/minecraft/client/renderer/feature/submit/TranslucentSubmit;)V"),
            require = 0)
    private void scaleme$throughWallsPhase(TranslucentFeatureRenderPhase phase, TranslucentSubmit submit, Operation<Void> original) {
        if (NameTagStyle.throughWalls() || !(submit instanceof NameTagFeatureRenderer.Submit)) original.call(phase, submit);
        else nameTags.submit(submit);
    }
    *///?}
}
//?}
