package com.github.kdgaming0.scaleme.config;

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

    private static void count() {
        List<MobOverride> all = all();
        if (countedRevision == revision()) return;
        countedRevision = revision();
        anyEnabled = false;
        anyNameEntry = false;
        anyHides = false;
        for (MobOverride override : all) {
            if (!override.enabled) continue;
            anyEnabled = true;
            if (override.visibility == OverrideVisibility.HIDE) anyHides = true;
            for (MobOverride.Entry entry : override.entries) {
                if (entry.type == MobOverride.Type.NAME) {
                    anyNameEntry = true;
                    break;
                }
            }
        }
    }

    public static String snapshot() {
        return LIST.snapshot();
    }

    public static void restore(String snapshot) {
        LIST.restore(snapshot);
    }

    public static void save() {
        LIST.save();
    }

    // Leave fields missing from a hand-edited file null.
    private static void fillMissing(MobOverride override) {
        if (override.name == null) override.name = "";
        if (override.visibility != OverrideVisibility.HIDE) override.visibility = OverrideVisibility.DEFAULT;
        if (override.entries == null) override.entries = new ArrayList<>();
        override.entries.removeIf(entry -> entry == null || entry.type == null);
        override.entries.forEach(entry -> {
            if (entry.value == null) entry.value = "";
        });
        override.scale = Float.isNaN(override.scale) ? 1.0f : Mth.clamp(override.scale, 0.1f, 5.0f);
        override.heldItemScale = Float.isNaN(override.heldItemScale) ? 1.0f : Mth.clamp(override.heldItemScale, 0.1f, 3.0f);
    }
}
