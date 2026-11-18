package com.github.kdgaming0.scaleme.mixin;

//? if >=1.21.10 <26.2 {
/*import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.util.NameTagStyle;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.feature.NameTagFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Name tag background from 1.21.10 to 26.1; see SubmitNodeCollectionMixin.
@Mixin(NameTagFeatureRenderer.Storage.class)
public abstract class NameTagStorageMixin {
    @CompatHook("Name tag background")
    @ModifyExpressionValue(method = "add", at = @At(value = "INVOKE",
            //? if >=26.1 {
            /^target = "Lnet/minecraft/client/renderer/state/OptionsRenderState;getBackgroundOpacity(F)F"),
            ^///?} else
            target = "Lnet/minecraft/client/Options;getBackgroundOpacity(F)F"),
            require = 0)
    private float scaleme$backgroundOpacity(float opacity) {
        return NameTagStyle.backgroundOpacity(opacity);
    }
}
*///?}
