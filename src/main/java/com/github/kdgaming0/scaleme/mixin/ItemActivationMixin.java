package com.github.kdgaming0.scaleme.mixin;

//? if >=26.3 {
import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.util.ScreenOverlays;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.ItemActivation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemActivation.class)
public abstract class ItemActivationMixin {
    @CompatHook(HookFeatures.TOTEM_ANIMATION)
    @ModifyExpressionValue(method = "activate", at = @At(value = "CONSTANT", args = "intValue=40"), require = 0)
    private int scaleme$totemStart(int ticks) {
        return ScreenOverlays.totemTicks();
    }
}
//?}
