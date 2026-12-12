package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.util.ScreenOverlays;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

//? if >=1.21.10 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
// 26.4 replaced RenderPipeline with GuiPipeline in GuiGraphicsExtractor; 26.3 moved RenderPipeline to renderpearl.
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} elif >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
*///?} elif >=1.21.10 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
*///?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?}
//? if >=1.21.10 {
import net.minecraft.util.ARGB;
//?}
//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else
//import net.minecraft.client.gui.Gui;

//? if >=26.2 {
@Mixin(Hud.class)
//?} else
//@Mixin(Gui.class)
public abstract class HudMixin {
    // The pumpkin and powder snow overlays. 1.21 moved them into renderCameraOverlays, 26.1 renamed render to
    // extract, and 26.2 moved them to Hud.
    //? if >=26.2 {
    @Unique
    private static final String CAMERA_OVERLAYS = "extractCameraOverlays";
    @Unique
    private static final String TEXTURE_OVERLAY = "Lnet/minecraft/client/gui/Hud;extractTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V";
    //?} elif >=26.1 {
    /*@Unique
    private static final String CAMERA_OVERLAYS = "extractCameraOverlays";
    @Unique
    private static final String TEXTURE_OVERLAY = "Lnet/minecraft/client/gui/Gui;extractTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V";
    *///?} elif >=1.21 {
    /*@Unique
    private static final String CAMERA_OVERLAYS = "renderCameraOverlays";
    @Unique
    private static final String TEXTURE_OVERLAY = "Lnet/minecraft/client/gui/Gui;renderTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V";
    *///?} else {
    /*@Unique
    private static final String CAMERA_OVERLAYS = "render";
    @Unique
    private static final String TEXTURE_OVERLAY = "Lnet/minecraft/client/gui/Gui;renderTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V";
    *///?}

    // Every version draws the pumpkin first (from 1.21.2 any worn item's camera overlay), then powder snow.
    @CompatHook(HookFeatures.PUMPKIN_OVERLAY_OPACITY)
    @ModifyArg(require = 0, method = CAMERA_OVERLAYS, at = @At(value = "INVOKE", target = TEXTURE_OVERLAY, ordinal = 0), index = 2)
    private float scaleme$pumpkinOpacity(float alpha) {
        return alpha * ScreenOverlays.pumpkinOpacity();
    }

    @CompatHook(HookFeatures.POWDER_SNOW_OVERLAY_OPACITY)
    @ModifyArg(require = 0, method = CAMERA_OVERLAYS, at = @At(value = "INVOKE", target = TEXTURE_OVERLAY, ordinal = 1), index = 2)
    private float scaleme$powderSnowOpacity(float alpha) {
        return alpha * ScreenOverlays.powderSnowOpacity();
    }

    //? if >=26.1 {
    @Unique
    private static final String PORTAL = "extractPortalOverlay";
    @Unique
    private static final String SPYGLASS = "extractSpyglassOverlay";
    //?} else {
    /*@Unique
    private static final String PORTAL = "renderPortalOverlay";
    @Unique
    private static final String SPYGLASS = "renderSpyglassOverlay";
    *///?}
    //? if >=26.4 {
    @Unique
    private static final String SCOPE_BLIT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V";
    @Unique
    private static final String SCOPE_FILL = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(Lnet/minecraft/client/gui/GuiPipeline;IIIII)V";
    //?} elif >=26.3 {
    /*@Unique
    private static final String SCOPE_BLIT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V";
    @Unique
    private static final String SCOPE_FILL = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;IIIII)V";
    *///?} elif >=1.21.10 {
    /*@Unique
    private static final String SCOPE_BLIT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V";
    @Unique
    private static final String SCOPE_FILL = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(Lcom/mojang/blaze3d/pipeline/RenderPipeline;IIIII)V";
    *///?} else {
    /*@Unique
    private static final String SCOPE_BLIT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/resources/Identifier;IIIFFIIII)V";
    @Unique
    private static final String SCOPE_FILL = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(Lnet/minecraft/client/renderer/RenderType;IIIIII)V";
    *///?}

