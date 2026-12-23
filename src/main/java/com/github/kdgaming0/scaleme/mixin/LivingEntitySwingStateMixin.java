package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.SwingRepeats;
import com.github.kdgaming0.scaleme.util.SwingTiming;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.SwingAnimation;
import org.spongepowered.asm.mixin.Mixin;

// Hooked here rather than in LivingEntity.swing, because some mods start swings by calling startIfAble directly.
@Mixin(LivingEntity.SwingState.class)
public abstract class LivingEntitySwingStateMixin {
    @WrapMethod(method = "startIfAble")
    private boolean scaleme$customSwing(InteractionHand hand, SwingAnimation animation, int vanillaTicks,
                                        Operation<Boolean> original) {
        // The state doesn't know its entity, and the integrated server's copy of the player has its own.
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || ((LivingEntityAccessor) player).scaleme$swingState() != (Object) this)
            return original.call(hand, animation, vanillaTicks);

        LivingEntity.SwingDescription current = player.getCurrentSwing();
        if (SwingRepeats.blocksSwing(hand, current != null && current.hand() == hand && player.isSwinging()))
            return false;

        return SwingTiming.start(player, hand, animation, vanillaTicks,
                ticks -> original.call(hand, animation, ticks));
    }
}
