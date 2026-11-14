package com.github.kdgaming0.scaleme.duck;

import net.minecraft.world.entity.HumanoidArm;

public interface HeldItemScaleHolder {
    float scaleme$getHeldItemScale(HumanoidArm arm);

    void scaleme$setHeldItemScales(float right, float left);
}
