package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.EntityScales;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.duck.RenderExtrasHolder;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//?} else
//import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @ModifyReturnValue(method = "shouldRender", at = @At("RETURN"))
    private boolean scaleme$hide(boolean shouldRender, Entity entity) {
        return shouldRender && !EntityScales.isHidden(entity);
    }

    //? if >=1.21.2 {
    @Unique
    private static final String DRAW = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V";

    // Before and after the draw rather than wrapped around it: a profiler would count every entity's drawing as ours.
    @Inject(method = "submit", at = @At(value = "INVOKE", target = DRAW))
    private void scaleme$scaleOtherEntity(CallbackInfo ci, @Local(argsOnly = true) EntityRenderState state,
                                          @Local(argsOnly = true) PoseStack poseStack, @Share("scaled") LocalBooleanRef scaled) {
        float scale = RenderExtrasHolder.of(state).scaleme$otherScale();
        if (scale == 1.0F) return;
        scaled.set(true);
        Vec3 offset = ((EntityRenderDispatcher) (Object) this).getRenderer(state).getRenderOffset(state);
        poseStack.pushPose();
        poseStack.translate(-offset.x, -offset.y, -offset.z);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(offset.x, offset.y, offset.z);
    }

    @Inject(method = "submit", at = @At(value = "INVOKE", target = DRAW, shift = At.Shift.AFTER))
    private void scaleme$endOtherEntity(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack, @Share("scaled") LocalBooleanRef scaled) {
        if (scaled.get()) poseStack.popPose();
    }
    //?}

    //? if <1.21.2 {
    /*@ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;renderShadow(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/Entity;FFLnet/minecraft/world/level/LevelReader;F)V"
            ),
            index = 6
    )
    private float scaleme$scaleShadow(float radius, @Local(argsOnly = true) Entity entity) {
        return radius * EntityScales.shadowScale(entity);
    }

    @Unique
    private static final String DRAW = "Lnet/minecraft/client/renderer/entity/EntityRenderer;render(Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    // Before render states (1.21.2), other entities are scaled around the renderer's draw call here, the same way.
    @Inject(method = "render", at = @At(value = "INVOKE", target = DRAW))
    private void scaleme$scaleOtherEntity(CallbackInfo ci, @Local(argsOnly = true) Entity entity, @Local(argsOnly = true, ordinal = 1) float partialTicks,
                                          @Local(argsOnly = true) PoseStack poseStack, @Share("scaled") LocalBooleanRef scaled) {
        float scale = EntityScales.otherEntityScale(entity);
        if (scale == 1.0F) return;
        scaled.set(true);
        Vec3 offset = ((EntityRenderDispatcher) (Object) this).getRenderer(entity).getRenderOffset(entity, partialTicks);
        poseStack.pushPose();
        poseStack.translate(-offset.x, -offset.y, -offset.z);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(offset.x, offset.y, offset.z);
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = DRAW, shift = At.Shift.AFTER))
    private void scaleme$endOtherEntity(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack, @Share("scaled") LocalBooleanRef scaled) {
        if (scaled.get()) poseStack.popPose();
    }
    *///?}
}
