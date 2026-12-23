package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;

/**
 * Repeated Swings, own player only: whether a new swing may start. With the attack button held down, First Swing Only
 * drops the main hand's repeated swings and Hold at Bottom draws the main hand at the bottom of its swing.
 */
public final class SwingRepeats {
    private static final float BOTTOM = 0.25F;
    private static final int MAX_GAP_TICKS = 2;

    private static int lastSwingTick = Integer.MIN_VALUE / 2;
    private static boolean holding;
    private static boolean atBottom;

    private SwingRepeats() {
    }

    public static boolean blocksSwing(InteractionHand hand, boolean handSwinging) {
        return switch (HandAnimations.repeatedSwings(hand)) {
            case RESTART -> false;
            case FINISH_FIRST -> handSwinging;
            case FIRST_SWING_ONLY -> hand == InteractionHand.MAIN_HAND && recordSwing();
            case HOLD_AT_BOTTOM -> {
                if (hand == InteractionHand.MAIN_HAND) recordSwing();
                yield false;
            }
        };
    }

    /** Returns whether this swing repeats the last one while the attack button stays held. */
    private static boolean recordSwing() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return false;
        boolean repeated = attackHeld() && player.tickCount - lastSwingTick <= MAX_GAP_TICKS;
        lastSwingTick = player.tickCount;
        if (repeated) {
            holding = true;
        } else {
            holding = false;
            atBottom = false;
        }
        return repeated;
    }

    public static float progress(InteractionHand hand, float progress) {
        if (!holding || hand != InteractionHand.MAIN_HAND) return progress;
        LocalPlayer player = Minecraft.getInstance().player;
        if (!attackHeld() || player == null || player.tickCount - lastSwingTick > MAX_GAP_TICKS
                || HandAnimations.repeatedSwings(hand) != ScaleMeConfig.RepeatedSwings.HOLD_AT_BOTTOM) {
            holding = false;
            atBottom = false;
            return progress;
        }
        if (progress >= BOTTOM) atBottom = true;
        return atBottom ? BOTTOM : progress;
    }

    private static boolean attackHeld() {
        return Minecraft.getInstance().options.keyAttack.isDown();
    }
}
