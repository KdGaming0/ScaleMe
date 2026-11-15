package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.PlayerOverride;
import com.github.kdgaming0.scaleme.config.PlayerOverrides;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.DoubleSupplier;
import java.util.regex.Pattern;

/**
 * Finds the player override for another player or an NPC: the first enabled one in the list with a name entry that
 * matches the player's name, its name with rank or team text, or, for an NPC, a floating label above it. Hypixel limits
 * are added by {@link EntityScales}, so read sizes there.
 */
public final class PlayerScales {
    private static final Map<Player, Preview> PREVIEW = new IdentityHashMap<>();
    private static Player ownerPreview;

    private PlayerScales() {
    }

    public static float modelScale(Player player, float fallback) {
        Preview preview = PREVIEW.isEmpty() ? null : PREVIEW.get(player);
        if (preview != null) return (float) preview.model.getAsDouble();
        PlayerOverride override = overrideFor(player);
        return override != null ? override.scale : fallback;
    }

    public static Float tagScale(Player player) {
        Preview preview = PREVIEW.isEmpty() ? null : PREVIEW.get(player);
        if (preview != null) return (float) preview.tag.getAsDouble();
        PlayerOverride override = overrideFor(player);
        return override != null ? override.nameTagScale : null;
    }

    public static PlayerOverride overrideFor(Player player) {
        if (!PlayerOverrides.anyEnabled()) return null;
        OverrideFacts<PlayerOverride> facts = OverrideFacts.of(player);
        if (facts.stale(player, PlayerOverrides.revision())) facts.override = first(player, facts);
        return facts.override;
    }

    public static void preview(Player player, DoubleSupplier model, DoubleSupplier tag) {
        PREVIEW.put(player, new Preview(model, tag, null));
    }

    /**
     * Also gives the preview player a held item size, as an open override's page does.
     */
    public static void preview(Player player, DoubleSupplier model, DoubleSupplier tag, DoubleSupplier heldItem) {
        PREVIEW.put(player, new Preview(model, tag, heldItem));
    }

    /**
     * The held item size a menu preview player was given, or null for any other player.
     */
    public static Float previewHeldItemScale(Player player) {
        Preview preview = PREVIEW.isEmpty() ? null : PREVIEW.get(player);
        return preview == null || preview.heldItem == null ? null : (float) preview.heldItem.getAsDouble();
    }

    public static void clearPreview() {
        PREVIEW.clear();
        ownerPreview = null;
    }

    public static void previewOwner(Player player) {
        ownerPreview = player;
    }

    public static boolean isOwnerPreview(Entity entity) {
        return entity == ownerPreview;
    }

    private static PlayerOverride first(Player player, OverrideFacts<PlayerOverride> facts) {
        for (PlayerOverride override : PlayerOverrides.all()) {
            if (override.enabled && matchesAny(override, player, facts)) return override;
        }
        return null;
    }

    private static boolean matchesAny(PlayerOverride override, Player player, OverrideFacts<PlayerOverride> facts) {
        String name = player.getName().getString();
        String shown = OverrideFacts.plain(player.getDisplayName());
        for (PlayerOverride.Entry entry : override.entries) {
            if (entry.value.trim().isEmpty()) continue;
            if (matches(entry, name) || matches(entry, shown) || facts.anyLabel(player, label -> matches(entry, label))) return true;
        }
        return false;
    }

    private static boolean matches(PlayerOverride.Entry entry, String text) {
        if (entry.regex) {
            Pattern pattern = entry.pattern();
            return pattern != null && pattern.matcher(text).find();
        }
        return text.trim().toLowerCase(Locale.ROOT).equals(entry.value.trim().toLowerCase(Locale.ROOT));
    }

    private record Preview(DoubleSupplier model, DoubleSupplier tag, DoubleSupplier heldItem) {
    }
}
