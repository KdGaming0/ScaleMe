package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

//? if >=26.1
import com.github.kdgaming0.scaleme.util.HandAnimations;

@Mixin(Camera.class)
public abstract class CameraMixin {
    //? if >=26.1 {
    @Unique
    private static final String PLACE = "alignWithEntity(F)V";
    //?} elif >=1.21.11 {
    /*@Unique
    private static final String PLACE = "setup(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;ZZF)V";
    *///?} else {
    /*@Unique
    private static final String PLACE = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V";
    *///?}

    //? if >=1.21 {
    @Unique
    private static final String MAX_ZOOM = "Lnet/minecraft/client/Camera;getMaxZoom(F)F";

    @ModifyArg(method = PLACE, at = @At(value = "INVOKE", target = MAX_ZOOM))
    private float scaleme$distance(float distance) {
        return distance * ThirdPersonCamera.distance() / ThirdPersonCamera.VANILLA_DISTANCE;
    }
    //?} else {
    /*@Unique
    private static final String MAX_ZOOM = "Lnet/minecraft/client/Camera;getMaxZoom(D)D";

    @ModifyArg(method = PLACE, at = @At(value = "INVOKE", target = MAX_ZOOM))
    private double scaleme$distance(double distance) {
        return distance * ThirdPersonCamera.distance() / ThirdPersonCamera.VANILLA_DISTANCE;
    }
    *///?}

    // Camera.calculateHudFov exists since 26.1. Older versions set the hand FOV in GameRendererMixin.
    //? if >=26.1 {
    @ModifyArg(
            method = "calculateHudFov(F)F",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;modifyFovBasedOnDeathOrFluid(FF)F"),
            index = 1
    )
    private float scaleme$handFov(float baseFov) {
        return HandAnimations.handFov(baseFov);
    }
    //?}
}
