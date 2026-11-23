package com.github.kdgaming0.scaleme.mixin;

// ArmedEntityRenderState was added in 1.21.2.
//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.duck.RenderExtrasHolder;
import com.github.kdgaming0.scaleme.util.EntityScales;
import com.github.kdgaming0.scaleme.util.ScaleGates;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmedEntityRenderState.class)
public abstract class ArmedEntityRenderStateMixin {
    // The descriptor gained a partial tick in 1.21.11, so the arguments come through @Local.
    @Inject(method = "extractArmedEntityRenderState", at = @At("TAIL"))
    private static void scaleme$extractHeldItemScale(CallbackInfo ci, @Local(argsOnly = true) LivingEntity entity,
                                                     @Local(argsOnly = true) ArmedEntityRenderState state) {
        RenderExtrasHolder extras = RenderExtrasHolder.of(state);
        if (!ScaleGates.heldItems()) extras.scaleme$setHeldItemScales(1.0F, 1.0F);
        else
            extras.scaleme$setHeldItemScales(EntityScales.heldItemScale(entity, 0, entity.getItemHeldByArm(HumanoidArm.RIGHT)),
                    EntityScales.heldItemScale(entity, 1, entity.getItemHeldByArm(HumanoidArm.LEFT)));
    }
}
//?}
