package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.*;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Unique;

//? if >=26.3 {
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
//?} else {
/*import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.Direction;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}
//? if >=1.21.10 {
import net.minecraft.client.renderer.SubmitNodeCollector;
//?} else
//import net.minecraft.client.renderer.MultiBufferSource;
//? if >=1.21.11
import net.minecraft.world.item.SwingAnimationType;

//? if >=26.3 {
@Mixin(FirstPersonHandsAndItemsRenderer.class)
//?} else
//@Mixin(ItemInHandRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {

    //? if >=26.3 {

    @WrapOperation(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"
            )
    )
    private void scaleme$transformHeldItem(ItemStackRenderState itemState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                           int lightCoords, int overlayCoords, int outlineColor, Operation<Void> original,
                                           @Local(argsOnly = true, name = "playerState") PlayerRenderState playerState,
                                           @Local(argsOnly = true, name = "state") FirstPersonHandsAndItemsRenderState handsState,
                                           @Local(argsOnly = true, name = "hand") InteractionHand hand) {
        AvatarRenderState avatar = playerState.avatarRenderState;
        boolean blocking = avatar != null && SwordBlocking.firstPerson(hand);
        if (!blocking && !HeldItemTransform.shouldApply(avatar, handsState, hand)) {
            original.call(itemState, poseStack, submitNodeCollector, lightCoords, overlayCoords, outlineColor);
            return;
        }

        poseStack.pushPose();
        if (blocking) SwordBlocking.applyFirstPerson(poseStack, avatar.mainArm);
        else HeldItemTransform.apply(poseStack, hand, avatar.mainArm);
        original.call(itemState, poseStack, submitNodeCollector, lightCoords, overlayCoords, outlineColor);
        poseStack.popPose();
    }


    // 26.4 renamed renderPlayerArm to submitPlayerArm and added the hand parameter.
    //? if >=26.4 {
    @WrapOperation(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;submitPlayerArm(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IFFLnet/minecraft/world/InteractionHand;Lnet/minecraft/world/entity/HumanoidArm;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;)V"
            )
    )
    private void scaleme$transformEmptyHand(FirstPersonHandsAndItemsRenderer renderer, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                            int lightCoords, float inverseArmHeight, float attackValue, InteractionHand hand, HumanoidArm arm,
                                            PlayerRenderState playerState, Operation<Void> original) {
        if (EmptyHandTransform.hidden()) return;
        if (EmptyHandTransform.isActive()) {
            EmptyHandTransform.apply(poseStack, arm);
        }
        original.call(renderer, poseStack, submitNodeCollector, lightCoords, inverseArmHeight, attackValue, hand, arm, playerState);
    }
    //?} else {
    /*@WrapOperation(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;renderPlayerArm(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IFFLnet/minecraft/world/entity/HumanoidArm;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;)V"
            )
    )
    private void scaleme$transformEmptyHand(FirstPersonHandsAndItemsRenderer renderer, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                            int lightCoords, float inverseArmHeight, float attackValue, HumanoidArm arm,
                                            PlayerRenderState playerState, Operation<Void> original) {
        if (EmptyHandTransform.hidden()) return;
        if (EmptyHandTransform.isActive()) {
            EmptyHandTransform.apply(poseStack, arm);
        }
        original.call(renderer, poseStack, submitNodeCollector, lightCoords, inverseArmHeight, attackValue, arm, playerState);
    }
    *///?}

    @ModifyExpressionValue(
            method = "submitHandsWithItems",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;swingAnimation:F",
                    opcode = Opcodes.GETFIELD
            )
    )
    private float scaleme$retimeSwing(float swingAnimation, @Local(argsOnly = true, name = "playerState") PlayerRenderState playerState) {
        AvatarRenderState avatar = playerState.avatarRenderState;
        LivingEntity.SwingDescription swing = avatar == null ? null : avatar.currentSwing;
        if (swing == null) return swingAnimation;
        if (HandAnimations.swingHidden(swing.hand()) || SwordBlocking.hidesSwing(swing.hand())) return 0.0F;

        return SwingTiming.retime(swing.hand(), swing.durationTicks(), swingAnimation);
    }

    // 26.4 moved item swing dispatch into applyItemSwingAnimation, renamed swingArm to swingArmWithItem,
    // and dropped HumanoidArm from SpearAnimations.firstPersonAttack.
    @ModifyExpressionValue(
            //? if >=26.4 {
            method = "applyItemSwingAnimation",
            //?} else {
            /*method = "submitArmWithItem",
            *///?}
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/component/SwingAnimation;type()Lnet/minecraft/world/item/SwingAnimationType;"
            )
    )
    private SwingAnimationType scaleme$swingStyle(SwingAnimationType itemDefault, @Local(argsOnly = true, name = "hand") InteractionHand hand) {
        if (!ScaleMeConfig.customHandActive()) return itemDefault;
        return HandAnimations.swingType(hand, itemDefault);
    }

    @WrapOperation(
            //? if >=26.4 {
            method = {"submitArmWithItem", "applyItemSwingAnimation"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;swingArmWithItem(FLcom/mojang/blaze3d/vertex/PoseStack;ILnet/minecraft/world/entity/HumanoidArm;)V"
            )
            //?} else {
            /*method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;swingArm(FLcom/mojang/blaze3d/vertex/PoseStack;ILnet/minecraft/world/entity/HumanoidArm;)V"
            )
            *///?}
    )
    private void scaleme$swingShape(FirstPersonHandsAndItemsRenderer renderer, float animation, PoseStack poseStack, int invert, HumanoidArm arm,
                                    Operation<Void> original, @Local(argsOnly = true, name = "hand") InteractionHand hand) {
        SwingShape.apply(poseStack, hand, arm, true, swingPose -> original.call(renderer, animation, swingPose, invert, arm));
    }

    //? if >=26.4 {
    @WrapOperation(
            method = "applyItemSwingAnimation",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/model/effects/SpearAnimations;firstPersonAttack(FLcom/mojang/blaze3d/vertex/PoseStack;I)V"
            )
    )
    private void scaleme$stabShape(float attack, PoseStack poseStack, int invert, Operation<Void> original,
                                   @Local(argsOnly = true, name = "hand") InteractionHand hand,
                                   @Local(argsOnly = true, name = "arm") HumanoidArm arm) {
        SwingShape.apply(poseStack, hand, arm, true, swingPose -> original.call(attack, swingPose, invert));
    }
    //?} else {
    /*@WrapOperation(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/model/effects/SpearAnimations;firstPersonAttack(FLcom/mojang/blaze3d/vertex/PoseStack;ILnet/minecraft/world/entity/HumanoidArm;)V"
            )
    )
    private void scaleme$stabShape(float attack, PoseStack poseStack, int invert, HumanoidArm arm,
                                   Operation<Void> original, @Local(argsOnly = true, name = "hand") InteractionHand hand) {
        SwingShape.apply(poseStack, hand, arm, true, swingPose -> original.call(attack, swingPose, invert, arm));
    }
    *///?}

    @WrapOperation(
            method = "submitHandsWithItems",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;submitArmWithItem(Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"
            )
    )
    private void scaleme$drawArm(FirstPersonHandsAndItemsRenderer renderer, PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state,
                                 float partialTicks, float xRot, InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight,
                                 PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, Operation<Void> original) {
        if (hand == InteractionHand.OFF_HAND && HeldItemTransform.hidesOffHand(playerState.avatarRenderState, state))
            return;
        // The arm's settings follow the stack it draws until it is done, even if another mod cancels the drawing.
        // inverseArmHeight is how far the arm is lowered for the equip animation.
        float lowered = HandAnimations.startDrawing(hand, itemStack, inverseArmHeight);
        try {
            original.call(renderer, playerState, state, partialTicks, xRot, hand, SwingRepeats.progress(hand, attack), itemStack, lowered, poseStack, submitNodeCollector, lightCoords);
        } finally {
            HandOverrides.stopDrawing(hand);
        }
    }
    //?} else {
    /*// ItemInHandRenderer draws straight from the player. submitArmWithItem and submitHandsWithItems were
    // called render... before 26.2 (see the replacement in stonecutter.gradle.kts).

    //? if >=1.21.10 {
    @WrapOperation(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"
            )
    )
    private void scaleme$transformHeldItem(ItemInHandRenderer renderer, LivingEntity entity, ItemStack stack, ItemDisplayContext context,
                                           PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, Operation<Void> original,
                                           @Local(argsOnly = true) AbstractClientPlayer player, @Local(argsOnly = true) InteractionHand hand) {
        scaleme$withHeldItemTransform(poseStack, player, hand,
                () -> original.call(renderer, entity, stack, context, poseStack, submitNodeCollector, lightCoords));
    }

    @WrapOperation(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderPlayerArm(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IFFLnet/minecraft/world/entity/HumanoidArm;)V"
            )
    )
    private void scaleme$transformEmptyHand(ItemInHandRenderer renderer, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                            int lightCoords, float inverseArmHeight, float attackValue, HumanoidArm arm, Operation<Void> original) {
        if (EmptyHandTransform.hidden()) return;
        if (EmptyHandTransform.isActive()) {
            EmptyHandTransform.apply(poseStack, arm);
        }
        original.call(renderer, poseStack, submitNodeCollector, lightCoords, inverseArmHeight, attackValue, arm);
    }
    //?} else {
    /^@WrapOperation(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"
            )
    )
    private void scaleme$transformHeldItem(ItemInHandRenderer renderer, LivingEntity entity, ItemStack stack, ItemDisplayContext context,
                                           boolean leftHand, PoseStack poseStack, MultiBufferSource bufferSource, int lightCoords,
                                           Operation<Void> original,
                                           @Local(argsOnly = true) AbstractClientPlayer player, @Local(argsOnly = true) InteractionHand hand) {
        scaleme$withHeldItemTransform(poseStack, player, hand,
                () -> original.call(renderer, entity, stack, context, leftHand, poseStack, bufferSource, lightCoords));
    }

    @WrapOperation(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderPlayerArm(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IFFLnet/minecraft/world/entity/HumanoidArm;)V"
            )
    )
    private void scaleme$transformEmptyHand(ItemInHandRenderer renderer, PoseStack poseStack, MultiBufferSource bufferSource,
                                            int lightCoords, float inverseArmHeight, float attackValue, HumanoidArm arm, Operation<Void> original) {
        if (EmptyHandTransform.hidden()) return;
        if (EmptyHandTransform.isActive()) {
            EmptyHandTransform.apply(poseStack, arm);
        }
        original.call(renderer, poseStack, bufferSource, lightCoords, inverseArmHeight, attackValue, arm);
    }
    ^///?}

    @Unique
    private static void scaleme$withHeldItemTransform(PoseStack poseStack, AbstractClientPlayer player, InteractionHand hand, Runnable render) {
        boolean blocking = SwordBlocking.firstPerson(hand);
        if (!blocking && !HeldItemTransform.shouldApply(player, hand)) {
            render.run();
            return;
        }

        poseStack.pushPose();
        if (blocking) SwordBlocking.applyFirstPerson(poseStack, player.getMainArm());
        else HeldItemTransform.apply(poseStack, hand, player.getMainArm());
        render.run();
        poseStack.popPose();
    }

    @ModifyExpressionValue(
            method = "submitHandsWithItems",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getAttackAnim(F)F")
    )
    private float scaleme$retimeSwing(float attackAnim, @Local(argsOnly = true) LocalPlayer player) {
        InteractionHand hand = player.swingingArm == null ? InteractionHand.MAIN_HAND : player.swingingArm;
        if (HandAnimations.swingHidden(hand) || SwordBlocking.hidesSwing(hand)) return 0.0F;
        return SwingTiming.retime(hand, SwingTiming.startedTicks(), attackAnim);
    }

    //? if >=1.21.11 {
    @ModifyExpressionValue(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/component/SwingAnimation;type()Lnet/minecraft/world/item/SwingAnimationType;"
            )
    )
    private SwingAnimationType scaleme$swingStyle(SwingAnimationType itemDefault, @Local(argsOnly = true) InteractionHand hand) {
        if (!ScaleMeConfig.customHandActive()) return itemDefault;
        return HandAnimations.swingType(hand, itemDefault);
    }

    @WrapOperation(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;swingArm(FLcom/mojang/blaze3d/vertex/PoseStack;ILnet/minecraft/world/entity/HumanoidArm;)V"
            )
    )
    private void scaleme$swingShape(ItemInHandRenderer renderer, float animation, PoseStack poseStack, int invert, HumanoidArm arm,
                                    Operation<Void> original, @Local(argsOnly = true) InteractionHand hand) {
        SwingShape.apply(poseStack, hand, arm, true, swingPose -> original.call(renderer, animation, swingPose, invert, arm));
    }

    @WrapOperation(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/model/effects/SpearAnimations;firstPersonAttack(FLcom/mojang/blaze3d/vertex/PoseStack;ILnet/minecraft/world/entity/HumanoidArm;)V"
            )
    )
    private void scaleme$stabShape(float attack, PoseStack poseStack, int invert, HumanoidArm arm,
                                   Operation<Void> original, @Local(argsOnly = true) InteractionHand hand) {
        SwingShape.apply(poseStack, hand, arm, true, swingPose -> original.call(attack, swingPose, invert, arm));
    }
    //?} else {
    /^// Before 1.21.11 the swing moves the arm, then applies the equip transform, then turns it, so the move
    // and the turn are scaled separately. They have no hand argument, so the hand is remembered here.
    @Unique
    private static InteractionHand scaleme$drawnHand = InteractionHand.MAIN_HAND;

    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void scaleme$rememberHand(CallbackInfo ci, @Local(argsOnly = true) InteractionHand hand) {
        scaleme$drawnHand = hand;
    }

    // 1.21.10 moved the swing into swingArm. Before that it was inline, and translate ordinals 3 (crossbow)
    // and 12 (everything else) are the swing moves.
    //? if >=1.21.10 {
    @WrapOperation(
            method = "swingArm",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V")
    )
    //?} else {
    /^@WrapOperation(
            method = "submitArmWithItem",
            at = {
                    @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 3),
                    @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 12)
            }
    )
    ^///?}
    private void scaleme$swingMove(PoseStack poseStack, float x, float y, float z, Operation<Void> original) {
        original.call(poseStack, x * HandAnimations.swingMove(scaleme$drawnHand, Direction.Axis.X),
                y * HandAnimations.swingMove(scaleme$drawnHand, Direction.Axis.Y),
                z * HandAnimations.swingMove(scaleme$drawnHand, Direction.Axis.Z));
    }

    //? if >=1.21.10 {
    @WrapOperation(
            method = "swingArm",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;applyItemArmAttackTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/HumanoidArm;F)V"
            )
    )
    //?} else {
    /^@WrapOperation(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;applyItemArmAttackTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/HumanoidArm;F)V"
            )
    )
    ^///?}
    private void scaleme$swingTurn(ItemInHandRenderer renderer, PoseStack poseStack, HumanoidArm arm, float attack, Operation<Void> original) {
        SwingShape.apply(poseStack, scaleme$drawnHand, arm, false, swingPose -> original.call(renderer, swingPose, arm, attack));
    }
    ^///?}

    //? if >=1.21.10 {
    @WrapOperation(
            method = "submitHandsWithItems",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;submitArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"
            )
    )
    private void scaleme$drawArm(ItemInHandRenderer renderer, AbstractClientPlayer player, float frameInterp, float xRot, InteractionHand hand,
                                 float attack, ItemStack stack, float inverseArmHeight, PoseStack poseStack,
                                 SubmitNodeCollector submitNodeCollector, int lightCoords, Operation<Void> original) {
        if (hand == InteractionHand.OFF_HAND && HeldItemTransform.hidesOffHand(player)) return;
        // The arm's settings follow the stack it draws until it is done, even if another mod cancels the drawing.
        // inverseArmHeight is how far the arm is lowered for the equip animation.
        float lowered = HandAnimations.startDrawing(hand, stack, inverseArmHeight);
        try {
            original.call(renderer, player, frameInterp, xRot, hand, SwingRepeats.progress(hand, attack), stack, lowered, poseStack, submitNodeCollector, lightCoords);
        } finally {
            HandOverrides.stopDrawing(hand);
        }
    }
    //?} else {
    /^@WrapOperation(
            method = "submitHandsWithItems",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;submitArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"
            )
    )
    private void scaleme$drawArm(ItemInHandRenderer renderer, AbstractClientPlayer player, float frameInterp, float xRot, InteractionHand hand,
                                 float attack, ItemStack stack, float inverseArmHeight, PoseStack poseStack,
                                 MultiBufferSource bufferSource, int lightCoords, Operation<Void> original) {
        if (hand == InteractionHand.OFF_HAND && HeldItemTransform.hidesOffHand(player)) return;
        // The arm's settings follow the stack it draws until it is done, even if another mod cancels the drawing.
        // inverseArmHeight is how far the arm is lowered for the equip animation.
        float lowered = HandAnimations.startDrawing(hand, stack, inverseArmHeight);
        try {
            original.call(renderer, player, frameInterp, xRot, hand, SwingRepeats.progress(hand, attack), stack, lowered, poseStack, bufferSource, lightCoords);
        } finally {
            HandOverrides.stopDrawing(hand);
        }
    }
    ^///?}
    *///?}
}
