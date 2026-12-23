package com.github.kdgaming0.scaleme.util;

import net.minecraft.world.entity.LivingEntity;
//? if >=1.21 {
import net.minecraft.world.entity.Pose;
//?}

/**
 * The size of the model an inventory screen shows. The model itself is drawn at normal size and the size of the whole
 * drawing is changed instead, so it stays centred, and it never grows out of its box.
 */
public final class InventoryModels {
    private InventoryModels() {
    }

    //? if >=1.21 {
    // Room, in blocks, for hair and shoes: they reach past the entity's height when the model tilts toward the mouse.
    private static final float MARGIN = 0.15F;

    /**
     * {@code size} is vanilla's, in pixels per block, and {@code offsetY} how far below the middle it draws the model.
     */
    public static float size(LivingEntity entity, float size, int boxHeight, float offsetY) {
        float scale = EntityScales.modelScale(entity);
        if (scale == 1.0F) return size;
        // Standing height, so sneaking or swimming doesn't change the limit.
        float height = entity.getDimensions(Pose.STANDING).height() / entity.getScale();
        return size * Math.min(scale, Math.max(1.0F, boxHeight / ((height + 2.0F * offsetY + MARGIN) * size)));
    }
    //?} else {
    /*// 1.20.1 doesn't say how big the box is. This just fits the smallest one, in the creative inventory.
    private static final float LARGEST = 1.05F;

    public static float size(LivingEntity entity, float size) {
        return size * Math.min(EntityScales.modelScale(entity), LARGEST);
    }
    *///?}
}
