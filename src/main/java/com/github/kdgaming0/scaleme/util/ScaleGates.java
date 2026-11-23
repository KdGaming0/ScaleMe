package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.override.ItemOverrides;
import com.github.kdgaming0.scaleme.config.override.MobOverrides;
import com.github.kdgaming0.scaleme.config.override.PlayerOverrides;
import com.github.kdgaming0.scaleme.preview.MenuPreview;

/**
 * Which features can change anything this frame, decided once per frame from the settings alone, so the rules run for
 * every entity only when one is on. A gate may be on when nothing changes (Hypixel limits are left out), never the
 * other way round. Refreshed at the start of each frame and whenever the menu or an override list changes something.
 */
public final class ScaleGates {
    static boolean sizes;
    static boolean otherEntities;
    static boolean tags;
    static boolean heldItems;
    static boolean culling;

    private ScaleGates() {
    }

    public static void refresh() {
        boolean preview = MenuPreview.showsSizes();
        boolean players = PlayerOverrides.anyEnabled();
        boolean mobs = MobOverrides.anyEnabled();
        otherEntities = ScaleMeConfig.otherEntityScale != 1.0F || mobs || preview;
        sizes = otherEntities || players || MobScales.configured() || ScaleMeConfig.ownerScale != 1.0F
                || ScaleMeConfig.othersScale != 1.0F || ScaleMeConfig.npcScale != 1.0F;
        tags = players || preview || NameTagScales.changesTags();
        heldItems = ScaleMeConfig.customHandEnabled && (players || mobs || preview || !ItemOverrides.all().isEmpty()
                || MenuPreview.edited() != null || ScaleMeConfig.heldItemSize != 1.0F || ScaleMeConfig.splitHeldItemSize
                && (ScaleMeConfig.ownerHeldItemSize != 1.0F || ScaleMeConfig.othersHeldItemSize != 1.0F
                || ScaleMeConfig.npcHeldItemSize != 1.0F || ScaleMeConfig.mobHeldItemSize != 1.0F));
        culling = sizes || ScaleMeConfig.droppedItemScale > 1.0F || NameTagScales.canEnlargeTags()
                || heldItems && EntityScales.canEnlargeHeldItems() || ArmorStandNameTags.canChangeLabels();
    }

    public static boolean heldItems() {
        return heldItems;
    }
}
