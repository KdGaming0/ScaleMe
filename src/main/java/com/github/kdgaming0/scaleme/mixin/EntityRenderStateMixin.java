package com.github.kdgaming0.scaleme.mixin;

// EntityRenderState was added in 1.21.2.
//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.duck.NameTagScaleHolder;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements NameTagScaleHolder {
    @Unique
    private float scaleme$nameTagScale = 1.0F;

    @Override
    public float scaleme$getNameTagScale() {
        return scaleme$nameTagScale;
    }

    @Override
    public void scaleme$setNameTagScale(float scale) {
        scaleme$nameTagScale = scale;
    }
}
//?}
