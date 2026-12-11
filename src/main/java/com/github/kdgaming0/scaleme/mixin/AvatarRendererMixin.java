package com.github.kdgaming0.scaleme.mixin;

import com.github.kdgaming0.scaleme.util.EntityScales;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.github.kdgaming0.scaleme.util.NameTagScales;

//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.duck.RenderExtrasHolder;
import com.github.kdgaming0.scaleme.util.SwordBlocking;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
//?} else {
/*import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?}

//? if >=1.21.2 {
@Mixin(AvatarRenderer.class)
//?} else
//@Mixin(PlayerRenderer.class)
public abstract class AvatarRendererMixin {
    //? if >=1.21.2 {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL")
    )
    private void scaleme$applyScale(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        // Before 26.1 the player's renderer sets the score line itself, after the name tag is decided.
        //? if <26.1
        //if (state.nameTag == null && NameTagScales.isNameTagTooFar(entity)) state.scoreText = null;
        RenderExtrasHolder.of(state).scaleme$setSwordBlocking(SwordBlocking.thirdPerson(entity));
        float scale = EntityScales.modelScale(entity);
        if (scale == 1.0f) return;

        state.scale *= scale;

        if ((state.nameTag != null || state.scoreText != null) && state.nameTagAttachment != null && ScaleMeConfig.moveNameTagWithScale) {
            state.nameTagAttachment = state.nameTagAttachment.scale(scale);
        }
    }
    //?} else {
    /*@Inject(
            method = "scale(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;F)V",
            at = @At("TAIL")
    )
    private void scaleme$applyScale(AbstractClientPlayer player, PoseStack poseStack, float partialTicks, CallbackInfo ci) {
        float scale = EntityScales.modelScale(player);
        if (scale != 1.0F) {
            poseStack.scale(scale, scale, scale);
        }
    }

    // Keeps the gap between the below-name score line and the name proportional to the tag.
    @ModifyArg(
            method = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"),
            index = 1
    )
    private float scaleme$scaleScoreGap(float gap, @Local(argsOnly = true) AbstractClientPlayer player) {
        return gap * NameTagScales.nameTagScale(player);
    }
    *///?}
}
