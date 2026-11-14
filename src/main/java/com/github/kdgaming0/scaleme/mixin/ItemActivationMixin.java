package com.github.kdgaming0.scaleme.mixin;

//? if >=26.3 {
import com.github.kdgaming0.scaleme.util.ScreenOverlays;
import net.minecraft.client.player.ItemActivation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ItemActivation.class)
public abstract class ItemActivationMixin {
    @ModifyConstant(method = "activate", constant = @Constant(intValue = 40))
    private int scaleme$totemStart(int ticks) {
        return ScreenOverlays.totemTicks();
    }
}
//?}
