package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.EntityScales;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.duck.RenderExtrasHolder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
//?}
//? if <1.21.2 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?}

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @ModifyReturnValue(method = "shouldRender", at = @At("RETURN"))
    private boolean scaleme$hide(boolean shouldRender, Entity entity) {
        return shouldRender && !EntityScales.isHidden(entity);
    }

    //? if >=1.21.2 {
    @WrapOperation(
            method = "submit",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"
            )
    )
    private void scaleme$scaleOtherEntity(EntityRenderer<?, ?> renderer, EntityRenderState state, PoseStack poseStack,
                                          SubmitNodeCollector submitNodeCollector, CameraRenderState camera, Operation<Void> original) {
        float scale = RenderExtrasHolder.of(state).scaleme$otherScale();
        if (scale == 1.0F) {
            original.call(renderer, state, poseStack, submitNodeCollector, camera);
            return;
        }
        @SuppressWarnings("unchecked")
        Vec3 offset = ((EntityRenderer<?, EntityRenderState>) renderer).getRenderOffset(state);
        poseStack.pushPose();
        poseStack.translate(-offset.x, -offset.y, -offset.z);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(offset.x, offset.y, offset.z);
        original.call(renderer, state, poseStack, submitNodeCollector, camera);
        poseStack.popPose();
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

    // Before render states (1.21.2), other entities are scaled around the renderer's draw call here, the same way.
    @WrapOperation(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;render(Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"
            )
    )
    private void scaleme$scaleOtherEntity(EntityRenderer<Entity> renderer, Entity entity, float yaw, float partialTicks, PoseStack poseStack,
                                          MultiBufferSource buffers, int light, Operation<Void> original) {
        float scale = EntityScales.otherEntityScale(entity);
        if (scale == 1.0F) {
            original.call(renderer, entity, yaw, partialTicks, poseStack, buffers, light);
            return;
        }
        Vec3 offset = renderer.getRenderOffset(entity, partialTicks);
        poseStack.pushPose();
        poseStack.translate(-offset.x, -offset.y, -offset.z);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(offset.x, offset.y, offset.z);
        original.call(renderer, entity, yaw, partialTicks, poseStack, buffers, light);
        poseStack.popPose();
    }
    *///?}
}
