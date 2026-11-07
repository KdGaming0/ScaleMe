package com.github.kdgaming0.scaleme.util;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.AxisAngle4f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.Consumer;

public final class SwingShape {
    private SwingShape() {
    }

    public static void apply(PoseStack poseStack, float strength, float movement, Consumer<PoseStack> vanillaSwing) {
        PoseStack swing = new PoseStack();
        vanillaSwing.accept(swing);
        Matrix4f pose = swing.last().pose();

        Vector3f move = pose.getTranslation(new Vector3f()).mul(movement);
        AxisAngle4f turn = new AxisAngle4f().set(pose.getNormalizedRotation(new Quaternionf()));
        if (turn.angle > Math.PI) turn.angle -= (float) (2.0 * Math.PI);
        turn.angle *= strength;

        poseStack.translate(move.x, move.y, move.z);
        //? if >=26.3 {
        poseStack.rotate(new Quaternionf().set(turn));
        //?} else
        //poseStack.mulPose(new Quaternionf().set(turn));
    }
}
