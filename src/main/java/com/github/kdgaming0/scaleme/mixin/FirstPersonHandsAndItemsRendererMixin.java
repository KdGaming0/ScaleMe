package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.*;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.3 {
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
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
import net.minecraft.world.item.ItemStack;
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

    // Hooked before what is drawn rather than wrapped around it: a profiler would count the game's drawing as ours.
    //? if >=26.3 {
    // Vanilla drops the arm's pose right after its item, so nothing is put back.
    @Inject(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"
            )
    )
    private void scaleme$transformHeldItem(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack,
                                           @Local(argsOnly = true, name = "playerState") PlayerRenderState playerState,
                                           @Local(argsOnly = true, name = "state") FirstPersonHandsAndItemsRenderState handsState,
                                           @Local(argsOnly = true, name = "hand") InteractionHand hand) {
        AvatarRenderState avatar = playerState.avatarRenderState;
        if (avatar == null) return;
        if (SwordBlocking.firstPerson(hand)) SwordBlocking.applyFirstPerson(poseStack, avatar.mainArm);
        else if (HeldItemTransform.shouldApply(avatar, handsState, hand)) HeldItemTransform.apply(poseStack, hand, avatar.mainArm);
    }

    // 26.4 renamed renderPlayerArm to submitPlayerArm and added the hand parameter.
    //? if >=26.4 {
    @WrapWithCondition(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;submitPlayerArm(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IFFLnet/minecraft/world/InteractionHand;Lnet/minecraft/world/entity/HumanoidArm;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;)V"
            )
    )
    private boolean scaleme$transformEmptyHand(FirstPersonHandsAndItemsRenderer renderer, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                            int lightCoords, float inverseArmHeight, float attackValue, InteractionHand hand, HumanoidArm arm,
                                            PlayerRenderState playerState) {
        return EmptyHandTransform.prepare(poseStack, arm);
    }
    //?} else {
    /*@WrapWithCondition(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;renderPlayerArm(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IFFLnet/minecraft/world/entity/HumanoidArm;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;)V"
            )
    )
    private boolean scaleme$transformEmptyHand(FirstPersonHandsAndItemsRenderer renderer, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                            int lightCoords, float inverseArmHeight, float attackValue, HumanoidArm arm,
                                            PlayerRenderState playerState) {
        return EmptyHandTransform.prepare(poseStack, arm);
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

    // The arm's settings follow the stack it draws until it is done, even if another mod cancels the drawing.
    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void scaleme$hideOffHand(CallbackInfo ci, @Local(argsOnly = true) InteractionHand hand, @Local(argsOnly = true) PlayerRenderState playerState,
                                     @Local(argsOnly = true) FirstPersonHandsAndItemsRenderState state) {
        if (hand == InteractionHand.OFF_HAND && HeldItemTransform.hidesOffHand(playerState.avatarRenderState, state)) ci.cancel();
    }

    // inverseArmHeight, how far the arm is lowered for the equip animation. Declared before the swing, which reads the
    // settings of the stack this starts drawing.
    @ModifyVariable(method = "submitArmWithItem", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private float scaleme$startArm(float inverseArmHeight, @Local(argsOnly = true) InteractionHand hand, @Local(argsOnly = true) ItemStack stack) {
        return HandAnimations.startDrawing(hand, stack, inverseArmHeight);
    }

    @ModifyVariable(method = "submitArmWithItem", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float scaleme$holdSwing(float attack, @Local(argsOnly = true) InteractionHand hand) {
        return SwingRepeats.progress(hand, attack);
    }

    @Inject(method = "submitHandsWithItems", at = @At("RETURN"))
    private void scaleme$endArms(CallbackInfo ci) {
        HandOverrides.stopDrawing();
    }
    //?} else {
    /*// ItemInHandRenderer draws straight from the player. submitArmWithItem and submitHandsWithItems were
    // called render... before 26.2 (see the replacement in stonecutter.gradle.kts).

    //? if >=1.21.10 {
    @Unique
    private static final String DRAW_ITEM = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V";

    @WrapWithCondition(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderPlayerArm(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IFFLnet/minecraft/world/entity/HumanoidArm;)V"
            )
    )
    private boolean scaleme$transformEmptyHand(ItemInHandRenderer renderer, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                            int lightCoords, float inverseArmHeight, float attackValue, HumanoidArm arm) {
        return EmptyHandTransform.prepare(poseStack, arm);
    }
    //?} else {
    /^@Unique
    private static final String DRAW_ITEM = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    @WrapWithCondition(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderPlayerArm(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IFFLnet/minecraft/world/entity/HumanoidArm;)V"
            )
    )
    private boolean scaleme$transformEmptyHand(ItemInHandRenderer renderer, PoseStack poseStack, MultiBufferSource bufferSource,
                                            int lightCoords, float inverseArmHeight, float attackValue, HumanoidArm arm) {
        return EmptyHandTransform.prepare(poseStack, arm);
    }
    ^///?}

    // Vanilla drops the arm's pose right after its item, so nothing is put back.
    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = DRAW_ITEM))
    private void scaleme$transformHeldItem(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack,
                                           @Local(argsOnly = true) AbstractClientPlayer player, @Local(argsOnly = true) InteractionHand hand) {
        if (SwordBlocking.firstPerson(hand)) SwordBlocking.applyFirstPerson(poseStack, player.getMainArm());
        else if (HeldItemTransform.shouldApply(player, hand)) HeldItemTransform.apply(poseStack, hand, player.getMainArm());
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

    // The arm's settings follow the stack it draws until it is done, even if another mod cancels the drawing.
    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void scaleme$hideOffHand(CallbackInfo ci, @Local(argsOnly = true) InteractionHand hand, @Local(argsOnly = true) AbstractClientPlayer player) {
        if (hand == InteractionHand.OFF_HAND && HeldItemTransform.hidesOffHand(player)) ci.cancel();
    }

    // inverseArmHeight, how far the arm is lowered for the equip animation. Declared before the swing, which reads the
    // settings of the stack this starts drawing.
    @ModifyVariable(method = "submitArmWithItem", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private float scaleme$startArm(float inverseArmHeight, @Local(argsOnly = true) InteractionHand hand, @Local(argsOnly = true) ItemStack stack) {
        return HandAnimations.startDrawing(hand, stack, inverseArmHeight);
    }

    @ModifyVariable(method = "submitArmWithItem", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float scaleme$holdSwing(float attack, @Local(argsOnly = true) InteractionHand hand) {
        return SwingRepeats.progress(hand, attack);
    }

    @Inject(method = "submitHandsWithItems", at = @At("RETURN"))
    private void scaleme$endArms(CallbackInfo ci) {
        HandOverrides.stopDrawing();
    }
    *///?}
}
