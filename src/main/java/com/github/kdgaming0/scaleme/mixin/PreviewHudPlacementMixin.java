package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import com.github.kdgaming0.scaleme.preview.PreviewViewport;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.2 {
import net.minecraft.client.gui.Gui;
//?} else {
/*import net.minecraft.client.renderer.GameRenderer;
*///?}

// Moves the HUD into the settings menu's preview area. Done before and after the game's call rather than wrapped around
// it, so a profiler doesn't count the whole HUD as ours, and at the call so it is undone even if a mod cancels the HUD.
//? if >=26.2 {
@Mixin(Gui.class)
//?} else {
/*@Mixin(GameRenderer.class)
*///?}
public abstract class PreviewHudPlacementMixin {
    // 26.1 renamed render to extract, 26.2 split Hud from Gui, 26.4 dropped DeltaTracker.
    //? if >=26.4 {
    @Unique
    private static final String CALLER = "extractRenderState";
    @Unique
    private static final String HUD = "Lnet/minecraft/client/gui/Hud;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V";
    //?} elif >=26.2 {
    /*@Unique
    private static final String CALLER = "extractRenderState";
    @Unique
    private static final String HUD = "Lnet/minecraft/client/gui/Hud;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V";
    *///?} elif >=26.1 {
    /*@Unique
    private static final String CALLER = "extractGui";
    @Unique
    private static final String HUD = "Lnet/minecraft/client/gui/Gui;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V";
    *///?} else {
    /*@Unique
    private static final String CALLER = "render";
    @Unique
    private static final String HUD = "Lnet/minecraft/client/gui/Gui;render(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V";
    *///?}

    @CompatHook(MenuPreview.HUD_HOOK)
    @Inject(require = 0, method = CALLER, at = @At(value = "INVOKE", target = HUD))
    private void scaleme$startPreviewHud(CallbackInfo ci, @Local GuiGraphicsExtractor graphics) {
        if (!PreviewViewport.active()) return;
        graphics.pose().pushMatrix();
        graphics.pose().translate(PreviewViewport.x(), PreviewViewport.y());
        PreviewViewport.setDrawingHud(true);
    }

    @CompatHook(MenuPreview.HUD_HOOK)
    @Inject(require = 0, method = CALLER, at = @At(value = "INVOKE", target = HUD, shift = At.Shift.AFTER))
    private void scaleme$endPreviewHud(CallbackInfo ci, @Local GuiGraphicsExtractor graphics) {
        if (!PreviewViewport.drawingHud()) return;
        PreviewViewport.setDrawingHud(false);
        graphics.pose().popMatrix();
    }
}
