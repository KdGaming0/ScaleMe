package com.github.kdgaming0.scaleme.mixin;

//? if <1.21.2
//import com.github.kdgaming0.scaleme.util.EntityScales;

import com.github.kdgaming0.scaleme.util.InventoryModels;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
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
//?}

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
    private static float scaleme$size(float size, @Local(argsOnly = true, ordinal = 0) int left, @Local(argsOnly = true, ordinal = 1) int top,
                                      @Local(argsOnly = true, ordinal = 2) int right, @Local(argsOnly = true, ordinal = 3) int bottom,
                                      @Local(argsOnly = true, ordinal = 1) float offsetY, @Local(argsOnly = true) Entity entity,
                                      @Share("tagLayout") LocalRef<InventoryModels.TagLayout> tagLayout) {
        if (!(entity instanceof LivingEntity living)) return size;
        InventoryModels.TagLayout layout = InventoryModels.layout(living, right - left, size);
        tagLayout.set(layout);
        return InventoryModels.size(living, size, bottom - top, offsetY, layout);
    }

    @ModifyVariable(
            method = "extractEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIFFLnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 1
    )
    private static float scaleme$offsetY(float offsetY, @Local(argsOnly = true, ordinal = 0) float size,
                                         @Share("tagLayout") LocalRef<InventoryModels.TagLayout> tagLayout) {
        return InventoryModels.offsetY(offsetY, size, tagLayout.get());
    }

    @Inject(
            method = "extractEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIFFLnet/minecraft/world/entity/Entity;)V",
            at = @At("TAIL")
    )
    private static void scaleme$drawNameTag(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, float size,
                                            float offsetY, Entity entity, CallbackInfo ci,
                                            @Share("tagLayout") LocalRef<InventoryModels.TagLayout> tagLayout) {
        if (entity instanceof LivingEntity living) {
            InventoryModels.drawOwnNameTag(graphics, x0, y0, x1, y1, size, offsetY, living, tagLayout.get());
        }
    }
    //?} elif >=1.21 {
    /*//? if >=26.1 {
    @ModifyVariable(method = "extractEntityInInventoryFollowsMouse", at = @At("HEAD"), argsOnly = true, ordinal = 4)
    //?} else {
    /^@ModifyVariable(method = "renderEntityInInventoryFollowsMouse", at = @At("HEAD"), argsOnly = true, ordinal = 4)
    ^///?}
    private static int scaleme$size(int size, @Local(argsOnly = true, ordinal = 0) int left, @Local(argsOnly = true, ordinal = 1) int top,
                                    @Local(argsOnly = true, ordinal = 2) int right, @Local(argsOnly = true, ordinal = 3) int bottom,
                                    @Local(argsOnly = true, ordinal = 0) float offsetY, @Local(argsOnly = true) LivingEntity entity,
                                    @Share("tagLayout") LocalRef<InventoryModels.TagLayout> tagLayout) {
        InventoryModels.TagLayout layout = InventoryModels.layout(entity, right - left, size);
        tagLayout.set(layout);
        return Math.max(1, (int) InventoryModels.size(entity, size, bottom - top, offsetY, layout));
    }

    //? if >=26.1 {
    @ModifyVariable(method = "extractEntityInInventoryFollowsMouse", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    //?} else {
    /^@ModifyVariable(method = "renderEntityInInventoryFollowsMouse", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    ^///?}
    private static float scaleme$offsetY(float offsetY, @Local(argsOnly = true, ordinal = 4) int size,
                                         @Share("tagLayout") LocalRef<InventoryModels.TagLayout> tagLayout) {
        return InventoryModels.offsetY(offsetY, size, tagLayout.get());
    }

    //? if >=26.1 {
    @Inject(method = "extractEntityInInventoryFollowsMouse", at = @At("TAIL"))
    //?} else {
    /^@Inject(method = "renderEntityInInventoryFollowsMouse", at = @At("TAIL"))
    ^///?}
    private static void scaleme$drawNameTag(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int size,
                                            float offsetY, float mouseX, float mouseY, LivingEntity entity, CallbackInfo ci,
                                            @Share("tagLayout") LocalRef<InventoryModels.TagLayout> tagLayout) {
        InventoryModels.drawOwnNameTag(graphics, x0, y0, x1, y1, size, offsetY, entity, tagLayout.get());
    }
    *///?} else {
    /*@ModifyVariable(method = "renderEntityInInventoryFollowsMouse", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private static int scaleme$size(int size, @Local(argsOnly = true) LivingEntity entity,
                                    @Share("tagLayout") LocalRef<InventoryModels.TagLayout> tagLayout) {
        InventoryModels.TagLayout layout = InventoryModels.layout(entity, size);
        tagLayout.set(layout);
        return Math.max(1, (int) InventoryModels.size(entity, size, layout));
    }

    @Inject(method = "renderEntityInInventoryFollowsMouse", at = @At("TAIL"))
    private static void scaleme$drawNameTag(GuiGraphicsExtractor graphics, int x, int y, int size, float mouseX, float mouseY,
                                            LivingEntity entity, CallbackInfo ci,
                                            @Share("tagLayout") LocalRef<InventoryModels.TagLayout> tagLayout) {
        InventoryModels.drawOwnNameTag(graphics, x, y, size, entity, tagLayout.get());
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
        InventoryModels.clearOwnNameTag(entity, state);
        return state;
    }
    //?} else {
    /*@Inject(method = "renderEntityInInventory", at = @At("HEAD"))
    private static void scaleme$startInventoryDraw(CallbackInfo ci) {
        InventoryModels.startDrawing();
    }

    @Inject(method = "renderEntityInInventory", at = @At("RETURN"))
    private static void scaleme$endInventoryDraw(CallbackInfo ci) {
        InventoryModels.endDrawing();
    }

    @Inject(
            method = "renderEntityInInventory",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Lighting;setupForEntityInInventory()V")
    )
    private static void scaleme$normalModel(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics, @Local(argsOnly = true) LivingEntity entity) {
        float scale = 1.0F / EntityScales.modelScale(entity);
        if (scale != 1.0F) graphics.pose().scale(scale, scale, scale);
    }
    *///?}
}
