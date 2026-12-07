package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.compat.CompatHook;
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.util.HiddenParticles;
import com.github.kdgaming0.scaleme.util.SwingRepeats;
import com.github.kdgaming0.scaleme.util.SwingTiming;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

//? if >=26.3 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.component.SwingAnimation;
//?} else {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=1.21.11
import com.github.kdgaming0.scaleme.preview.PreviewHeldItem;
*///?}

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Unique
    private static final String SCALEME$ADD_PARTICLE = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V";

    // Potion effect swirls and eating or item-break crumbs.
    @CompatHook(HookFeatures.HIDDEN_PLAYER_PARTICLES)
    @WrapWithCondition(require = 0, method = {"tickEffects", "spawnItemParticles"}, at = @At(value = "INVOKE", target = SCALEME$ADD_PARTICLE))
    private boolean scaleme$hideOwnParticles(Level level, ParticleOptions particle, double x, double y, double z,
                                             double xSpeed, double ySpeed, double zSpeed) {
        return !HiddenParticles.fromHidden((LivingEntity) (Object) this);
    }

    //? if >=26.3 {
    @WrapOperation(
            method = "swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity$SwingState;startIfAble(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;I)Z"
            )
    )
    private boolean scaleme$customSwing(LivingEntity.SwingState swingState, InteractionHand hand, SwingAnimation animation,
                                        int vanillaTicks, Operation<Boolean> original) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof LocalPlayer)) return original.call(swingState, hand, animation, vanillaTicks);

        LivingEntity.SwingDescription current = self.getCurrentSwing();
        if (SwingRepeats.blocksSwing(hand, current != null && current.hand() == hand && self.isSwinging()))
            return false;

        return SwingTiming.start(self, hand, animation, vanillaTicks,
                ticks -> original.call(swingState, hand, animation, ticks));
    }
    //?} else {
    /*@ModifyReturnValue(method = "getCurrentSwingDuration()I", at = @At("RETURN"))
    private int scaleme$customSwingDuration(int vanillaTicks) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof LocalPlayer)) return vanillaTicks;

        InteractionHand hand = self.swingingArm == null ? InteractionHand.MAIN_HAND : self.swingingArm;
        // The settings menu's Hand page can show another item than the one held.
        //? if >=1.21.11 {
        float baseDuration = PreviewHeldItem.inHand((LocalPlayer) self, hand, self.getItemInHand(hand)).getSwingAnimation().duration();
        //?} else
        //float baseDuration = 6.0F;
        return SwingTiming.durationTicks(self, hand, baseDuration, vanillaTicks);
    }

    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Z)V", at = @At("HEAD"), cancellable = true)
    private void scaleme$repeatedSwing(InteractionHand hand, boolean updateSelf, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof LocalPlayer)) return;
        if (SwingRepeats.blocksSwing(hand, self.swinging && self.swingingArm == hand)) ci.cancel();
    }
    *///?}
}
