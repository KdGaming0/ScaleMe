package com.github.kdgaming0.scaleme.mixin;

// ArmedEntityRenderState was added in 1.21.2.
//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.duck.HeldItemScaleHolder;
import com.github.kdgaming0.scaleme.util.EntityScales;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmedEntityRenderState.class)
public abstract class ArmedEntityRenderStateMixin implements HeldItemScaleHolder {
    @Unique
    private float scaleme$rightHeldItemScale = 1.0F;

    @Unique
    private float scaleme$leftHeldItemScale = 1.0F;

    // The descriptor gained a partial tick in 1.21.11, so the arguments come through @Local.
    @Inject(method = "extractArmedEntityRenderState", at = @At("TAIL"))
    private static void scaleme$extractHeldItemScale(CallbackInfo ci, @Local(argsOnly = true) LivingEntity entity,
                                                     @Local(argsOnly = true) ArmedEntityRenderState state) {
        ((HeldItemScaleHolder) state).scaleme$setHeldItemScales(
                EntityScales.heldItemScale(entity, 0, entity.getItemHeldByArm(HumanoidArm.RIGHT)),
                EntityScales.heldItemScale(entity, 1, entity.getItemHeldByArm(HumanoidArm.LEFT)));
    }

    @Override
    public float scaleme$getHeldItemScale(HumanoidArm arm) {
        return arm == HumanoidArm.RIGHT ? scaleme$rightHeldItemScale : scaleme$leftHeldItemScale;
    }

    @Override
    public void scaleme$setHeldItemScales(float right, float left) {
        scaleme$rightHeldItemScale = right;
        scaleme$leftHeldItemScale = left;
    }
}
//?}