    //? if >=1.21.10 {
    @CompatHook(HookFeatures.PORTAL_OVERLAY_OPACITY)
    @ModifyArg(require = 0, method = PORTAL, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;white(F)I"))
    private float scaleme$portalOpacity(float alpha) {
        return alpha * ScreenOverlays.portalOpacity();
    }

    @CompatHook(HookFeatures.SPYGLASS_OVERLAY_OPACITY)
    @WrapOperation(require = 0, method = SPYGLASS, at = @At(value = "INVOKE", target = SCOPE_BLIT))
    //? if >=26.4 {
    private void scaleme$spyglassScopeOpacity(GuiGraphicsExtractor graphics, GuiPipeline pipeline, Identifier texture,
    //?} else {
    /*private void scaleme$spyglassScopeOpacity(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
    *///?}
                                              int x, int y, float u, float v, int width, int height,
                                              int textureWidth, int textureHeight, Operation<Void> original) {
        if (ScreenOverlays.spyglassOpacity() == 1.0F) {
            original.call(graphics, pipeline, texture, x, y, u, v, width, height, textureWidth, textureHeight);
            return;
        }
        graphics.blit(pipeline, texture, x, y, u, v, width, height, textureWidth, textureHeight,
                ARGB.white(ScreenOverlays.spyglassOpacity()));
    }

    @CompatHook(HookFeatures.SPYGLASS_OVERLAY_OPACITY)
    @ModifyArg(require = 0, method = SPYGLASS, at = @At(value = "INVOKE", target = SCOPE_FILL), index = 5)
    private int scaleme$spyglassBarsOpacity(int color) {
        return ScreenOverlays.withOpacity(color, ScreenOverlays.spyglassOpacity());
    }
    //?} else {
    /*@CompatHook(HookFeatures.PORTAL_OVERLAY_OPACITY)
    @ModifyArg(require = 0, method = PORTAL, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setColor(FFFF)V", ordinal = 0), index = 3)
    private float scaleme$portalOpacity(float alpha) {
        return alpha * ScreenOverlays.portalOpacity();
    }

    // The scope is drawn without blending on 1.20.1, so it is turned on to fade it.
    @CompatHook(HookFeatures.SPYGLASS_OVERLAY_OPACITY)
    @WrapOperation(require = 0, method = SPYGLASS, at = @At(value = "INVOKE", target = SCOPE_BLIT))
    private void scaleme$spyglassScopeOpacity(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int z,
                                              float u, float v, int width, int height, int textureWidth,
                                              int textureHeight, Operation<Void> original) {
        if (ScreenOverlays.spyglassOpacity() == 1.0F) {
            original.call(graphics, texture, x, y, z, u, v, width, height, textureWidth, textureHeight);
            return;
        }
        RenderSystem.enableBlend();
        graphics.setColor(1.0F, 1.0F, 1.0F, ScreenOverlays.spyglassOpacity());
        original.call(graphics, texture, x, y, z, u, v, width, height, textureWidth, textureHeight);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    @CompatHook(HookFeatures.SPYGLASS_OVERLAY_OPACITY)
    @ModifyArg(require = 0, method = SPYGLASS, at = @At(value = "INVOKE", target = SCOPE_FILL), index = 6)
    private int scaleme$spyglassBarsOpacity(int color) {
        return ScreenOverlays.withOpacity(color, ScreenOverlays.spyglassOpacity());
    }
    *///?}

    @CompatHook(HookFeatures.CROSSHAIR)
    @ModifyExpressionValue(require = 0,
            //? if >=26.1 {
            method = "extractCrosshair",
            //?} else
            //method = "renderCrosshair",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z")
    )
    private boolean scaleme$thirdPersonCrosshair(boolean firstPerson) {
        return firstPerson || ThirdPersonCamera.showsCrosshair(Minecraft.getInstance().options.getCameraType().isMirrored());
    }
}
