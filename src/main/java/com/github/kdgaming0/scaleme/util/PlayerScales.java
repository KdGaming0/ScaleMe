package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.PlayerOverride;
import com.github.kdgaming0.scaleme.config.PlayerOverrides;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import net.minecraft.world.entity.player.Player;

import java.util.regex.Pattern;

/**
 * Finds the player override for another player or an NPC: the first enabled one in the list with a name entry that
 * matches the player's name, its name with rank or team text, or, for an NPC, a floating label above it. Hypixel limits
 * are added by {@link EntityScales}, so read sizes there.
 */
public final class PlayerScales {
    private PlayerScales() {
    }

    public static float modelScale(Player player, float fallback) {
        Float preview = MenuPreview.scale(player);
        if (preview != null) return preview;
        PlayerOverride override = overrideFor(player);
        return override != null ? override.scale : fallback;
    }

    public static Float tagScale(Player player) {
        Float preview = MenuPreview.tagScale(player);
        if (preview != null) return preview;
        PlayerOverride override = overrideFor(player);
        return override != null ? override.nameTagScale : null;
    }

    public static PlayerOverride overrideFor(Player player) {
        if (!PlayerOverrides.anyEnabled()) return null;
        OverrideFacts<PlayerOverride> facts = OverrideFacts.of(player);
        if (facts.stale(player, PlayerOverrides.revision())) facts.override = first(player, facts);
        return facts.override;
    }

    private static PlayerOverride first(Player player, OverrideFacts<PlayerOverride> facts) {
        OverrideFacts.Text name = null;
        OverrideFacts.Text shown = null;
        for (PlayerOverride override : PlayerOverrides.all()) {
            if (!override.enabled) continue;
            if (name == null) {
                name = OverrideFacts.Text.of(player.getName().getString());
                shown = OverrideFacts.Text.of(OverrideFacts.plain(player.getDisplayName()));
            }
            if (matchesAny(override, name, shown, player, facts)) return override;
        }
        return null;
    }

    private static boolean matchesAny(PlayerOverride override, OverrideFacts.Text name, OverrideFacts.Text shown, Player player,
                                      OverrideFacts<PlayerOverride> facts) {
        for (PlayerOverride.Entry entry : override.entries) {
            if (entry.lower().isEmpty()) continue;
            if (matches(entry, name) || matches(entry, shown) || facts.anyLabel(player, label -> matches(entry, label))) return true;
        }
        return false;
    }

    private static boolean matches(PlayerOverride.Entry entry, OverrideFacts.Text text) {
        if (entry.regex) {
            Pattern pattern = entry.pattern();
            return pattern != null && pattern.matcher(text.plain()).find();
        }
        return text.lower().trim().equals(entry.lower());
    }
}
