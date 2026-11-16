package com.github.kdgaming0.scaleme.duck;

import net.minecraft.world.entity.HumanoidArm;

/**
 * What Scale Me decides while a render state is extracted and reads back while it is drawn, stored on the state
 * itself. A value is only current if that frame's extraction wrote it.
 */
public interface RenderExtrasHolder {
    static RenderExtrasHolder of(Object renderState) {
        return (RenderExtrasHolder) renderState;
    }

    float scaleme$nameTagScale();

    void scaleme$setNameTagScale(float scale);

    // For renderers whose state has no scale of its own, such as the Ender Dragon's.
    float scaleme$modelScale();

    void scaleme$setModelScale(float scale);

    float scaleme$otherScale();

    void scaleme$setOtherScale(float scale);

    boolean scaleme$onGround();

    void scaleme$setOnGround(boolean onGround);

    float scaleme$restAngle();

    void scaleme$setRestAngle(float angle);

    float scaleme$heldItemScale(HumanoidArm arm);

    void scaleme$setHeldItemScales(float right, float left);

    boolean scaleme$swordBlocking();

    void scaleme$setSwordBlocking(boolean blocking);
}
