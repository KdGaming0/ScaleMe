package com.github.kdgaming0.scaleme.util;

//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;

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

        double itemTop = DroppedItemPhysics.itemTop(state);
        state.nameTagAttachment = state.nameTagAttachment.add(0.0D, (scale - 1.0D) * itemTop, 0.0D);
    }
}
//?}
