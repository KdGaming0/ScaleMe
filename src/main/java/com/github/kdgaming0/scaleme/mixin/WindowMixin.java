package com.github.kdgaming0.scaleme.mixin;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import com.github.kdgaming0.scaleme.preview.PreviewViewport;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Some HUD parts, like the contextual bars (locator, experience, jump), are placed from the window's size rather than
// the HUD's. While HudMixin draws the HUD into the menu's preview, the window reports the preview's size, so they
// line up with the rest of the HUD there, as GuiGraphicsExtractorMixin does for the HUD itself.
@Mixin(Window.class)
public abstract class WindowMixin {
    @CompatHook(MenuPreview.HUD_HOOK)
    @ModifyReturnValue(method = "getGuiScaledWidth()I", at = @At("RETURN"), require = 0)
    private int scaleme$previewWidth(int width) {
        return PreviewViewport.drawingHud() ? PreviewViewport.width() : width;
    }

    @CompatHook(MenuPreview.HUD_HOOK)
    @ModifyReturnValue(method = "getGuiScaledHeight()I", at = @At("RETURN"), require = 0)
    private int scaleme$previewHeight(int height) {
        return PreviewViewport.drawingHud() ? PreviewViewport.height() : height;
    }
}
//?}
