package com.github.kdgaming0.scaleme.mixin;

// EntityRenderState was added in 1.21.2.
//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.duck.RenderExtrasHolder;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements RenderExtrasHolder {
    @Unique
    private RenderExtrasHolder.Extras scaleme$extras;

    @Override
    public RenderExtrasHolder.Extras scaleme$extras() {
        if (scaleme$extras == null) scaleme$extras = new RenderExtrasHolder.Extras();
        return scaleme$extras;
    }
}
//?}
