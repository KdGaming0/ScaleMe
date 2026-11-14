package com.github.kdgaming0.scaleme.config;

import com.google.gson.reflect.TypeToken;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The player overrides, saved to their own file. Call {@link #changed()} after editing entries, order or the on/off switch.
 */
public final class PlayerOverrides {
    private static final OverrideList<PlayerOverride, PlayerOverride.Entry> LIST = new OverrideList<>("player",
            new TypeToken<List<PlayerOverride>>() {
            }.getType(), PlayerOverrides::fillMissing);

    private static int countedRevision = -1;
    private static boolean anyEnabled;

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
     * Some enabled override has an entry that can match someone: not blank, and not a broken regex.
     */
    public static boolean anyEnabled() {
        List<PlayerOverride> all = all();
        if (countedRevision != revision()) {
            countedRevision = revision();
            anyEnabled = all.stream().anyMatch(override -> override.enabled && override.entries.stream()
                    .anyMatch(entry -> !entry.value.trim().isEmpty() && !entry.isBroken()));
        }
        return anyEnabled;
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
    private static void fillMissing(PlayerOverride override) {
        if (override.name == null) override.name = "";
        if (override.entries == null) override.entries = new ArrayList<>();
        override.entries.removeIf(Objects::isNull);
        override.entries.forEach(entry -> {
            if (entry.value == null) entry.value = "";
        });
        override.scale = clamp(override.scale);
        override.nameTagScale = clamp(override.nameTagScale);
        override.heldItemScale = Float.isNaN(override.heldItemScale) ? 1.0f : Mth.clamp(override.heldItemScale, 0.1f, 3.0f);
    }

    private static float clamp(float scale) {
        return Float.isNaN(scale) ? 1.0f : Mth.clamp(scale, 0.1f, 5.0f);
    }
}
