package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.EntityScales;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=1.21.2 {
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?} elif >=1.21 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
*///?} else {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.world.entity.Mob;
*///?}

//? if >=1.21 {
@Mixin(EntityRenderer.class)
//?} else
//@Mixin(MobRenderer.class)
public abstract class LeashRendererMixin {
    //? if >=1.21.2 {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("TAIL")
    )
    private void scaleme$scaleLeash(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo ci) {
        if (state.leashStates == null) return;
        for (EntityRenderState.LeashState leash : state.leashStates) {
            Vec3 offset = EntityScales.leashOffset(entity, leash.offset);
            if (offset == leash.offset) continue;
            leash.start = leash.start.add(offset.subtract(leash.offset));
            leash.offset = offset;
        }
    }
    //?} elif >=1.21 {
    /*@WrapOperation(
            method = "renderLeash",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getLeashOffset(F)Lnet/minecraft/world/phys/Vec3;")
    )
    private Vec3 scaleme$scaleLeash(Entity entity, float partialTicks, Operation<Vec3> original) {
        return EntityScales.leashOffset(entity, original.call(entity, partialTicks));
    }
    *///?} else {
    /*@WrapOperation(
            method = "renderLeash",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getLeashOffset(F)Lnet/minecraft/world/phys/Vec3;")
    )
    private Vec3 scaleme$scaleLeash(Mob entity, float partialTicks, Operation<Vec3> original) {
        return EntityScales.leashOffset(entity, original.call(entity, partialTicks));
    }
    *///?}
}
