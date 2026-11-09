package com.github.kdgaming0.scaleme.mixin;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.util.PreviewViewport;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {
    // While HudMixin draws the HUD into the menu's preview, the HUD sees a screen the preview's size.
    @ModifyReturnValue(method = "guiWidth()I", at = @At("RETURN"))
    private int scaleme$previewWidth(int width) {
        return PreviewViewport.drawingHud() ? PreviewViewport.width() : width;
    }

    @ModifyReturnValue(method = "guiHeight()I", at = @At("RETURN"))
    private int scaleme$previewHeight(int height) {
        return PreviewViewport.drawingHud() ? PreviewViewport.height() : height;
    }
}
//?}
