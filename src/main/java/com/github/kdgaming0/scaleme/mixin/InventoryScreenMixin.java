package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.InventoryModels;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
// Drawing an entity in a screen moved to EntityPortraitWidget in 26.4.
//? if >=26.4 {
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.world.entity.Entity;
//?} else {
/*import net.minecraft.client.gui.screens.inventory.InventoryScreen;
*///?}
//? if >=1.21.2 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
//?} else {
/*import com.github.kdgaming0.scaleme.util.EntityScales;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

//? if >=26.4 {
@Mixin(EntityPortraitWidget.class)
//?} else {
/*@Mixin(InventoryScreen.class)
*///?}
public abstract class InventoryScreenMixin {
    //? if >=26.4 {
    @ModifyVariable(
            method = "extractEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIFFLnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0
    )
    private static float scaleme$size(float size, @Local(argsOnly = true, ordinal = 1) int top, @Local(argsOnly = true, ordinal = 3) int bottom,
                                      @Local(argsOnly = true, ordinal = 1) float offsetY, @Local(argsOnly = true) Entity entity) {
        return entity instanceof LivingEntity living ? InventoryModels.size(living, size, bottom - top, offsetY) : size;
    }
    //?} elif >=1.21 {
    /*//? if >=26.1 {
    @ModifyVariable(method = "extractEntityInInventoryFollowsMouse", at = @At("HEAD"), argsOnly = true, ordinal = 4)
    //?} else {
    /^@ModifyVariable(method = "renderEntityInInventoryFollowsMouse", at = @At("HEAD"), argsOnly = true, ordinal = 4)
    ^///?}
    private static int scaleme$size(int size, @Local(argsOnly = true, ordinal = 1) int top, @Local(argsOnly = true, ordinal = 3) int bottom,
                                    @Local(argsOnly = true, ordinal = 0) float offsetY, @Local(argsOnly = true) LivingEntity entity) {
        return Math.max(1, (int) InventoryModels.size(entity, size, bottom - top, offsetY));
    }
    *///?} else {
    /*@ModifyVariable(method = "renderEntityInInventoryFollowsMouse", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private static int scaleme$size(int size, @Local(argsOnly = true) LivingEntity entity) {
        return Math.max(1, (int) InventoryModels.size(entity, size));
    }
    *///?}

    // Gives the model its vanilla scale back: the size above already holds it, and from 1.21.11 vanilla would divide the model's
    // height by it and draw the model off centre.
    //? if >=1.21.2 {
    @ModifyExpressionValue(
            // With the full signature, since the screen's own drawing method has the same name from 26.1.
            //? if >=26.4 {
            method = "extractRenderState(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;",
            //?} elif >=1.21.11 {
            /*method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;",
            *///?} else {
            /*method = "renderEntityInInventory",
            *///?}
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;")
    )
    //? if >=26.4 {
    private static EntityRenderState scaleme$normalModel(EntityRenderState state, @Local(argsOnly = true) Entity entity) {
    //?} else {
    /*private static EntityRenderState scaleme$normalModel(EntityRenderState state, @Local(argsOnly = true) LivingEntity entity) {
    *///?}
        if (state instanceof LivingEntityRenderState living && entity instanceof LivingEntity model) living.scale = model.getScale();
        return state;
    }
    //?} else {
    /*@Inject(
            method = "renderEntityInInventory",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Lighting;setupForEntityInInventory()V")
    )
    private static void scaleme$normalModel(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics, @Local(argsOnly = true) LivingEntity entity) {
        float scale = 1.0F / EntityScales.modelScale(entity);
        if (scale != 1.0F) graphics.pose().scale(scale, scale, scale);
    }
    *///?}
}
