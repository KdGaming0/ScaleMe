package com.github.kdgaming0.scaleme.config.override;

import com.google.gson.reflect.TypeToken;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * The mob overrides, saved to their own file. Call {@link #changed()} after editing entries, order or the on/off switch.
 */
public final class MobOverrides {
    private static final OverrideList<MobOverride, MobOverride.Entry> LIST = new OverrideList<>("mob",
            new TypeToken<List<MobOverride>>() {
            }.getType(), MobOverrides::fillMissing);

    private static int countedRevision = -1;
    private static boolean anyEnabled;
    private static boolean anyNameEntry;
    private static boolean anyHides;
    private static boolean anyHighlights;
    private static boolean anyThroughWallsHighlights;

    private MobOverrides() {
    }

    public static OverrideList<MobOverride, MobOverride.Entry> list() {
        return LIST;
    }

    public static List<MobOverride> all() {
        return LIST.all();
    }

    public static void changed() {
        LIST.changed();
    }

    public static int revision() {
        return LIST.revision();
    }

    public static boolean anyEnabled() {
        count();
        return anyEnabled;
    }

    /**
     * Some enabled override matches by name, so floating labels have to be linked to the mobs under them.
     */
    public static boolean anyNameEntry() {
        count();
        return anyNameEntry;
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
        List<MobOverride> all = all();
        if (countedRevision == revision()) return;
        countedRevision = revision();
        anyEnabled = false;
        anyNameEntry = false;
        anyHides = false;
        anyHighlights = false;
        anyThroughWallsHighlights = false;
        for (MobOverride override : all) {
            if (!override.enabled) continue;
            anyEnabled = true;
            if (override.visibility == OverrideVisibility.HIDE) anyHides = true;
            if (override.highlight) {
                anyHighlights = true;
                if (override.highlightThroughWalls) anyThroughWallsHighlights = true;
            }
            for (MobOverride.Entry entry : override.entries) {
                if (entry.type == MobOverride.Type.NAME) {
                    anyNameEntry = true;
                    break;
                }
            }
        }
    }

    // Leave fields missing from a hand-edited file null.
    private static void fillMissing(MobOverride override) {
        if (override.name == null) override.name = "";
        if (override.visibility != OverrideVisibility.HIDE) override.visibility = OverrideVisibility.DEFAULT;
        if (override.entries == null) override.entries = new ArrayList<>();
        override.scale = Float.isNaN(override.scale) ? 1.0f : Math.clamp(override.scale, 0.1f, 5.0f);
        override.heldItemScale = Float.isNaN(override.heldItemScale) ? 1.0f : Math.clamp(override.heldItemScale, 0.1f, 3.0f);
        override.highlightColor = HighlightColors.normalize(override.highlightColor);
    }
}
