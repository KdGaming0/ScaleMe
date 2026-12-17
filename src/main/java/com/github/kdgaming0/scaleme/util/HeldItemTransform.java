package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

//? if >=26.3 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
//?} else
//import net.minecraft.client.player.AbstractClientPlayer;

public final class HeldItemTransform {
    private HeldItemTransform() {
    }

    //? if >=26.3 {
    public static boolean shouldApply(AvatarRenderState avatar, FirstPersonHandsAndItemsRenderState handsState, InteractionHand hand) {
        return avatar != null && shouldApply(hand, isUsing(avatar, handsState, hand));
    }

    public static boolean hidesOffHand(AvatarRenderState avatar, FirstPersonHandsAndItemsRenderState handsState) {
        return hidesOffHand(isUsing(avatar, handsState, InteractionHand.OFF_HAND));
    }

    private static boolean isUsing(AvatarRenderState avatar, FirstPersonHandsAndItemsRenderState handsState, InteractionHand hand) {
        return avatar != null && avatar.isUsingItem && handsState.useItemRemainingTicks > 0 && avatar.useItemHand == hand;
    }
    //?} else {
    /*public static boolean shouldApply(AbstractClientPlayer player, InteractionHand hand) {
        return shouldApply(hand, player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUsedItemHand() == hand);
    }

    public static boolean hidesOffHand(AbstractClientPlayer player) {
        return hidesOffHand(player.isUsingItem() && player.getUseItemRemainingTicks() > 0
                && player.getUsedItemHand() == InteractionHand.OFF_HAND);
    }
    *///?}

    private static boolean hidesOffHand(boolean usingOffHand) {
        return ScaleMeConfig.customHandActive() && ScaleMeConfig.hideOffHandItem && !usingOffHand;
    }

    private static boolean shouldApply(InteractionHand hand, boolean usingThisHand) {
        if (!ScaleMeConfig.customHandActive()) return false;
        if (HandOverrides.forHand(hand).keepItemTransformWhileUsing) return true;
        return !usingThisHand;
    }

    public static float size(InteractionHand hand) {
        HandSettings settings = HandOverrides.forHand(hand);
        boolean main = hand == InteractionHand.MAIN_HAND || settings.offHandSamePosition;
        return main ? settings.mainItemSize : settings.offItemSize;
    }

    public static void apply(PoseStack poseStack, InteractionHand hand, HumanoidArm mainArm) {
        HandSettings settings = HandOverrides.forHand(hand);
        boolean main = hand == InteractionHand.MAIN_HAND || settings.offHandSamePosition;
        float size = main ? settings.mainItemSize : settings.offItemSize;
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? mainArm : mainArm.getOpposite();
        float mirror = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;

        float restYaw = mirror * SwingShape.restAngle(hand);
        //? if >=26.3 {
        if (restYaw != 0.0F) poseStack.rotateDegrees(Axis.YP, restYaw);
        //?} else
        //if (restYaw != 0.0F) poseStack.mulPose(Axis.YP.rotationDegrees(restYaw));
        poseStack.translate(mirror * (main ? settings.mainItemX : settings.offItemX),
                main ? settings.mainItemY : settings.offItemY, -(main ? settings.mainItemZ : settings.offItemZ));
        float pitch = main ? settings.mainItemPitch : settings.offItemPitch;
        float yaw = mirror * (main ? settings.mainItemYaw : settings.offItemYaw);
        float roll = mirror * (main ? settings.mainItemRoll : settings.offItemRoll);
        //? if >=26.3 {
        poseStack.rotateDegrees(Axis.XP, pitch);
        poseStack.rotateDegrees(Axis.YP, yaw);
        poseStack.rotateDegrees(Axis.ZP, roll);
        //?} else {
        /*poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
        *///?}
        poseStack.scale(size, size, size);
    }
}