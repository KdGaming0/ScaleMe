package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

//? if >=26.3
import net.minecraft.world.item.component.SwingAnimation;

public final class SwingTiming {
    private static InteractionHand startedHand;
    private static int startedTicks;
    private static float startedExact;

    private SwingTiming() {
    }

    public static boolean isCustomized(InteractionHand hand) {
        return ScaleMeConfig.customHandEnabled
                && (HandAnimations.swingSpeed(hand) != 1.0F
                || HandAnimations.ignoreHaste(hand)
                || HandAnimations.ignoreMiningFatigue(hand));
    }

    public static float exactDuration(LivingEntity entity, float baseDuration, InteractionHand hand) {
        float speed = HandAnimations.swingSpeed(hand);
        float duration = baseDuration;
        if (speed <= 0.0F || duration <= 0.0F) return 0.0F;

        if (MobEffectUtil.hasDigSpeed(entity)) {
            if (!HandAnimations.ignoreHaste(hand)) duration -= 1 + MobEffectUtil.getDigSpeedAmplification(entity);
        } else {
            //? if >=1.21.5 {
            MobEffectInstance fatigue = entity.getEffect(MobEffects.MINING_FATIGUE);
            //?} else
            //MobEffectInstance fatigue = entity.getEffect(MobEffects.DIG_SLOWDOWN);
            if (fatigue != null && !HandAnimations.ignoreMiningFatigue(hand))
                duration += (1 + fatigue.getAmplifier()) * 2;
        }

        return Math.max(duration / speed, 1.0F);
    }

    //? if >=26.3 {
    public static boolean start(LivingEntity entity, InteractionHand hand, SwingAnimation animation, int vanillaTicks,
                                Starter starter) {
        float exact = isCustomized(hand) ? exactDuration(entity, animation.duration(), hand) : 0.0F;
        int ticks = exact > 0.0F ? Mth.ceil(exact) : vanillaTicks;

        boolean started = starter.start(ticks);
        if (started) remember(hand, ticks, exact);
        return started;
    }

    @FunctionalInterface
    public interface Starter {
        boolean start(int durationTicks);
    }
    //?} else {
    /*public static int durationTicks(LivingEntity entity, InteractionHand hand, float baseDuration, int vanillaTicks) {
        float exact = isCustomized(hand) ? exactDuration(entity, baseDuration, hand) : 0.0F;
        int ticks = exact > 0.0F ? Mth.ceil(exact) : vanillaTicks;
        remember(hand, ticks, exact);
        return ticks;
    }
    *///?}

    public static float startedExactDuration(InteractionHand hand, int durationTicks) {
        return hand == startedHand && durationTicks == startedTicks ? startedExact : 0.0F;
    }

    // The game counts whole ticks, so stretch progress back to the exact duration the swing started with.
    public static float retime(InteractionHand hand, int durationTicks, float progress) {
        float exactDuration = startedExactDuration(hand, durationTicks);
        if (exactDuration <= 0.0F) return progress;
        return Math.min(progress * durationTicks / exactDuration, 1.0F);
    }

    // The duration of the swing the game counts in, as remembered by durationTicks.
    //? if <26.3 {
    /*public static int startedTicks() {
        return startedTicks;
    }
    *///?}

    private static void remember(InteractionHand hand, int ticks, float exact) {
        startedHand = hand;
        startedTicks = ticks;
        startedExact = exact;
    }
}
