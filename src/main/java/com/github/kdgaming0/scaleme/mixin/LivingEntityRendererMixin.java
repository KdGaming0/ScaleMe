package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.EntityScales;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
// Render states arrived in 1.21.2; before, the renderer draws from the entity.
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.util.NameTagScales;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
*///?}

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @ModifyExpressionValue(
            //? if >=1.21.2 {
            method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z",
            //?} else
            //method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getCameraEntity()Lnet/minecraft/world/entity/Entity;")
    )
    private Entity scaleme$showOwnNameTag(Entity cameraEntity) {
        if (!ScaleMeConfig.modEnabled || !ScaleMeConfig.showOwnNameTag) return cameraEntity;

        Minecraft minecraft = Minecraft.getInstance();
        if (cameraEntity != minecraft.player || minecraft.options.getCameraType().isFirstPerson()) return cameraEntity;

        return null;
    }

    //? if >=1.21.2 {
    // Players and mobs. Scaled where vanilla reads the size, not on the state afterwards: Lunar Client's fast entity state
    // option keeps a state for several frames, so multiplying the state's scale would add up.
    @ModifyExpressionValue(
            method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getScale()F")
    )
    private float scaleme$scaleModel(float scale, @Local(argsOnly = true) LivingEntity entity) {
        return scale * EntityScales.modelScale(entity);
    }

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void scaleme$moveMobNameTag(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
        if (state.nameTag == null || !(entity instanceof Mob mob)) return;
        state.nameTagAttachment = NameTagScales.followModel(state.nameTagAttachment, EntityScales.mobScale(mob));
    }
    //?} else {
    /*// Before render states, the model is scaled at its feet before its own rotations and scale.
    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER)
    )
    private void scaleme$scaleMob(LivingEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers,
                                  int light, CallbackInfo ci) {
        if (!(entity instanceof Mob mob)) return;
        float scale = EntityScales.mobScale(mob);
        if (scale != 1.0F) poseStack.scale(scale, scale, scale);
    }
    *///?}
}
