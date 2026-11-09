package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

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
