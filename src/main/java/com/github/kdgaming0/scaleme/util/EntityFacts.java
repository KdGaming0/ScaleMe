package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.duck.EntityFactsHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

/**
 * What Scale Me remembers about an entity between frames, created the first time it is needed. For matching overrides:
 * the override it last matched, and the floating labels found above it, so name entries can match those. A player's
 * holds a player override, any other entity's an entity override. Also its name tag width, its held items' override
 * matches and, for an armor stand, its label layout.
 */
public final class EntityFacts<T> {
    private static final int LABEL_EXPIRY_TICKS = 20;

    public T override;
    private int bucket = -1;
    private int revision = -1;
    private String typeId;
    private Map<Integer, Label> labels;

    public int tagWidth;
    public int tagWidthBucket = -1;
    public boolean losVisible;
    public int losBucket = -1;
    public AABB cullBase;
    public double cullH;
    public double cullV;
    public AABB cullExpanded;
    public ItemStack itemBoundsStack;
    public int itemBoundsBucket = -1;
    public AABB itemBounds;
    private HandOverrides.HeldFacts[] held;
    private ArmorStandNameTags.Layout layout;

    public static <T> EntityFacts<T> of(Entity entity) {
        return ((EntityFactsHolder) entity).scaleme$facts();
    }

    public static boolean isInLevel(Entity entity) {
        return ((EntityFactsHolder) entity).scaleme$isInLevel();
    }

    public HandOverrides.HeldFacts held(int slot) {
        if (held == null)
            held = new HandOverrides.HeldFacts[]{new HandOverrides.HeldFacts(), new HandOverrides.HeldFacts()};
        return held[slot];
    }

    public ArmorStandNameTags.Layout layout() {
        if (layout == null) layout = new ArmorStandNameTags.Layout();
        return layout;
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
        if (labels == null) labels = new HashMap<>(4);
        labels.put(stand.getId(), new Label(Text.of(plain(stand.getDisplayName())), owner.tickCount));
    }

    /**
     * Whether a label seen above the entity within the last second passes. Older labels are forgotten.
     */
    public boolean anyLabel(Entity owner, Predicate<Text> matches) {
        if (labels == null || labels.isEmpty()) return false;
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
        if (labels == null || labels.isEmpty()) return null;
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
