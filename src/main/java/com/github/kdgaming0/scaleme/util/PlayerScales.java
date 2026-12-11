package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.github.kdgaming0.scaleme.config.override.PlayerOverrides;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import net.minecraft.world.entity.player.Player;


/**
 * Finds the player override for another player or an NPC: the first enabled one in the list with a name entry that
 * matches the player's name, its name with rank or team text, or, for an NPC, a floating label above it. Hypixel limits
 * are added by {@link EntityScales}, so read sizes there.
 */
public final class PlayerScales {
    private PlayerScales() {
    }

    public static float modelScale(Player player, float fallback) {
        float preview = MenuPreview.scale(player);
        if (preview >= 0.0F) return preview;
        PlayerOverride override = overrideFor(player);
        return override != null ? override.scale : fallback;
    }

    public static float tagScale(Player player) {
        float preview = MenuPreview.tagScale(player);
        if (preview >= 0.0F) return preview;
        PlayerOverride override = overrideFor(player);
        return override != null ? override.nameTagScale : -1.0F;
    }

    public static PlayerOverride overrideFor(Player player) {
        if (!PlayerOverrides.anyEnabled()) return null;
        EntityFacts<PlayerOverride> facts = EntityFacts.of(player);
        if (facts.stale(player, PlayerOverrides.revision())) facts.override = first(player, facts);
        return facts.override;
    }

    private static PlayerOverride first(Player player, EntityFacts<PlayerOverride> facts) {
        EntityFacts.Text name = null;
        EntityFacts.Text shown = null;
        for (PlayerOverride override : PlayerOverrides.all()) {
            if (!override.enabled) continue;
            if (name == null) {
                name = EntityFacts.Text.of(player.getName().getString());
                shown = EntityFacts.Text.of(EntityFacts.plain(player.getDisplayName()));
            }
            if (matchesAny(override, name, shown, player, facts)) return override;
        }
        return null;
    }

    private static boolean matchesAny(PlayerOverride override, EntityFacts.Text name, EntityFacts.Text shown, Player player,
                                      EntityFacts<PlayerOverride> facts) {
        for (PlayerOverride.Entry entry : override.entries) {
            // My Party needs Hypixel's party, known from 1.21.9; it has no text, so it matches nobody before.
            //? if >=1.21.9 {
            if (entry.type == PlayerOverride.Type.PARTY) {
                if (HypixelParty.contains(player.getUUID())) return true;
                continue;
            }
            //?}
            if (entry.lower().isEmpty()) continue;
            if (matches(entry, name) || matches(entry, shown) || facts.anyLabel(player, label -> matches(entry, label)))
                return true;
        }
        return false;
    }

    private static boolean matches(PlayerOverride.Entry entry, EntityFacts.Text text) {
        if (entry.regex) {
            return entry.find(text.plain());
        }
        return text.lower().trim().equals(entry.lower());
    }
}
