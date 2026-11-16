// 1.21.2+ only. EntityRendererMixin covers armor stands on older versions.

package com.github.kdgaming0.scaleme.mixin;

//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.duck.RenderExtrasHolder;
import com.github.kdgaming0.scaleme.duck.StandLayoutHolder;
import com.github.kdgaming0.scaleme.util.ArmorStandNameTags;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorStandRenderer.class)
public abstract class ArmorStandRendererMixin {

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/decoration/ArmorStand;Lnet/minecraft/client/renderer/entity/state/ArmorStandRenderState;F)V",
            at = @At("TAIL")
    )
    private void scaleme$layoutNameTag(ArmorStand entity, ArmorStandRenderState state, float partialTicks, CallbackInfo callbackInfo) {
        if (state.nameTag == null || state.nameTagAttachment == null) return;

        StandLayoutHolder.Layout layout = ArmorStandNameTags.resolve(entity);
        if (layout == null) return;

        RenderExtrasHolder.of(state).scaleme$setNameTagScale(layout.tagScale);

        if (layout.tagYOffset != 0.0D) {
            state.nameTagAttachment = state.nameTagAttachment.add(0.0D, layout.tagYOffset, 0.0D);
        }
    }
}
//?}
