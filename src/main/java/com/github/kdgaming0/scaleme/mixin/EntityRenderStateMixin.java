package com.github.kdgaming0.scaleme.mixin;

// EntityRenderState was added in 1.21.2.
//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.duck.DroppedItemStateHolder;
import com.github.kdgaming0.scaleme.duck.ModelScaleHolder;
import com.github.kdgaming0.scaleme.duck.NameTagScaleHolder;
import com.github.kdgaming0.scaleme.duck.OtherScaleHolder;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements NameTagScaleHolder, DroppedItemStateHolder, ModelScaleHolder, OtherScaleHolder {
    @Unique
    private float scaleme$nameTagScale = 1.0F;

    @Unique
    private float scaleme$modelScale = 1.0F;

    @Unique
    private float scaleme$otherScale = 1.0F;

    @Unique
    private boolean scaleme$onGround;

    @Unique
    private float scaleme$restAngle;

    @Override
    public float scaleme$getNameTagScale() {
        return scaleme$nameTagScale;
    }

    @Override
    public void scaleme$setNameTagScale(float scale) {
        scaleme$nameTagScale = scale;
    }

    @Override
    public float scaleme$getModelScale() {
        return scaleme$modelScale;
    }

    @Override
    public void scaleme$setModelScale(float scale) {
        scaleme$modelScale = scale;
    }

    @Override
    public float scaleme$getOtherScale() {
        return scaleme$otherScale;
    }

    @Override
    public void scaleme$setOtherScale(float scale) {
        scaleme$otherScale = scale;
    }

    @Override
    public boolean scaleme$isOnGround() {
        return scaleme$onGround;
    }

    @Override
    public void scaleme$setOnGround(boolean onGround) {
        scaleme$onGround = onGround;
    }

    @Override
    public float scaleme$getRestAngle() {
        return scaleme$restAngle;
    }

    @Override
    public void scaleme$setRestAngle(float angle) {
        scaleme$restAngle = angle;
    }
}
//?}
