package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.DroppedItemPhysics;
import com.github.kdgaming0.scaleme.util.EntityScales;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.github.kdgaming0.scaleme.util.NameTagScales;

//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.duck.RenderExtrasHolder;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
//?} else {
/*import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Shadow;
*///?}
//? if <1.21
//import net.minecraft.world.item.ItemStack;
//? if >=26.3 {
import com.mojang.math.Axis;
//?} else
//import org.joml.Quaternionfc;

// Only 1.20.1's getRenderAmount takes the stack.
// PoseStack.rotate(Axis, float) was added in 26.3. Before, the item is turned with mulPose.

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
        RenderExtrasHolder extras = RenderExtrasHolder.of(state);
        extras.scaleme$setOnGround(DroppedItemPhysics.resting(entity));
        extras.scaleme$setRestAngle(entity.bobOffs);
        DroppedItemPhysics.raiseNameTag(entity, state);
    }

    @Unique
    private static final String SUBMIT = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V";

    // Mth.sin takes a double from 1.21.11.
    //? if >=1.21.11 {
    @Unique
    private static final String SIN = "Lnet/minecraft/util/Mth;sin(D)F";
    //?} else {
    /*@Unique
    private static final String SIN = "Lnet/minecraft/util/Mth;sin(F)F";
    *///?}

    @ModifyExpressionValue(method = SUBMIT, at = @At(value = "INVOKE", target = SIN))
    private float scaleme$bob(float wave, @Local(argsOnly = true) ItemEntityRenderState state) {
        return DroppedItemPhysics.bobWave(state, wave);
    }

    @WrapOperation(method = SUBMIT, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
    private void scaleme$raise(PoseStack poseStack, float xo, float yo, float zo, Operation<Void> original,
                               @Local(argsOnly = true) ItemEntityRenderState state, @Local AABB bounds) {
        if (DroppedItemPhysics.liesFlat(state)) {
            DroppedItemPhysics.raise(poseStack, bounds, state.count);
        } else {
            original.call(poseStack, xo, yo, zo);
        }
    }

    @WrapOperation(method = SUBMIT, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;getSpin(FF)F"))
    private float scaleme$spin(float ageInTicks, float bobOffset, Operation<Float> original,
                               @Local(argsOnly = true) ItemEntityRenderState state) {
        if (DroppedItemPhysics.keepsDirection(state)) return DroppedItemPhysics.restAngle(state);
        return original.call(DroppedItemPhysics.spinAge(ageInTicks), DroppedItemPhysics.restAngle(state));
    }

    //? if >=26.3 {
    @WrapOperation(method = SUBMIT, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;rotate(Lcom/mojang/math/Axis;F)V"))
    private void scaleme$layDown(PoseStack poseStack, Axis axis, float angle, Operation<Void> original,
                                 @Local(argsOnly = true) ItemEntityRenderState state, @Local AABB bounds) {
        original.call(poseStack, axis, angle);
        if (DroppedItemPhysics.liesFlat(state)) DroppedItemPhysics.layDown(poseStack, bounds);
    }
    //?} else {
    /*@WrapOperation(method = SUBMIT, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionfc;)V"))
    private void scaleme$layDown(PoseStack poseStack, Quaternionfc rotation, Operation<Void> original,
                                 @Local(argsOnly = true) ItemEntityRenderState state, @Local AABB bounds) {
        original.call(poseStack, rotation);
        if (DroppedItemPhysics.liesFlat(state)) DroppedItemPhysics.layDown(poseStack, bounds);
    }
    *///?}

    @WrapOperation(
            method = SUBMIT,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemEntityRenderer;submitMultipleFromCount(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/ItemClusterRenderState;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/phys/AABB;)V"
            )
    )
    private void scaleme$drawCluster(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, ItemClusterRenderState cluster,
                                     RandomSource random, AABB modelBoundingBox, Operation<Void> original,
                                     @Local(argsOnly = true) ItemEntityRenderState state) {
        DroppedItemPhysics.startCluster(state);
        try {
            original.call(poseStack, submitNodeCollector, lightCoords, cluster, random, modelBoundingBox);
        } finally {
            DroppedItemPhysics.endCluster();
        }
    }

    @ModifyArg(
            method = "submitMultipleFromCount(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/ItemClusterRenderState;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/phys/AABB;)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0),
            index = 1
    )
    private static float scaleme$clusterOffsetY(float y) {
        return DroppedItemPhysics.clusterOffsetY(y);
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
        float scale = ScaleMeConfig.modEnabled ? ScaleMeConfig.droppedItemScale : 1.0F;
        if (scale != 1.0F) {
            poseStack.scale(scale, scale, scale);
        }
    }

    @Unique
    private static final String RENDER = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    @Unique
    private AABB scaleme$lyingBounds;

    // Vanilla's count of drawn copies. 1.21 made it static, taking the stack size.
    //? if >=1.21 {
    @Shadow
    private static int getRenderedAmount(int count) {
        throw new AssertionError();
    }
    //?} else {
    /^@Shadow
    protected abstract int getRenderAmount(ItemStack stack);
    ^///?}

    @WrapMethod(method = RENDER)
    private void scaleme$drawCluster(ItemEntity entity, float yaw, float partialTicks, PoseStack poseStack,
                                     MultiBufferSource bufferSource, int packedLight, Operation<Void> original) {
        DroppedItemPhysics.startCluster(DroppedItemPhysics.liesFlat(DroppedItemPhysics.resting(entity)));
        try {
            original.call(entity, yaw, partialTicks, poseStack, bufferSource, packedLight);
        } finally {
            DroppedItemPhysics.endCluster();
        }
    }

    @ModifyExpressionValue(method = RENDER, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;sin(F)F"))
    private float scaleme$bob(float wave) {
        return DroppedItemPhysics.bobWave(DroppedItemPhysics.drawingFlat(), wave);
    }

    // Also records how high the item reaches, for its name tag. Vanilla's y is the bob plus a quarter of the ground
    // model's height, and the model reaches three quarters above that.
    @WrapOperation(method = RENDER, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0))
    private void scaleme$raise(PoseStack poseStack, float x, float y, float z, Operation<Void> original,
                               @Local(argsOnly = true) ItemEntity entity, @Local BakedModel model) {
        ItemTransform ground = model.getTransforms().getTransform(ItemDisplayContext.GROUND);
        if (!DroppedItemPhysics.drawingFlat()) {
            NameTagScales.setItemTop(y + 0.5F * ground.scale.y() + ground.translation.y());
            original.call(poseStack, x, y, z);
            return;
        }

        //? if >=1.21 {
        int count = getRenderedAmount(entity.getItem().getCount());
        //?} else
        //int count = getRenderAmount(entity.getItem());
        scaleme$lyingBounds = DroppedItemPhysics.groundBounds(ground, model.isGui3d());
        NameTagScales.setItemTop(DroppedItemPhysics.lyingTop(scaleme$lyingBounds, count));
        DroppedItemPhysics.raise(poseStack, scaleme$lyingBounds, count);
    }

    // Vanilla's getSpin is (age + partialTicks) / 20 + bobOffs.
    @WrapOperation(method = RENDER, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;getSpin(F)F"))
    private float scaleme$spin(ItemEntity entity, float partialTicks, Operation<Float> original) {
        if (DroppedItemPhysics.keepsDirection(DroppedItemPhysics.drawingFlat())) return entity.bobOffs;
        return DroppedItemPhysics.spinAge(entity.getAge() + partialTicks) / 20.0F + entity.bobOffs;
    }

    @WrapOperation(method = RENDER, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionf;)V"))
    private void scaleme$layDown(PoseStack poseStack, Quaternionf rotation, Operation<Void> original) {
        original.call(poseStack, rotation);
        if (DroppedItemPhysics.drawingFlat()) DroppedItemPhysics.layDown(poseStack, scaleme$lyingBounds);
    }

    // The translate that places an extra copy of a block stack at a random offset. 1.21 moved the copies into
    // renderMultipleFromCount, where it is the second translate; before, it is the third in render.
    //? if >=1.21 {
    @ModifyArg(
            method = "renderMultipleFromCount(Lnet/minecraft/client/renderer/entity/ItemRenderer;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/resources/model/BakedModel;ZLnet/minecraft/util/RandomSource;)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 1),
            index = 1
    )
    private static float scaleme$clusterOffsetY(float y) {
        return DroppedItemPhysics.clusterOffsetY(y);
    }
    //?} else {
    /^@ModifyArg(method = RENDER, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 2), index = 1)
    private float scaleme$clusterOffsetY(float y) {
        return DroppedItemPhysics.clusterOffsetY(y);
    }
    ^///?}
    *///?}
}
