package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import com.github.kdgaming0.scaleme.preview.PreviewHeldItem;
import com.github.kdgaming0.scaleme.preview.PreviewViewport;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=26.1 {
import com.github.kdgaming0.scaleme.util.ScreenOverlays;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}
//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else
//import net.minecraft.client.gui.Gui;
//? if neoforge {
/*import com.github.kdgaming0.scaleme.util.Screens;
*///?}

// The settings menu's hooks into the HUD: the overlay it fakes, and the HUD moved into the preview area.
//? if >=26.2 {
@Mixin(Hud.class)
//?} else
//@Mixin(Gui.class)
public abstract class PreviewHudMixin {
    //? if >=26.1 {
    @Shadow
    protected abstract void extractPortalOverlay(GuiGraphicsExtractor graphics, float alpha);

    @Shadow
    protected abstract void extractSpyglassOverlay(GuiGraphicsExtractor graphics, float scale);

    @Unique
    private static final Identifier SCALEME$PUMPKIN_BLUR = Identifier.withDefaultNamespace("textures/misc/pumpkinblur.png");

    @Shadow
    @Final
    private static Identifier POWDER_SNOW_OUTLINE_LOCATION;

    @Shadow
    protected abstract void extractTextureOverlay(GuiGraphicsExtractor graphics, Identifier texture, float alpha);

    @CompatHook(MenuPreview.OVERLAY_HOOK)
    @Inject(require = 0, method = "extractCameraOverlays", at = @At("RETURN"))
    private void scaleme$previewOverlay(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        switch (MenuPreview.overlay()) {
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

    // The settings menu's preview: the whole HUD is moved into the preview area and, through
    // GuiGraphicsExtractorMixin, sees a screen that size, so it lays out as in a window that size. The hotbar shows
    // the items the menu shows in your hands, and the vignette is left out.
    // 26.1 renamed the HUD's render methods to extract.
    @CompatHook(MenuPreview.HUD_HOOK)
            //? if >=26.1 {
    @WrapMethod(require = 0, method = "extractRenderState")
            //?} else
    //@WrapMethod(require = 0, method = "render")
    private void scaleme$extractInPreview(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> original) {
        if (!PreviewViewport.active()) {
            original.call(graphics, deltaTracker);
            return;
        }
        graphics.pose().pushMatrix();
        graphics.pose().translate(PreviewViewport.x(), PreviewViewport.y());
        PreviewViewport.setDrawingHud(true);
        try {
            //? if neoforge {
            /*scaleme$extractPreviewParts(graphics, deltaTracker);
            *///?} else
            original.call(graphics, deltaTracker);
        } finally {
            PreviewViewport.setDrawingHud(false);
            graphics.pose().popMatrix();
        }
    }

    //? if neoforge {
    /*@Shadow
    public int leftHeight;

    @Shadow
    public int rightHeight;

    @Shadow
    protected abstract void updateContextualBarRenderer();

    @Shadow
    protected abstract void extractCameraOverlays(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);

    @Shadow
    protected abstract void extractCrosshair(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);

    @Shadow
    protected abstract void extractHotbar(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);

    @Shadow
    protected abstract void extractHealthLevel(GuiGraphicsExtractor graphics);

    @Shadow
    protected abstract void extractArmorLevel(GuiGraphicsExtractor graphics);

    @Shadow
    protected abstract void extractFoodLevel(GuiGraphicsExtractor graphics);

    @Shadow
    protected abstract void extractVehicleHealth(GuiGraphicsExtractor graphics);

    @Shadow
    protected abstract void extractAirLevel(GuiGraphicsExtractor graphics);

    @Shadow
    protected abstract void extractContextualInfoBarBackground(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);

    @Shadow
    protected abstract void extractExperienceLevel(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);

    @Shadow
    protected abstract void extractContextualInfoBar(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);

    @Shadow
    protected abstract void maybeExtractSelectedItemName(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);

    @Shadow
    protected abstract void maybeExtractSpectatorTooltip(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);

    // NeoForge draws the HUD as named layers that mods add to or replace, with events around each. The preview draws
    // only vanilla's own layers that the Hand and View tabs need, in NeoForge's order (Hud.registerVanillaLayers).
    @Unique
    private void scaleme$extractPreviewParts(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        //? if >=26.2
        minecraft.gameRenderer.gameRenderState().guiRenderState.isHudHidden = Screens.hudHidden();
        if (Screens.hudHidden()) return;

        leftHeight = 39;
        rightHeight = 39;
        updateContextualBarRenderer();
        extractCameraOverlays(graphics, deltaTracker);
        extractCrosshair(graphics, deltaTracker);
        graphics.nextStratum();
        extractHotbar(graphics, deltaTracker);
        boolean survival = minecraft.gameMode != null && minecraft.gameMode.canHurtPlayer();
        if (survival) {
            extractHealthLevel(graphics);
            extractArmorLevel(graphics);
            extractFoodLevel(graphics);
        }
        extractVehicleHealth(graphics);
        if (survival) extractAirLevel(graphics);
        extractContextualInfoBarBackground(graphics, deltaTracker);
        extractExperienceLevel(graphics, deltaTracker);
        extractContextualInfoBar(graphics, deltaTracker);
        maybeExtractSelectedItemName(graphics, deltaTracker);
        maybeExtractSpectatorTooltip(graphics, deltaTracker);
    }
    *///?}

    @CompatHook(MenuPreview.HUD_HOOK)
    @ModifyExpressionValue(require = 0,
            //? if >=26.1 {
            method = "extractItemHotbar",
            //?} else
            //method = "renderItemHotbar",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getSelectedSlot()I")
    )
    private int scaleme$previewSlot(int selected) {
        return PreviewHeldItem.slot(selected);
    }

    @CompatHook(MenuPreview.HUD_HOOK)
    @WrapOperation(require = 0,
            //? if >=26.1 {
            method = "extractItemHotbar",
            //?} else
            //method = "renderItemHotbar",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getItem(I)Lnet/minecraft/world/item/ItemStack;")
    )
    private ItemStack scaleme$previewHotbarItem(Inventory inventory, int index, Operation<ItemStack> original) {
        return PreviewHeldItem.hotbarItem(index, original.call(inventory, index));
    }

    @CompatHook(MenuPreview.HUD_HOOK)
    @WrapOperation(require = 0,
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
    @CompatHook(MenuPreview.HUD_HOOK)
    @WrapWithCondition(require = 0,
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
}
