package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.EntityScales;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.duck.NameTagScaleHolder;
import com.github.kdgaming0.scaleme.duck.OtherScaleHolder;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
//?} else {
/*import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.duck.StandLayoutHolder;
import com.github.kdgaming0.scaleme.util.ArmorStandNameTags;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.decoration.ArmorStand;
*///?}
//? if <1.21.2 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.phys.Vec3;
*///?}

// Before render states (1.21.2), the rider is moved through getRenderOffset.

// Before render states (1.21.2), name tags are drawn straight from the entity.
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    //? if >=1.21.2 {
    @ModifyReturnValue(
            method = "getShadowRadius(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;)F",
            at = @At("RETURN")
    )
    private float scaleme$scaleItemShadow(float radius, EntityRenderState state) {
        float scale = state instanceof ItemEntityRenderState ? EntityScales.droppedItemScale() : ((OtherScaleHolder) state).scaleme$getOtherScale();
        return scale == 1.0F ? radius : radius * scale;
    }

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("HEAD")
    )
    private void scaleme$resolveOtherScale(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo ci) {
        ((OtherScaleHolder) state).scaleme$setOtherScale(EntityScales.otherEntityScale(entity));
    }

    @ModifyReturnValue(method = "getBoundingBoxForCulling", at = @At("RETURN"))
    private AABB scaleme$scaleCullingBox(AABB box, Entity entity) {
        return EntityScales.expandCullingBox(box, entity);
    }

    // Name tag scaling
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void scaleme$resolveNameTagScale(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo ci) {
        if (state.nameTag != null && EntityScales.isNameTagTooFar(entity)) {
            state.nameTag = null;
            // The score line moved here from the player's state in 26.1; AvatarRendererMixin clears it before.
            //? if >=26.1
            state.scoreText = null;
        }
        ((NameTagScaleHolder) state).scaleme$setNameTagScale(EntityScales.nameTagScale(entity) * EntityScales.distanceTagScale(entity));
    }

    // A rider on a resized mob is drawn at the mob's scaled seat. Vanilla resets passengerOffset every extraction.
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void scaleme$raiseRider(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo ci) {
        Vec3 seat = EntityScales.seatOffset(entity);
        if (seat != Vec3.ZERO)
            state.passengerOffset = state.passengerOffset == null ? seat : state.passengerOffset.add(seat);
    }

    // Wrapped at the call site because AvatarRenderer overrides the target and, before 26.1, doesn't call super.
    // Suppressed because the Minecraft Development plugin flags this valid handler, it matches the target's erased descriptor.
    @SuppressWarnings({"MixinExtrasOperationParameters"})
    @WrapOperation(
            method = "submit",
            at = @At(
                    value = "INVOKE",
                    // submitNameTag became submitNameDisplay in 26.1.
                    //? if >=26.1 {
                    target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"
                    //?} else
                    //target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submitNameTag(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"
            )
    )
    private void scaleme$applyNameTagScale(EntityRenderer<?, ?> renderer, EntityRenderState state, PoseStack poseStack,
                                           SubmitNodeCollector submitNodeCollector, CameraRenderState camera, Operation<Void> original) {
        float scale = ((NameTagScaleHolder) state).scaleme$getNameTagScale();
        // The whole renderer is already scaled for other entities, so the tag undoes that size, and its height unless
        // it should move with the scale.
        float otherScale = ((OtherScaleHolder) state).scaleme$getOtherScale();
        scale /= otherScale;
        Vec3 a = state.nameTagAttachment;
        if (scale == 1.0F && otherScale == 1.0F || a == null) {
            original.call(renderer, state, poseStack, submitNodeCollector, camera);
            return;
        }

        poseStack.pushPose();
        if (otherScale != 1.0F && !ScaleMeConfig.moveNameTagWithScale) poseStack.translate(0.0D, a.y * (1.0D / otherScale - 1.0D), 0.0D);
        poseStack.translate(a.x, a.y, a.z);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-a.x, -a.y, -a.z);

        original.call(renderer, state, poseStack, submitNodeCollector, camera);
        poseStack.popPose();
    }
    //?} else {
    /*@ModifyExpressionValue(
            method = "shouldRender",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;getBoundingBoxForCulling()Lnet/minecraft/world/phys/AABB;",
                    ordinal = 0
            )
    )
    private AABB scaleme$scaleCullingBox(AABB box, @Local(argsOnly = true) Entity entity) {
        return EntityScales.expandCullingBox(box, entity);
    }

    @ModifyExpressionValue(
            method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;shouldShowName(Lnet/minecraft/world/entity/Entity;)Z")
    )
    private boolean scaleme$hideFarNameTag(boolean shown, @Local(argsOnly = true) Entity entity) {
        return shown && !EntityScales.isNameTagTooFar(entity);
    }

    @Inject(
            method = "renderNameTag(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",
                    shift = At.Shift.AFTER,
                    ordinal = 0
            )
    )
    private void scaleme$placeNameTag(CallbackInfo ci, @Local(argsOnly = true) Entity entity, @Local(argsOnly = true) PoseStack poseStack) {
        float tagScale = EntityScales.nameTagScale(entity);
        double yOffset = EntityScales.nameTagYOffset(entity);

        if (entity instanceof ArmorStand stand) {
            StandLayoutHolder.Layout layout = ArmorStandNameTags.resolve(stand);
            if (layout != null) {
                tagScale = layout.tagScale;
                yOffset = layout.tagYOffset;
            }
        }

        // Other entities are drawn scaled as a whole, so the tag undoes that size, and its height unless it should move.
        float otherScale = EntityScales.otherEntityScale(entity);
        if (otherScale != 1.0F) {
            tagScale /= otherScale;
            if (!ScaleMeConfig.moveNameTagWithScale) yOffset += entity.getBbHeight() * (1.0D / otherScale - 1.0D);
        }

        if (yOffset != 0.0D) {
            poseStack.translate(0.0D, yOffset, 0.0D);
        }

        if (tagScale != 1.0F) {
            double pivot = entity.getBbHeight();
            poseStack.translate(0.0D, pivot, 0.0D);
            poseStack.scale(tagScale, tagScale, tagScale);
            poseStack.translate(0.0D, -pivot, 0.0D);
        }
    }
    *///?}

    // Before render states (1.21.2), a rider on a resized mob is moved to the mob's scaled seat here.
    //? if <1.21.2 {
    /*@ModifyReturnValue(method = "getRenderOffset", at = @At("RETURN"))
    private Vec3 scaleme$raiseRider(Vec3 offset, Entity entity, float partialTicks) {
        Vec3 seat = EntityScales.seatOffset(entity);
        return seat == Vec3.ZERO ? offset : offset.add(seat);
    }
    *///?}
}
