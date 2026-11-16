package com.github.kdgaming0.scaleme.mixin;

//? if >=26.3 {
import com.github.kdgaming0.scaleme.util.NameTagStyle;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import net.minecraft.client.renderer.feature.phase.TranslucentFeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.TranslucentSubmit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SubmitNodeCollection.class)
public abstract class SubmitNodeCollectionMixin {
    @Unique
    private static final String NAME_TAG_PART = "Lnet/minecraft/client/renderer/SubmitNodeCollection;nameTag(Lorg/joml/Matrix4f;FFLnet/minecraft/util/FormattedCharSequence;IIILnet/minecraft/client/gui/Font$DisplayMode;)Lnet/minecraft/client/renderer/feature/TextFeatureRenderer$Submit;";

    @ModifyExpressionValue(method = "submitNameTag", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/state/OptionsRenderState;getBackgroundOpacity(F)F"))
    private float scaleme$backgroundOpacity(float opacity) {
        return NameTagStyle.backgroundOpacity(opacity);
    }

    @Shadow
    protected abstract void submitNameTagPart(TextFeatureRenderer.Submit nameTag);

    // The faint copy is drawn like the sneaking one, in the normal phase, so walls hide it and the background stays.
    @ModifyArg(method = "submitNameTag", at = @At(value = "INVOKE", target = NAME_TAG_PART, ordinal = 1), index = 7)
    private Font.DisplayMode scaleme$throughWalls(Font.DisplayMode mode) {
        return NameTagStyle.throughWalls() ? mode : Font.DisplayMode.NORMAL;
    }

    @WrapOperation(method = "submitNameTag", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/phase/TranslucentFeatureRenderPhase;submit(Lnet/minecraft/client/renderer/feature/submit/TranslucentSubmit;)V"))
    private void scaleme$throughWallsPhase(TranslucentFeatureRenderPhase phase, TranslucentSubmit submit, Operation<Void> original) {
        if (NameTagStyle.throughWalls()) original.call(phase, submit);
        else submitNameTagPart((TextFeatureRenderer.Submit) submit);
    }

    @ModifyArg(method = "nameTag", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/TextFeatureRenderer$Content$Text;<init>(FFLnet/minecraft/util/FormattedCharSequence;ZIII)V"),
            index = 3)
    private static boolean scaleme$shadow(boolean shadow, @Local(argsOnly = true, ordinal = 1) int color) {
        return shadow || NameTagStyle.shadow(color);
    }
}
//?}
