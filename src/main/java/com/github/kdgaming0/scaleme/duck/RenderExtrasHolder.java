package com.github.kdgaming0.scaleme.duck;

import net.minecraft.world.entity.HumanoidArm;

/**
 * What Scale Me decides while a render state is extracted and reads back while it is drawn. Render states are reused
 * from frame to frame, so a value is only current if that frame's extraction wrote it.
 */
public interface RenderExtrasHolder {
    Extras scaleme$extras();

    final class Extras {
        public float nameTagScale = 1.0F;
        // For renderers whose state has no scale of its own, such as the Ender Dragon's.
        public float modelScale = 1.0F;
        public float otherScale = 1.0F;
        public boolean onGround;
        public float restAngle;
        public float rightHeldItemScale = 1.0F;
        public float leftHeldItemScale = 1.0F;

        public static Extras of(Object renderState) {
            return ((RenderExtrasHolder) renderState).scaleme$extras();
        }

        public float heldItemScale(HumanoidArm arm) {
            return arm == HumanoidArm.RIGHT ? rightHeldItemScale : leftHeldItemScale;
        }
    }
}
