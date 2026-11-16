package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.EntityScales;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
// Render states arrived in 1.21.2; before, the renderer draws from the entity.
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.duck.RenderExtrasHolder;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else
//import net.minecraft.client.renderer.MultiBufferSource;

// The dragon isn't drawn by LivingEntityRenderer and its state has no scale, so it is scaled here.
@Mixin(EnderDragonRenderer.class)
public abstract class EnderDragonRendererMixin {
    // From 1.21.2 the scale is resolved during extraction and applied at submit; before, both happen in render.
    //? if >=1.21.2 {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/boss/enderdragon/EnderDragon;Lnet/minecraft/client/renderer/entity/state/EnderDragonRenderState;F)V",
            at = @At("TAIL")
    )
    private void scaleme$resolveScale(EnderDragon entity, EnderDragonRenderState state, float partialTicks, CallbackInfo ci) {
        float scale = EntityScales.mobScale(entity);
        RenderExtrasHolder.of(state).scaleme$setModelScale(scale);
        if (scale != 1.0F && state.nameTagAttachment != null && ScaleMeConfig.moveNameTagWithScale) {
            state.nameTagAttachment = state.nameTagAttachment.scale(scale);
        }
    }

    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/EnderDragonRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER)
    )
    private void scaleme$applyScale(EnderDragonRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                                    CameraRenderState camera, CallbackInfo ci) {
        float scale = RenderExtrasHolder.of(state).scaleme$modelScale();
        if (scale != 1.0F) poseStack.scale(scale, scale, scale);
    }
    //?} else {
    /*@Inject(
            method = "render(Lnet/minecraft/world/entity/boss/enderdragon/EnderDragon;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER)
    )
    private void scaleme$applyScale(EnderDragon entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers,
                                    int light, CallbackInfo ci) {
        float scale = EntityScales.mobScale(entity);
        if (scale != 1.0F) poseStack.scale(scale, scale, scale);
    }
    *///?}
}
