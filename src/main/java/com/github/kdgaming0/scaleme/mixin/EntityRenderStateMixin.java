package com.github.kdgaming0.scaleme.mixin;

// EntityRenderState was added in 1.21.2.
//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.duck.RenderExtrasHolder;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

// Fields on the state rather than an object of their own: the game makes new render states every frame.
@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements RenderExtrasHolder {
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
    @Unique
    private float scaleme$rightHeldItemScale = 1.0F;
    @Unique
    private float scaleme$leftHeldItemScale = 1.0F;
    @Unique
    private boolean scaleme$swordBlocking;

    @Override
    public float scaleme$nameTagScale() {
        return scaleme$nameTagScale;
    }

    @Override
    public void scaleme$setNameTagScale(float scale) {
        scaleme$nameTagScale = scale;
    }

    @Override
    public float scaleme$modelScale() {
        return scaleme$modelScale;
    }

    @Override
    public void scaleme$setModelScale(float scale) {
        scaleme$modelScale = scale;
    }

    @Override
    public float scaleme$otherScale() {
        return scaleme$otherScale;
    }

    @Override
    public void scaleme$setOtherScale(float scale) {
        scaleme$otherScale = scale;
    }

    @Override
    public boolean scaleme$onGround() {
        return scaleme$onGround;
    }

    @Override
    public void scaleme$setOnGround(boolean onGround) {
        scaleme$onGround = onGround;
    }

    @Override
    public float scaleme$restAngle() {
        return scaleme$restAngle;
    }

    @Override
    public void scaleme$setRestAngle(float angle) {
        scaleme$restAngle = angle;
    }

    @Override
    public float scaleme$heldItemScale(HumanoidArm arm) {
        return arm == HumanoidArm.RIGHT ? scaleme$rightHeldItemScale : scaleme$leftHeldItemScale;
    }

    @Override
    public void scaleme$setHeldItemScales(float right, float left) {
        scaleme$rightHeldItemScale = right;
        scaleme$leftHeldItemScale = left;
    }

    @Override
    public boolean scaleme$swordBlocking() {
        return scaleme$swordBlocking;
    }

    @Override
    public void scaleme$setSwordBlocking(boolean blocking) {
        scaleme$swordBlocking = blocking;
    }
}
//?}
