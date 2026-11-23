package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.ScaleGates;
import com.github.kdgaming0.scaleme.util.SwordBlocking;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.10
import com.github.kdgaming0.scaleme.util.LookedAt;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    // Once per frame, before anything is drawn.
    @Inject(method = "runTick(Z)V", at = @At("HEAD"))
    private void scaleme$refreshGates(boolean tick, CallbackInfo ci) {
        ScaleGates.refresh();
    }

    @WrapOperation(
            method = "handleKeybinds()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;cycle()Lnet/minecraft/client/CameraType;")
    )
    private CameraType scaleme$skipPerspective(CameraType current, Operation<CameraType> original) {
        return ThirdPersonCamera.next(original.call(current), original::call);
    }

    @WrapOperation(
            method = "startUseItem()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;useItem(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"
            )
    )
    private InteractionResult scaleme$rememberItemUse(MultiPlayerGameMode gameMode, Player player, InteractionHand hand,
                                                      Operation<InteractionResult> original) {
        SwordBlocking.usedItem(hand);
        return original.call(gameMode, player, hand);
    }

    //? if >=1.21.10 {
    @Inject(method = "tick()V", at = @At("TAIL"))
    private void scaleme$rememberLookedAt(CallbackInfo ci) {
        LookedAt.tick((Minecraft) (Object) this);
    }
    //?}
}
