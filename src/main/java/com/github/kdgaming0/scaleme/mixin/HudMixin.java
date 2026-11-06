package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else
//import net.minecraft.client.gui.Gui;

//? if >=26.2 {
@Mixin(Hud.class)
//?} else
//@Mixin(Gui.class)
public abstract class HudMixin {

    @ModifyExpressionValue(
            //? if >=26.1 {
            method = "extractCrosshair",
            //?} else
            //method = "renderCrosshair",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z")
    )
    private boolean scaleme$thirdPersonCrosshair(boolean firstPerson) {
        if (firstPerson) return true;

        boolean front = Minecraft.getInstance().options.getCameraType().isMirrored();
        return switch (ScaleMeConfig.thirdPersonCrosshair) {
            case OFF -> false;
            case BACK -> !front;
            case FRONT -> front;
            case BOTH -> true;
        };
    }
}