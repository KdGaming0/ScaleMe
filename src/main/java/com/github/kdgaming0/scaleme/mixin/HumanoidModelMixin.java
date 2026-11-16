package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.SwordBlocking;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.duck.RenderExtrasHolder;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
//?} else
//import net.minecraft.world.entity.LivingEntity;

// Gives your own arm 1.8's sword block pose in third person. The swing is added after this, as in 1.8.
// The pose methods' arguments differ between versions, so they are matched by name.
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Shadow
    @Final
    public ModelPart rightArm;

    @Shadow
    @Final
    public ModelPart leftArm;

    //? if >=1.21.2 {
    @Inject(method = "poseRightArm", at = @At("HEAD"))
    private void scaleme$rememberRightArm(CallbackInfo ci, @Local(argsOnly = true) HumanoidRenderState state) {
        if (scaleme$blocks(state, HumanoidArm.RIGHT)) SwordBlocking.rememberArm(rightArm);
    }

    @Inject(method = "poseRightArm", at = @At("TAIL"))
    private void scaleme$blockRightArm(CallbackInfo ci, @Local(argsOnly = true) HumanoidRenderState state) {
        if (scaleme$blocks(state, HumanoidArm.RIGHT)) SwordBlocking.poseArm(rightArm, HumanoidArm.RIGHT);
    }

    @Inject(method = "poseLeftArm", at = @At("HEAD"))
    private void scaleme$rememberLeftArm(CallbackInfo ci, @Local(argsOnly = true) HumanoidRenderState state) {
        if (scaleme$blocks(state, HumanoidArm.LEFT)) SwordBlocking.rememberArm(leftArm);
    }

    @Inject(method = "poseLeftArm", at = @At("TAIL"))
    private void scaleme$blockLeftArm(CallbackInfo ci, @Local(argsOnly = true) HumanoidRenderState state) {
        if (scaleme$blocks(state, HumanoidArm.LEFT)) SwordBlocking.poseArm(leftArm, HumanoidArm.LEFT);
    }

    @Unique
    private static boolean scaleme$blocks(HumanoidRenderState state, HumanoidArm arm) {
        return state.mainArm == arm && RenderExtrasHolder.of(state).scaleme$swordBlocking();
    }
    //?} else {
    /*@Inject(method = "poseRightArm", at = @At("HEAD"))
    private void scaleme$rememberRightArm(CallbackInfo ci, @Local(argsOnly = true) LivingEntity entity) {
        if (scaleme$blocks(entity, HumanoidArm.RIGHT)) SwordBlocking.rememberArm(rightArm);
    }

    @Inject(method = "poseRightArm", at = @At("TAIL"))
    private void scaleme$blockRightArm(CallbackInfo ci, @Local(argsOnly = true) LivingEntity entity) {
        if (scaleme$blocks(entity, HumanoidArm.RIGHT)) SwordBlocking.poseArm(rightArm, HumanoidArm.RIGHT);
    }

    @Inject(method = "poseLeftArm", at = @At("HEAD"))
    private void scaleme$rememberLeftArm(CallbackInfo ci, @Local(argsOnly = true) LivingEntity entity) {
        if (scaleme$blocks(entity, HumanoidArm.LEFT)) SwordBlocking.rememberArm(leftArm);
    }

    @Inject(method = "poseLeftArm", at = @At("TAIL"))
    private void scaleme$blockLeftArm(CallbackInfo ci, @Local(argsOnly = true) LivingEntity entity) {
        if (scaleme$blocks(entity, HumanoidArm.LEFT)) SwordBlocking.poseArm(leftArm, HumanoidArm.LEFT);
    }

    @Unique
    private static boolean scaleme$blocks(LivingEntity entity, HumanoidArm arm) {
        return entity.getMainArm() == arm && SwordBlocking.thirdPerson(entity);
    }
    *///?}
}
