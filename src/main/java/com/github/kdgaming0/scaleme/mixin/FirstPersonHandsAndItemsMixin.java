package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.HandAnimations;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.util.PreviewHeldItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.ItemStack;
//?}
//? if >=26.3 {
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
//?} else {
/*import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?}

//? if >=26.3 {
@Mixin(FirstPersonHandsAndItems.class)
//?} else
//@Mixin(ItemInHandRenderer.class)
public abstract class FirstPersonHandsAndItemsMixin {

    //? if >=26.3 {
    @ModifyExpressionValue(
            method = "tick(Lnet/minecraft/client/player/LocalPlayer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getItemSwapScale(F)F")
    )
            //?} elif >=1.21.11 {
    /*@ModifyExpressionValue(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getItemSwapScale(F)F")
    )
    *///?} else {
    /*@ModifyExpressionValue(
            method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getAttackStrengthScale(F)F")
    )
    *///?}
    private float scaleme$skipAttackCooldownDip(float swapScale) {
        if (!ScaleMeConfig.customHandEnabled || ScaleMeConfig.lowerOnAttackCooldown) return swapScale;
        return 1.0F;
    }

    @Inject(method = "itemUsed(Lnet/minecraft/world/InteractionHand;)V", at = @At("HEAD"), cancellable = true)
    private void scaleme$skipItemUsedDip(InteractionHand hand, CallbackInfo ci) {
        if (ScaleMeConfig.customHandEnabled && !HandAnimations.lowerAfterUse(hand)) {
            ci.cancel();
        }
    }

    //? if >=26.3 {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/client/player/LocalPlayer;FLnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;)V",
            at = @At("TAIL")
    )
    private void scaleme$adjustHandState(LocalPlayer player, float partialTicks, FirstPersonHandsAndItemsRenderState state, CallbackInfo ci) {
        if (!ScaleMeConfig.customHandEnabled) return;

        state.mainHandSwapScale *= HandAnimations.equipStrength(InteractionHand.MAIN_HAND);
        state.offHandSwapScale *= HandAnimations.equipStrength(InteractionHand.OFF_HAND);

        if (ScaleMeConfig.handSway == 100) return;

        float sway = ScaleMeConfig.handSway / 100.0F;
        state.xBob = Mth.lerp(sway, state.viewXRot, state.xBob);
        state.yBob = Mth.lerp(sway, state.viewYRot, state.yBob);
    }
    //?} else {
    /*// The equip dip is the equipped-progress argument; main hand is drawn first, then the off hand.
    // ItemInHandRenderer moved from MultiBufferSource to SubmitNodeCollector in 1.21.9.
    @ModifyArg(
            method = "submitHandsWithItems",
            //? if >=1.21.10 {
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;submitArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V", ordinal = 0),
            //?} else
            //at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;submitArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", ordinal = 0),
            index = 6
    )
    private float scaleme$mainEquipDip(float equipProgress) {
        if (!ScaleMeConfig.customHandEnabled) return equipProgress;
        return equipProgress * HandAnimations.equipStrength(InteractionHand.MAIN_HAND);
    }

    @ModifyArg(
            method = "submitHandsWithItems",
            //? if >=1.21.10 {
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;submitArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V", ordinal = 1),
            //?} else
            //at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;submitArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", ordinal = 1),
            index = 6
    )
    private float scaleme$offEquipDip(float equipProgress) {
        if (!ScaleMeConfig.customHandEnabled) return equipProgress;
        return equipProgress * HandAnimations.equipStrength(InteractionHand.OFF_HAND);
    }

    // Moving both bob values towards the view rotation moves their interpolation the same way.
    @ModifyExpressionValue(
            method = "submitHandsWithItems",
            at = {
                    @At(value = "FIELD", target = "Lnet/minecraft/client/player/LocalPlayer;xBobO:F"),
                    @At(value = "FIELD", target = "Lnet/minecraft/client/player/LocalPlayer;xBob:F")
            }
    )
    private float scaleme$swayX(float bob, @Local(argsOnly = true) float partialTicks, @Local(argsOnly = true) LocalPlayer player) {
        if (!ScaleMeConfig.customHandEnabled || ScaleMeConfig.handSway == 100) return bob;
        return Mth.lerp(ScaleMeConfig.handSway / 100.0F, player.getViewXRot(partialTicks), bob);
    }

    @ModifyExpressionValue(
            method = "submitHandsWithItems",
            at = {
                    @At(value = "FIELD", target = "Lnet/minecraft/client/player/LocalPlayer;yBobO:F"),
                    @At(value = "FIELD", target = "Lnet/minecraft/client/player/LocalPlayer;yBob:F")
            }
    )
    private float scaleme$swayY(float bob, @Local(argsOnly = true) float partialTicks, @Local(argsOnly = true) LocalPlayer player) {
        if (!ScaleMeConfig.customHandEnabled || ScaleMeConfig.handSway == 100) return bob;
        return Mth.lerp(ScaleMeConfig.handSway / 100.0F, player.getViewYRot(partialTicks), bob);
    }
    *///?}

    //? if >=1.21.10 {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack scaleme$previewMainHand(LocalPlayer player, Operation<ItemStack> original) {
        return PreviewHeldItem.mainHand(player, original.call(player));
    }

    @WrapOperation(method = "evaluateWhichHandsToRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack scaleme$previewMainHandSelection(LocalPlayer player, Operation<ItemStack> original) {
        return PreviewHeldItem.mainHand(player, original.call(player));
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getOffhandItem()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack scaleme$previewOffHand(LocalPlayer player, Operation<ItemStack> original) {
        return PreviewHeldItem.offHand(player, original.call(player));
    }

    @WrapOperation(method = "evaluateWhichHandsToRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getOffhandItem()Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack scaleme$previewOffHandSelection(LocalPlayer player, Operation<ItemStack> original) {
        return PreviewHeldItem.offHand(player, original.call(player));
    }
    //?}
}
