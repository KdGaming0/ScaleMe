package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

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
        if (!ScaleMeConfig.showOwnNameTag) return cameraEntity;

        Minecraft minecraft = Minecraft.getInstance();
        if (cameraEntity != minecraft.player || minecraft.options.getCameraType().isFirstPerson()) return cameraEntity;

        return null;
    }
}