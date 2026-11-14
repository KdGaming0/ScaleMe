package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.duck.HeldItemFactsHolder;
import com.github.kdgaming0.scaleme.util.HandAnimations;
import com.github.kdgaming0.scaleme.util.SwingTiming;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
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
import com.github.kdgaming0.scaleme.util.PreviewHeldItem;
*///?}

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements HeldItemFactsHolder {
    @Unique
    private HeldItemFactsHolder.Facts[] scaleme$heldItemFacts;

    @Override
    public HeldItemFactsHolder.Facts scaleme$heldItemFacts(int slot) {
        if (scaleme$heldItemFacts == null) {
            scaleme$heldItemFacts = new HeldItemFactsHolder.Facts[]{new HeldItemFactsHolder.Facts(), new HeldItemFactsHolder.Facts()};
        }
        return scaleme$heldItemFacts[slot];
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

        if (HandAnimations.finishSwingBeforeRestart(hand)) {
            LivingEntity.SwingDescription current = self.getCurrentSwing();
            if (current != null && current.hand() == hand && self.isSwinging()) return false;
        }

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
    private void scaleme$finishSwingFirst(InteractionHand hand, boolean updateSelf, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof LocalPlayer) || !HandAnimations.finishSwingBeforeRestart(hand)) return;
        if (self.swinging && self.swingingArm == hand) ci.cancel();
    }
    *///?}
}
