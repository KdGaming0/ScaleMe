package com.github.kdgaming0.scaleme.util;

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
        return shouldApply(avatar.isUsingItem && handsState.useItemRemainingTicks > 0 && avatar.useItemHand == hand);
    }
    //?} else {
    /*public static boolean shouldApply(AbstractClientPlayer player, InteractionHand hand) {
        return shouldApply(player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUsedItemHand() == hand);
    }
    *///?}

    private static boolean shouldApply(boolean usingThisHand) {
        if (!ScaleMeConfig.customHandEnabled) return false;
        if (ScaleMeConfig.keepItemTransformWhileUsing) return true;
        return !usingThisHand;
    }

    public static void apply(PoseStack poseStack, InteractionHand hand, HumanoidArm mainArm) {
        Values values = hand == InteractionHand.MAIN_HAND || ScaleMeConfig.offHandSamePosition ? mainHand() : offHand();
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? mainArm : mainArm.getOpposite();
        float mirror = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;

        poseStack.translate(mirror * values.x, values.y, -values.z);
        //? if >=26.3 {
        poseStack.rotateDegrees(Axis.XP, values.pitch);
        poseStack.rotateDegrees(Axis.YP, mirror * values.yaw);
        poseStack.rotateDegrees(Axis.ZP, mirror * values.roll);
        //?} else {
        /*poseStack.mulPose(Axis.XP.rotationDegrees(values.pitch));
        poseStack.mulPose(Axis.YP.rotationDegrees(mirror * values.yaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees(mirror * values.roll));
        *///?}
        poseStack.scale(values.size, values.size, values.size);
    }

    private static Values mainHand() {
        return new Values(
                ScaleMeConfig.mainItemSize,
                ScaleMeConfig.mainItemX, ScaleMeConfig.mainItemY, ScaleMeConfig.mainItemZ,
                ScaleMeConfig.mainItemPitch, ScaleMeConfig.mainItemYaw, ScaleMeConfig.mainItemRoll
        );
    }

    private static Values offHand() {
        return new Values(
                ScaleMeConfig.offItemSize,
                ScaleMeConfig.offItemX, ScaleMeConfig.offItemY, ScaleMeConfig.offItemZ,
                ScaleMeConfig.offItemPitch, ScaleMeConfig.offItemYaw, ScaleMeConfig.offItemRoll
        );
    }

    private record Values(float size, float x, float y, float z, float pitch, float yaw, float roll) {
    }
}