package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.CullingBoxes;
import com.github.kdgaming0.scaleme.util.EntityScales;
import com.github.kdgaming0.scaleme.util.NameTagScales;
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
import com.github.kdgaming0.scaleme.duck.RenderExtrasHolder;
import com.github.kdgaming0.scaleme.util.EntityFacts;
import com.github.kdgaming0.scaleme.util.EntityHighlights;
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
import com.github.kdgaming0.scaleme.util.ArmorStandNameTags;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.decoration.ArmorStand;
import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.util.NameTagStyle;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyArg;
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
        float scale = state instanceof ItemEntityRenderState ? EntityScales.droppedItemScale() : RenderExtrasHolder.of(state).scaleme$otherScale();
        return scale == 1.0F ? radius : radius * scale;
    }

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("HEAD")
    )
    private void scaleme$resolveOtherScale(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo ci) {
        RenderExtrasHolder.of(state).scaleme$setOtherScale(EntityScales.otherEntityScale(entity));
    }

    @ModifyReturnValue(method = "getBoundingBoxForCulling", at = @At("RETURN"))
    private AABB scaleme$scaleCullingBox(AABB box, Entity entity) {
        return CullingBoxes.expandCullingBox(box, entity);
    }

    // Name tag scaling
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void scaleme$resolveNameTagScale(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo ci) {
        if (state.nameTag != null && NameTagScales.isNameTagTooFar(entity)) {
            state.nameTag = null;
            // The score line moved here from the player's state in 26.1; AvatarRendererMixin clears it before.
            //? if >=26.1
            state.scoreText = null;
        }
        // Unnamed in-level entities have no tag to draw, so skip the scale and distance math.
        // Preview entities (not in a level) have state.nameTag set after extractRenderState.
        //? if >=26.1 {
        boolean hasTag = state.nameTag != null || state.scoreText != null;
        //?} else
        //boolean hasTag = state.nameTag != null;
        float tagScale = hasTag || !EntityFacts.isInLevel(entity)
                ? NameTagScales.nameTagScale(entity) * NameTagScales.distanceTagScale(entity) : 1.0F;
        RenderExtrasHolder.of(state).scaleme$setNameTagScale(tagScale);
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

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void scaleme$applyHighlight(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo ci) {
        if (state.outlineColor != EntityRenderState.NO_OUTLINE) return;
        int color = EntityHighlights.outlineColor(entity);
        if (color != 0) state.outlineColor = color;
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
        //? if >=26.1 {
        if (state.nameTag == null && state.scoreText == null) {
            original.call(renderer, state, poseStack, submitNodeCollector, camera);
            return;
        }
        //?} else {
        /*if (state.nameTag == null) {
            original.call(renderer, state, poseStack, submitNodeCollector, camera);
            return;
        }
        *///?}
        RenderExtrasHolder extras = RenderExtrasHolder.of(state);
        float scale = extras.scaleme$nameTagScale();
        // The whole renderer is already scaled for other entities, so the tag undoes that size, and its height unless
        // it should move with the scale.
        float otherScale = extras.scaleme$otherScale();
        scale /= otherScale;
        Vec3 a = state.nameTagAttachment;
        if (scale == 1.0F && otherScale == 1.0F || a == null) {
            original.call(renderer, state, poseStack, submitNodeCollector, camera);
            return;
        }

        poseStack.pushPose();
        if (otherScale != 1.0F && !ScaleMeConfig.moveNameTagWithScale)
            poseStack.translate(0.0D, a.y * (1.0D / otherScale - 1.0D), 0.0D);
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
        return CullingBoxes.expandCullingBox(box, entity);
    }

    @ModifyExpressionValue(
            method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;shouldShowName(Lnet/minecraft/world/entity/Entity;)Z")
    )
    private boolean scaleme$hideFarNameTag(boolean shown, @Local(argsOnly = true) Entity entity) {
        return shown && !NameTagScales.isNameTagTooFar(entity);
    }

    @Unique
    private static final String NAME_TAG = "renderNameTag(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V";
    @Unique
    private static final String DRAW = "Lnet/minecraft/client/gui/Font;drawInBatch(Lnet/minecraft/network/chat/Component;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I";

    @Inject(
            method = NAME_TAG,
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",
                    shift = At.Shift.AFTER,
                    ordinal = 0
            )
    )
    private void scaleme$placeNameTag(CallbackInfo ci, @Local(argsOnly = true) Entity entity, @Local(argsOnly = true) PoseStack poseStack) {
        float tagScale = NameTagScales.nameTagScale(entity);
        double yOffset = NameTagScales.nameTagYOffset(entity);

        if (entity instanceof ArmorStand stand) {
            ArmorStandNameTags.Layout layout = ArmorStandNameTags.resolve(stand);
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

    @CompatHook(HookFeatures.NAME_TAG_BACKGROUND)
    @ModifyExpressionValue(method = NAME_TAG, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Options;getBackgroundOpacity(F)F"), require = 0)
    private float scaleme$backgroundOpacity(float opacity) {
        return NameTagStyle.backgroundOpacity(opacity);
    }

    @CompatHook(HookFeatures.NAME_TAGS_THROUGH_WALLS)
    @ModifyArg(method = NAME_TAG, at = @At(value = "INVOKE", target = DRAW, ordinal = 0), index = 7, require = 0)
    private Font.DisplayMode scaleme$throughWalls(Font.DisplayMode mode) {
        return NameTagStyle.throughWalls() ? mode : Font.DisplayMode.NORMAL;
    }

    @CompatHook(HookFeatures.NAME_TAG_SHADOW)
    @WrapOperation(method = NAME_TAG, at = @At(value = "INVOKE", target = DRAW, ordinal = 1), require = 0)
    private int scaleme$shadow(Font font, Component text, float x, float y, int color, boolean shadow, Matrix4f pose,
                               MultiBufferSource buffers, Font.DisplayMode mode, int background, int light, Operation<Integer> original) {
        return original.call(font, text, x, y, color, shadow || NameTagStyle.shadow(color), pose, buffers, mode, background, light);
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
