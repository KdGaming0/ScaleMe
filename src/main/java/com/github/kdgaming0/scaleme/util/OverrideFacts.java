package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.duck.OverrideFactsHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

/**
 * What an entity remembers for matching overrides: the override it last matched, and the floating labels found above
 * it, so name entries can match those. A player's holds a player override, any other entity's an entity override.
 */
public final class OverrideFacts<T> {
    private static final int LABEL_EXPIRY_TICKS = 20;

    public T override;
    private int bucket = -1;
    private int revision = -1;
    private String typeId;
    private final Map<Integer, Label> labels = new HashMap<>();

    public static <T> OverrideFacts<T> of(Entity entity) {
        return ((OverrideFactsHolder) entity).scaleme$overrideFacts();
    }

    /**
     * Whether {@link #override} is due for another lookup: every 4 ticks, or when the overrides changed. Asking
     * counts as looking it up.
     */
    public boolean stale(Entity owner, int overridesRevision) {
        int now = EntityScales.refreshBucket(owner);
        if (bucket == now && revision == overridesRevision) return false;
        bucket = now;
        revision = overridesRevision;
        return true;
    }

    // An entity never changes type.
    public String typeId(Entity owner) {
        if (typeId == null) typeId = MobScales.typeId(owner);
        return typeId;
    }

    public void recordLabel(Entity owner, ArmorStand stand) {
        labels.put(stand.getId(), new Label(Text.of(plain(stand.getDisplayName())), owner.tickCount));
    }

    /**
     * Whether a label seen above the entity within the last second passes. Older labels are forgotten.
     */
    public boolean anyLabel(Entity owner, Predicate<Text> matches) {
        Iterator<Label> seen = labels.values().iterator();
        while (seen.hasNext()) {
            Label label = seen.next();
            if (owner.tickCount - label.seenAt > LABEL_EXPIRY_TICKS || label.seenAt > owner.tickCount) {
                seen.remove();
            } else if (matches.test(label.text)) {
                return true;
            }
        }
        return false;
    }

    /**
     * The text of the label seen last, or null when there is none.
     */
    public String newestLabel() {
        Label newest = null;
        for (Label label : labels.values()) {
            if (!label.text.plain().isBlank() && (newest == null || label.seenAt > newest.seenAt)) newest = label;
        }
        return newest == null ? null : newest.text.plain().trim();
    }

    public static String plain(Component text) {
        String plain = ChatFormatting.stripFormatting(text.getString());
        return plain == null ? "" : plain;
    }

    /**
     * A name or label as shown, and lowercased once for the entries that match it.
     */
    public record Text(String plain, String lower) {
        public static Text of(String plain) {
            return new Text(plain, plain.toLowerCase(Locale.ROOT));
        }
    }

    private record Label(Text text, int seenAt) {
    }
}
