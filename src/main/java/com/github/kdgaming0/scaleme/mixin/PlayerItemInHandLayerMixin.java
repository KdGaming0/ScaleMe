package com.github.kdgaming0.scaleme.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.duck.HeldItemScaleHolder;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?} else {
/*import com.github.kdgaming0.scaleme.util.EntityScales;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
*///?}

// A spyglass held to the eye skips ItemInHandLayer's drawing, so it is scaled here.
@Mixin(PlayerItemInHandLayer.class)
public abstract class PlayerItemInHandLayerMixin {
    //? if >=1.21.2 {
    @Inject(
            method = "renderItemHeldToEye",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V")
    )
    private void scaleme$scaleSpyglass(CallbackInfo ci, @Local(argsOnly = true) AvatarRenderState state,
                                       @Local(argsOnly = true) HumanoidArm arm, @Local(argsOnly = true) PoseStack poseStack) {
        float scale = ((HeldItemScaleHolder) state).scaleme$getHeldItemScale(arm);
        if (scale != 1.0F) poseStack.scale(scale, scale, scale);
    }
    //?} else {
    /*@Inject(
            method = "renderArmWithSpyglass",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V")
    )
    private void scaleme$scaleSpyglass(CallbackInfo ci, @Local(argsOnly = true) LivingEntity entity, @Local(argsOnly = true) ItemStack stack,
                                       @Local(argsOnly = true) HumanoidArm arm, @Local(argsOnly = true) PoseStack poseStack) {
        float scale = EntityScales.heldItemScale(entity, arm == HumanoidArm.RIGHT ? 0 : 1, stack);
        if (scale != 1.0F) poseStack.scale(scale, scale, scale);
    }
    *///?}
}
