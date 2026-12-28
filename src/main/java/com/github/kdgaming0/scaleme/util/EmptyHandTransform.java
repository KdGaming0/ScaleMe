package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;

public final class EmptyHandTransform {
    private static final float PIVOT_X = 0.64F;
    private static final float PIVOT_Y = -0.6F;
    private static final float PIVOT_Z = -0.72F;

    private EmptyHandTransform() {
    }

    public static boolean hidden() {
        return ScaleMeConfig.customHandActive() && ScaleMeConfig.hideEmptyHand;
    }

    public static boolean isActive() {
        return ScaleMeConfig.customHandActive()
                && (ScaleMeConfig.emptyHandSize != 1.0F
                || ScaleMeConfig.emptyHandX != 0.0F
                || ScaleMeConfig.emptyHandY != 0.0F
                || ScaleMeConfig.emptyHandZ != 0.0F);
    }

    // Called right before the empty hand is drawn. False when it shouldn't be.
    public static boolean prepare(PoseStack poseStack, HumanoidArm arm) {
        if (hidden()) return false;
        if (isActive()) apply(poseStack, arm);
        return true;
    }

    public static void apply(PoseStack poseStack, HumanoidArm arm) {
        float mirror = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        poseStack.translate(mirror * ScaleMeConfig.emptyHandX, ScaleMeConfig.emptyHandY, -ScaleMeConfig.emptyHandZ);

        float size = ScaleMeConfig.emptyHandSize;
        if (size == 1.0F) return;

        float pivotX = mirror * PIVOT_X;
        poseStack.translate(pivotX, PIVOT_Y, PIVOT_Z);
        poseStack.scale(size, size, size);
        poseStack.translate(-pivotX, -PIVOT_Y, -PIVOT_Z);
    }
}