package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.AxisAngle4f;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.Consumer;

/**
 * Reshapes the vanilla swing, whatever its style: the swing is drawn into a spare pose and split into its move and its
 * turn, which are scaled and applied instead.
 */
public final class SwingShape {
    private static final float VANILLA_ANGLE = 45.0F;

    private SwingShape() {
    }

    public static void apply(PoseStack poseStack, InteractionHand hand, HumanoidArm arm, boolean withMove, Consumer<PoseStack> vanillaSwing) {
        if (!ScaleMeConfig.customHandEnabled) {
            vanillaSwing.accept(poseStack);
            return;
        }
        boolean advanced = HandAnimations.advancedSwing(hand);
        float strength = advanced ? 1.0F : HandAnimations.swingStrength(hand);
        float moveX = withMove ? HandAnimations.swingMove(hand, Direction.Axis.X) : 1.0F;
        float moveY = withMove ? HandAnimations.swingMove(hand, Direction.Axis.Y) : 1.0F;
        float moveZ = withMove ? HandAnimations.swingMove(hand, Direction.Axis.Z) : 1.0F;
        boolean vanillaTurn = advanced ? isVanillaTurn(hand) : strength == 1.0F;
        if (vanillaTurn && moveX == 1.0F && moveY == 1.0F && moveZ == 1.0F) {
            vanillaSwing.accept(poseStack);
            return;
        }

        PoseStack swing = new PoseStack();
        vanillaSwing.accept(swing);
        Matrix4f pose = swing.last().pose();

        Vector3f move = pose.getTranslation(new Vector3f()).mul(moveX, moveY, moveZ);
        Quaternionf turn = pose.getNormalizedRotation(new Quaternionf());
        if (advanced) {
            turn = perAxisTurn(turn, hand, arm);
        } else if (strength != 1.0F) {
            AxisAngle4f angle = new AxisAngle4f().set(turn);
            if (angle.angle > Math.PI) angle.angle -= (float) (2.0 * Math.PI);
            angle.angle *= strength;
            turn.set(angle);
        }

        poseStack.translate(move.x, move.y, move.z);
        //? if >=26.3 {
        poseStack.rotate(turn);
        //?} else
        //poseStack.mulPose(turn);
    }

    private static boolean isVanillaTurn(InteractionHand hand) {
        return HandAnimations.swingTurn(hand, Direction.Axis.X) == 1.0F
                && HandAnimations.swingTurn(hand, Direction.Axis.Y) == 1.0F
                && HandAnimations.swingTurn(hand, Direction.Axis.Z) == 1.0F
                && HandAnimations.swingAngle(hand) == VANILLA_ANGLE;
    }

    public static float restAngle(InteractionHand hand) {
        if (!HandAnimations.advancedSwing(hand) || HandAnimations.swingTurnBack(hand)) return 0.0F;
        return HandAnimations.swingAngle(hand);
    }

    private static Quaternionf perAxisTurn(Quaternionf vanilla, InteractionHand hand, HumanoidArm arm) {
        float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        float vanillaAngle = side * VANILLA_ANGLE * Mth.DEG_TO_RAD;
        Quaternionf swing = new Quaternionf().rotationY(-vanillaAngle).mul(vanilla).rotateY(vanillaAngle);

        Matrix3f m = new Matrix3f().set(swing);
        float z = (float) Math.asin(Mth.clamp(m.m01, -1.0F, 1.0F));
        float y = (float) Math.atan2(-m.m02, m.m00);
        float x = (float) Math.atan2(-m.m21, m.m11);

        float angle = side * HandAnimations.swingAngle(hand) * Mth.DEG_TO_RAD;
        Quaternionf turn = new Quaternionf().rotationY(angle)
                .rotateY(y * HandAnimations.swingTurn(hand, Direction.Axis.Y))
                .rotateZ(z * HandAnimations.swingTurn(hand, Direction.Axis.Z))
                .rotateX(x * HandAnimations.swingTurn(hand, Direction.Axis.X))
                .rotateY(-angle);
        return turn;
    }
}
