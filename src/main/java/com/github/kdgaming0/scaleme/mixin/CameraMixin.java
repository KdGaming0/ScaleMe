package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.util.EntityScales;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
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

    @CompatHook(HookFeatures.CAMERA_DISTANCE)
    @ModifyArg(method = PLACE, at = @At(value = "INVOKE", target = MAX_ZOOM), require = 0)
    private float scaleme$distance(float distance) {
        return distance * ThirdPersonCamera.distance() / ThirdPersonCamera.VANILLA_DISTANCE;
    }
    //?} else {
    /*@Unique
    private static final String MAX_ZOOM = "Lnet/minecraft/client/Camera;getMaxZoom(D)D";

    @CompatHook(HookFeatures.CAMERA_DISTANCE)
    @ModifyArg(method = PLACE, at = @At(value = "INVOKE", target = MAX_ZOOM), require = 0)
    private double scaleme$distance(double distance) {
        return distance * ThirdPersonCamera.distance() / ThirdPersonCamera.VANILLA_DISTANCE;
    }
    *///?}

    // Riding a resized mob, the camera rises with the scaled seat, as the rider is drawn there.
    @WrapOperation(method = PLACE, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"))
    private void scaleme$raiseSeat(Camera camera, double x, double y, double z, Operation<Void> original) {
        Entity entity = Minecraft.getInstance().getCameraEntity();
        Vec3 seat = entity == null ? Vec3.ZERO : EntityScales.seatOffset(entity);
        original.call(camera, x + seat.x, y + seat.y, z + seat.z);
    }

    // Camera.calculateHudFov exists since 26.1. Older versions set the hand FOV in GameRendererMixin.
    //? if >=26.1 {
    @ModifyArg(
            method = "calculateHudFov(F)F",
            // NeoForge 26.1 calls its own overload with a flag for the FOV setting.
            //? if neoforge && <26.2 {
            /*at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;modifyFovBasedOnDeathOrFluid(FFZ)F"),
            *///?} else
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;modifyFovBasedOnDeathOrFluid(FF)F"),
            index = 1
    )
    private float scaleme$handFov(float baseFov) {
        return HandAnimations.handFov(baseFov);
    }
    //?}
}
