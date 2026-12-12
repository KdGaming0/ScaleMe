package com.github.kdgaming0.scaleme.config.override;

//? if >=1.21.9
import com.github.kdgaming0.scaleme.util.HypixelParty;
import com.google.gson.reflect.TypeToken;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * The player overrides, saved to their own file. Call {@link #changed()} after editing entries, order or the on/off switch.
 */
public final class PlayerOverrides {
    private static final OverrideList<PlayerOverride, PlayerOverride.Entry> LIST = new OverrideList<>("player",
            new TypeToken<List<PlayerOverride>>() {
            }.getType(), PlayerOverrides::fillMissing);

    private static int countedRevision = -1;
    private static boolean anyEnabled;
    private static boolean anyHides;
    private static boolean anyHighlights;
    private static boolean anyThroughWallsHighlights;

    private PlayerOverrides() {
    }

    public static OverrideList<PlayerOverride, PlayerOverride.Entry> list() {
        return LIST;
    }

    public static List<PlayerOverride> all() {
        return LIST.all();
    }

    public static void changed() {
        LIST.changed();
    }

    public static int revision() {
        return LIST.revision();
    }

    /**
     * Some enabled override has an entry that can match someone: My Party while in a Hypixel party, or a name that is
     * not blank and not a broken regex.
     */
    public static boolean anyEnabled() {
        count();
        return anyEnabled;
    }

    public static boolean anyHides() {
        count();
        return anyHides;
    }

    public static boolean anyHighlights() {
        count();
        return anyHighlights;
    }

    public static boolean anyThroughWallsHighlights() {
        count();
        return anyThroughWallsHighlights;
    }

    private static void count() {
        List<PlayerOverride> all = all();
        if (countedRevision == revision()) return;
        countedRevision = revision();
        anyEnabled = false;
        anyHides = false;
        anyHighlights = false;
        anyThroughWallsHighlights = false;
        for (PlayerOverride override : all) {
            if (!override.enabled || override.entries.stream().noneMatch(PlayerOverrides::canMatch))
                continue;
            anyEnabled = true;
            if (override.visibility == OverrideVisibility.HIDE) anyHides = true;
            if (override.highlight) {
                anyHighlights = true;
                if (override.highlightThroughWalls) anyThroughWallsHighlights = true;
            }
        }
    }

    // HypixelParty calls changed() when the party changes, so the count follows it.
    private static boolean canMatch(PlayerOverride.Entry entry) {
        if (entry.hasText()) return !entry.value.trim().isEmpty() && !entry.isBroken();
        // My Party needs Hypixel's party, known from 1.21.9.
        //? if >=1.21.9 {
        return HypixelParty.inParty();
        //?} else
        //return false;
    }

    // Leave fields missing from a hand-edited file null.
    private static void fillMissing(PlayerOverride override) {
        if (override.name == null) override.name = "";
        if (override.visibility == null) override.visibility = OverrideVisibility.DEFAULT;
        if (override.entries == null) override.entries = new ArrayList<>();
        override.scale = clamp(override.scale);
        override.nameTagScale = clamp(override.nameTagScale);
        override.heldItemScale = Float.isNaN(override.heldItemScale) ? 1.0f : Math.clamp(override.heldItemScale, 0.1f, 3.0f);
        override.highlightColor = HighlightColors.normalize(override.highlightColor);
    }

    private static float clamp(float scale) {
        return Float.isNaN(scale) ? 1.0f : Math.clamp(scale, 0.1f, 5.0f);
    }
}
