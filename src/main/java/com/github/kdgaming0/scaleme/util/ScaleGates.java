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
    static boolean enlargeTags;
    static boolean distanceSize;
    static boolean heldItems;
    static boolean enlargeHeldItems;
    static boolean changeLabels;
    static boolean mobConfigured;
    static boolean anyHides;
    static boolean highlights;
    static boolean culling;

    private ScaleGates() {
    }

    public static void refresh() {
        //? if <1.21.2
        //InventoryModels.endDrawing();

        if (!ScaleMeConfig.modEnabled) {
            sizes = false;
            otherEntities = false;
            tags = false;
            enlargeTags = false;
            distanceSize = false;
            heldItems = false;
            enlargeHeldItems = false;
            changeLabels = false;
            mobConfigured = false;
            anyHides = false;
            highlights = false;
            culling = false;
            return;
        }
        boolean preview = MenuPreview.showsSizes();
        boolean players = PlayerOverrides.anyEnabled();
        boolean mobs = MobOverrides.anyEnabled();
        mobConfigured = MobScales.configured();
        otherEntities = ScaleMeConfig.otherEntityScale != 1.0F || mobs || preview;
        sizes = otherEntities || players || mobConfigured || ScaleMeConfig.ownerScale != 1.0F
                || ScaleMeConfig.othersScale != 1.0F || ScaleMeConfig.npcScale != 1.0F;
        distanceSize = NameTagScales.usesDistanceSize();
        tags = players || preview || distanceSize || NameTagScales.changesTagScale();
        enlargeTags = distanceSize || players || preview || NameTagScales.enlargesTagScale();
        heldItems = ScaleMeConfig.customHandActive() && (players || mobs || preview || !ItemOverrides.all().isEmpty()
                || MenuPreview.edited() != null || ScaleMeConfig.heldItemSize != 1.0F || ScaleMeConfig.splitHeldItemSize
                && (ScaleMeConfig.ownerHeldItemSize != 1.0F || ScaleMeConfig.othersHeldItemSize != 1.0F
                || ScaleMeConfig.npcHeldItemSize != 1.0F || ScaleMeConfig.mobHeldItemSize != 1.0F));
        enlargeHeldItems = heldItems && EntityScales.canEnlargeHeldItems();
        changeLabels = ArmorStandNameTags.canChangeLabels();
        anyHides = ScaleMeConfig.hideOtherPlayersMode != ScaleMeConfig.HideOtherPlayers.OFF
                || PlayerOverrides.anyHides() || MobOverrides.anyHides();
        highlights = MobOverrides.anyHighlights() || PlayerOverrides.anyHighlights();
        culling = sizes || ScaleMeConfig.droppedItemScale > 1.0F || enlargeTags
                || enlargeHeldItems || changeLabels;
    }

    public static boolean heldItems() {
        return heldItems;
    }
}
