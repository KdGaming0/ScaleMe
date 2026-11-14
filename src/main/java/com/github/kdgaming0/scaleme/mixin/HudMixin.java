package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.ScreenOverlays;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.util.PreviewHeldItem;
import com.github.kdgaming0.scaleme.util.PreviewViewport;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
//? if >=26.1 {
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}
//? if >=26.3 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
//?} elif >=1.21.10 {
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
    private static final String CAMERA_OVERLAYS = "extractCameraOverlays";
    private static final String TEXTURE_OVERLAY = "Lnet/minecraft/client/gui/Hud;extractTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V";
    //?} elif >=26.1 {
    /*private static final String CAMERA_OVERLAYS = "extractCameraOverlays";
    private static final String TEXTURE_OVERLAY = "Lnet/minecraft/client/gui/Gui;extractTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V";
    *///?} elif >=1.21 {
    /*private static final String CAMERA_OVERLAYS = "renderCameraOverlays";
    private static final String TEXTURE_OVERLAY = "Lnet/minecraft/client/gui/Gui;renderTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V";
    *///?} else {
    /*private static final String CAMERA_OVERLAYS = "render";
    private static final String TEXTURE_OVERLAY = "Lnet/minecraft/client/gui/Gui;renderTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V";
    *///?}

    // Every version draws the pumpkin first (from 1.21.2 any worn item's camera overlay), then powder snow.
    @ModifyArg(method = CAMERA_OVERLAYS, at = @At(value = "INVOKE", target = TEXTURE_OVERLAY, ordinal = 0), index = 2)
    private float scaleme$pumpkinOpacity(float alpha) {
        return alpha * ScreenOverlays.pumpkinOpacity();
    }

    @ModifyArg(method = CAMERA_OVERLAYS, at = @At(value = "INVOKE", target = TEXTURE_OVERLAY, ordinal = 1), index = 2)
    private float scaleme$powderSnowOpacity(float alpha) {
        return alpha * ScreenOverlays.powderSnowOpacity();
    }

    //? if >=26.1 {
    private static final String PORTAL = "extractPortalOverlay";
    private static final String SPYGLASS = "extractSpyglassOverlay";
    //?} else {
    /*private static final String PORTAL = "renderPortalOverlay";
    private static final String SPYGLASS = "renderSpyglassOverlay";
    *///?}
    //? if >=26.3 {
    private static final String SCOPE_BLIT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V";
    private static final String SCOPE_FILL = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;IIIII)V";
    //?} elif >=1.21.10 {
    /*private static final String SCOPE_BLIT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V";
    private static final String SCOPE_FILL = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(Lcom/mojang/blaze3d/pipeline/RenderPipeline;IIIII)V";
    *///?} else {
    /*private static final String SCOPE_BLIT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/resources/Identifier;IIIFFIIII)V";
    private static final String SCOPE_FILL = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(Lnet/minecraft/client/renderer/RenderType;IIIIII)V";
    *///?}

    //? if >=1.21.10 {
    @ModifyArg(method = PORTAL, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;white(F)I"))
    private float scaleme$portalOpacity(float alpha) {
        return alpha * ScreenOverlays.portalOpacity();
    }

    @WrapOperation(method = SPYGLASS, at = @At(value = "INVOKE", target = SCOPE_BLIT))
    private void scaleme$spyglassScopeOpacity(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier texture,
                                              int x, int y, float u, float v, int width, int height,
                                              int textureWidth, int textureHeight, Operation<Void> original) {
        if (ScaleMeConfig.spyglassOverlayOpacity == 100) {
            original.call(graphics, pipeline, texture, x, y, u, v, width, height, textureWidth, textureHeight);
            return;
        }
        graphics.blit(pipeline, texture, x, y, u, v, width, height, textureWidth, textureHeight,
                ARGB.white(ScreenOverlays.spyglassOpacity()));
    }

    @ModifyArg(method = SPYGLASS, at = @At(value = "INVOKE", target = SCOPE_FILL), index = 5)
    private int scaleme$spyglassBarsOpacity(int color) {
        return ScreenOverlays.withOpacity(color, ScreenOverlays.spyglassOpacity());
    }
    //?} else {
    /*@ModifyArg(method = PORTAL, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setColor(FFFF)V", ordinal = 0), index = 3)
    private float scaleme$portalOpacity(float alpha) {
        return alpha * ScreenOverlays.portalOpacity();
    }

    // The scope is drawn without blending on 1.20.1, so it is turned on to fade it.
    @WrapOperation(method = SPYGLASS, at = @At(value = "INVOKE", target = SCOPE_BLIT))
    private void scaleme$spyglassScopeOpacity(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int z,
                                              float u, float v, int width, int height, int textureWidth,
                                              int textureHeight, Operation<Void> original) {
        if (ScaleMeConfig.spyglassOverlayOpacity == 100) {
            original.call(graphics, texture, x, y, z, u, v, width, height, textureWidth, textureHeight);
            return;
        }
        RenderSystem.enableBlend();
        graphics.setColor(1.0F, 1.0F, 1.0F, ScreenOverlays.spyglassOpacity());
        original.call(graphics, texture, x, y, z, u, v, width, height, textureWidth, textureHeight);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    @ModifyArg(method = SPYGLASS, at = @At(value = "INVOKE", target = SCOPE_FILL), index = 6)
    private int scaleme$spyglassBarsOpacity(int color) {
        return ScreenOverlays.withOpacity(color, ScreenOverlays.spyglassOpacity());
    }
    *///?}

    //? if >=26.1 {
    @Shadow
    protected abstract void extractPortalOverlay(GuiGraphicsExtractor graphics, float alpha);

    @Shadow
    protected abstract void extractSpyglassOverlay(GuiGraphicsExtractor graphics, float scale);
    //?}

    //? if >=26.1 {
    @Unique
    private static final Identifier SCALEME$PUMPKIN_BLUR = Identifier.withDefaultNamespace("textures/misc/pumpkinblur.png");

    @Shadow
    @Final
    private static Identifier POWDER_SNOW_OUTLINE_LOCATION;

    @Shadow
    protected abstract void extractTextureOverlay(GuiGraphicsExtractor graphics, Identifier texture, float alpha);

    @Inject(method = CAMERA_OVERLAYS, at = @At("RETURN"))
    private void scaleme$previewOverlay(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        switch (ScreenOverlays.preview()) {
            case PUMPKIN -> {
                if (Minecraft.getInstance().options.getCameraType().isFirstPerson())
                    extractTextureOverlay(graphics, SCALEME$PUMPKIN_BLUR, ScreenOverlays.pumpkinOpacity());
            }
            case POWDER_SNOW ->
                    extractTextureOverlay(graphics, POWDER_SNOW_OUTLINE_LOCATION, ScreenOverlays.powderSnowOpacity());
            case PORTAL -> extractPortalOverlay(graphics, 1.0F);
            case SPYGLASS -> {
                if (Minecraft.getInstance().options.getCameraType().isFirstPerson())
                    extractSpyglassOverlay(graphics, 1.125F);
            }
            default -> {
            }
        }
    }
    //?}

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

    // The settings menu's preview: the whole HUD is moved into the preview area and, through
    // GuiGraphicsExtractorMixin, sees a screen that size, so it lays out as in a window that size. The hotbar shows
    // the items the menu shows in your hands, and the vignette is left out.
    // 26.1 renamed the HUD's render methods to extract.
    //? if >=1.21.10 {
    //? if >=26.1 {
    @WrapMethod(method = "extractRenderState")
            //?} else
    //@WrapMethod(method = "render")
    private void scaleme$extractInPreview(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> original) {
        if (!PreviewViewport.active()) {
            original.call(graphics, deltaTracker);
            return;
        }
        graphics.pose().pushMatrix();
        graphics.pose().translate(PreviewViewport.x(), PreviewViewport.y());
        PreviewViewport.setDrawingHud(true);
        try {
            original.call(graphics, deltaTracker);
        } finally {
            PreviewViewport.setDrawingHud(false);
            graphics.pose().popMatrix();
        }
    }

    @ModifyExpressionValue(
            //? if >=26.1 {
            method = "extractItemHotbar",
            //?} else
            //method = "renderItemHotbar",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getSelectedSlot()I")
    )
    private int scaleme$previewSlot(int selected) {
        return PreviewHeldItem.slot(selected);
    }

    @WrapOperation(
            //? if >=26.1 {
            method = "extractItemHotbar",
            //?} else
            //method = "renderItemHotbar",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getItem(I)Lnet/minecraft/world/item/ItemStack;")
    )
    private ItemStack scaleme$previewHotbarItem(Inventory inventory, int index, Operation<ItemStack> original) {
        return PreviewHeldItem.hotbarItem(index, original.call(inventory, index));
    }

    @WrapOperation(
            //? if >=26.1 {
            method = "extractItemHotbar",
            //?} else
            //method = "renderItemHotbar",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getOffhandItem()Lnet/minecraft/world/item/ItemStack;")
    )
    private ItemStack scaleme$previewOffHand(Player player, Operation<ItemStack> original) {
        return PreviewHeldItem.offHand(player, original.call(player));
    }

    // Stop the vignette from darkening the preview area.
    @WrapWithCondition(
            //? if >=26.2 {
            method = "extractCameraOverlays",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractVignette(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/Entity;)V")
            //?} elif >=26.1 {
            /*method = "extractCameraOverlays",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;extractVignette(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/Entity;)V")
            *///?} else {
            /*method = "renderCameraOverlays",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderVignette(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/Entity;)V")
            *///?}
    )
            //? if >=26.2 {
    private boolean scaleme$hideVignetteInPreview(Hud hud, GuiGraphicsExtractor graphics, Entity camera) {
        //?} else
        //private boolean scaleme$hideVignetteInPreview(Gui gui, GuiGraphicsExtractor graphics, Entity camera) {
        return !PreviewViewport.active();
    }
    //?}
}
