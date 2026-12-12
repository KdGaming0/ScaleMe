package com.github.kdgaming0.scaleme.platform.fabric.mixin;

import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import com.github.kdgaming0.scaleme.preview.PreviewViewport;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.impl.client.rendering.hud.HudElementRegistryImpl;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

// Fabric API draws every vanilla HUD part through a root that also runs what mods attached to it or replaced it with.
// In the settings menu's preview only the vanilla parts the Hand and View tabs need are drawn, without mods' additions,
// which are laid out for the whole screen.
@Mixin(value = HudElementRegistryImpl.RootLayer.class, remap = false)
public abstract class HudElementRootMixin {
    @Unique
    private static final Set<String> SCALEME$PREVIEW_PARTS = Set.of("misc_overlays", "crosshair", "spectator_menu",
            "hotbar", "armor_bar", "health_bar", "food_bar", "air_bar", "mount_health", "info_bar", "experience_level",
            "info_bar_foreground", "held_item_tooltip", "spectator_tooltip");

    @Shadow
    public abstract Identifier id();

    // 26.1 renamed render to extractRenderState; 26.4 dropped DeltaTracker.
    @CompatHook(MenuPreview.HUD_HOOK)
            //? if >=26.1 {
    @Inject(require = 0, method = "extractRenderState", at = @At("HEAD"), cancellable = true)
            //?} else
    //@Inject(require = 0, method = "render", at = @At("HEAD"), cancellable = true)
    //? if >=26.4 {
    private void scaleme$onlyVanillaInPreview(GuiGraphicsExtractor graphics, HudElement vanillaElement, CallbackInfo ci) {
    //?} else {
    /*private void scaleme$onlyVanillaInPreview(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, HudElement vanillaElement, CallbackInfo ci) {
    *///?}
        if (!PreviewViewport.drawingHud()) return;
        ci.cancel();
        if (!SCALEME$PREVIEW_PARTS.contains(id().getPath())) return;
        //? if >=26.4 {
        vanillaElement.extractRenderState(graphics);
        //?} elif >=26.1 {
        /*vanillaElement.extractRenderState(graphics, deltaTracker);
        *///?} else
        //vanillaElement.render(graphics, deltaTracker);
    }
}
