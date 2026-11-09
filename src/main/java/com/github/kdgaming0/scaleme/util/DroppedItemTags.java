package com.github.kdgaming0.scaleme.util;

//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/**
 * Raises a dropped item's name tag so it stays just above the scaled item.
 */
public final class DroppedItemTags {
    private DroppedItemTags() {
    }

    public static void raise(ItemEntityRenderState state) {
        if (!ScaleMeConfig.moveNameTagWithScale) return;

        float scale = EntityScales.droppedItemScale();
        if (scale == 1.0F || state.nameTagAttachment == null || state.item.isEmpty()) return;

        AABB bounds = state.item.getModelBoundingBox();
        float bob = Mth.sin(state.ageInTicks / 10.0F + state.bobOffset) * 0.1F + 0.1F;
        double itemTop = bob + 0.0625D + bounds.getYsize();

        state.nameTagAttachment = state.nameTagAttachment.add(0.0D, (scale - 1.0D) * itemTop, 0.0D);
    }
}
//?}
