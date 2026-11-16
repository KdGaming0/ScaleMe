package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if <1.21.9
//import net.minecraft.client.gui.screens.Screen;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    // Alt + scroll in third person zooms the camera instead of changing the hotbar slot.
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void scaleme$zoomCamera(long window, double horizontal, double vertical, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!ScaleMeConfig.scrollZoom || vertical == 0.0D || minecraft.player == null) return;
        if (minecraft.options.getCameraType().isFirstPerson() || !scaleme$altDown(minecraft)) return;
        // 26.2 moved the open screen to Gui.
        //? if >=26.2 {
        if (minecraft.gui.screen() != null) return;
        //?} else
        //if (minecraft.screen != null) return;
        if (window != scaleme$windowHandle(minecraft)) return;

        ThirdPersonCamera.scroll(vertical);
        ci.cancel();
    }

    // Alt moved from Screen to Minecraft in 1.21.9.
    @Unique
    private static boolean scaleme$altDown(Minecraft minecraft) {
        //? if >=1.21.9 {
        return minecraft.hasAltDown();
        //?} else
        //return Screen.hasAltDown();
    }

    @Unique
    private static long scaleme$windowHandle(Minecraft minecraft) {
        //? if >=1.21.9 {
        return minecraft.getWindow().handle();
        //?} else
        //return minecraft.getWindow().getWindow();
    }
}
