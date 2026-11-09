package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.EntityScales;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.util.DroppedItemTags;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else {
/*import com.llamalad7.mixinextras.sugar.Local;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
*///?}

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
    //? if >=1.21.2 {
    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",
                    shift = At.Shift.AFTER,
                    ordinal = 0
            )
    )
    private void scaleme$scaleItem(ItemEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo ci) {
        float scale = EntityScales.droppedItemScale();
        if (scale != 1.0F) {
            poseStack.scale(scale, scale, scale);
        }
    }

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void scaleme$moveNameTag(ItemEntity entity, ItemEntityRenderState state, float partialTicks, CallbackInfo ci) {
        DroppedItemTags.raise(state);
    }
    //?} else {
    /*@Inject(
            method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",
                    shift = At.Shift.AFTER,
                    ordinal = 0
            )
    )
    private void scaleme$scaleItem(ItemEntity entity, float yaw, float partialTicks, PoseStack poseStack,
                                   MultiBufferSource bufferSource, int packedLight, CallbackInfo ci) {
        float scale = ScaleMeConfig.droppedItemScale;
        if (scale != 1.0F) {
            poseStack.scale(scale, scale, scale);
        }
    }

    // Repeats the bob and model height vanilla is about to use, so the name tag can clear the item.
    @Inject(
            method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0)
    )
    private void scaleme$trackItemTop(ItemEntity entity, float yaw, float partialTicks, PoseStack poseStack,
                                      MultiBufferSource bufferSource, int packedLight, CallbackInfo ci,
                                      @Local BakedModel model) {
        ItemTransform ground = model.getTransforms().getTransform(ItemDisplayContext.GROUND);
        float bob = Mth.sin((entity.getAge() + partialTicks) / 10.0F + entity.bobOffs) * 0.1F + 0.1F;
        EntityScales.setItemTop(bob + 0.75F * ground.scale.y() + ground.translation.y());
    }
    *///?}
}
