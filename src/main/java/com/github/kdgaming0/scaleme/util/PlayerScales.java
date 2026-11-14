package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.PlayerOverride;
import com.github.kdgaming0.scaleme.config.PlayerOverrides;
import com.github.kdgaming0.scaleme.duck.MobFactsHolder;
import com.github.kdgaming0.scaleme.duck.PlayerFactsHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;

import java.util.IdentityHashMap;
import java.util.Iterator;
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
    private static final int LABEL_EXPIRY_TICKS = 20;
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
        PlayerFactsHolder.Facts facts = ((PlayerFactsHolder) player).scaleme$playerFacts();
        int bucket = (player.tickCount + player.getId()) >> 2;
        if (facts.bucket != bucket || facts.revision != PlayerOverrides.revision()) {
            facts.bucket = bucket;
            facts.revision = PlayerOverrides.revision();
            facts.override = first(player, facts);
        }
        return facts.override;
    }

    public static boolean matches(PlayerOverride override, Player player) {
        return matchesAny(override, player, ((PlayerFactsHolder) player).scaleme$playerFacts());
    }

    public static void recordLabel(Player npc, ArmorStand stand) {
        Map<Integer, MobFactsHolder.Label> labels = ((PlayerFactsHolder) npc).scaleme$playerFacts().labels;
        labels.put(stand.getId(), new MobFactsHolder.Label(plain(stand.getDisplayName()), npc.tickCount));
    }

    public static void preview(Player player, DoubleSupplier model, DoubleSupplier tag) {
        PREVIEW.put(player, new Preview(model, tag));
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

    private static PlayerOverride first(Player player, PlayerFactsHolder.Facts facts) {
        for (PlayerOverride override : PlayerOverrides.all()) {
            if (override.enabled && matchesAny(override, player, facts)) return override;
        }
        return null;
    }

    private static boolean matchesAny(PlayerOverride override, Player player, PlayerFactsHolder.Facts facts) {
        String name = player.getName().getString();
        String shown = plain(player.getDisplayName());
        for (PlayerOverride.Entry entry : override.entries) {
            if (entry.value.trim().isEmpty()) continue;
            if (matches(entry, name) || matches(entry, shown) || matchesLabel(entry, player, facts)) return true;
        }
        return false;
    }

    private static boolean matchesLabel(PlayerOverride.Entry entry, Player player, PlayerFactsHolder.Facts facts) {
        Iterator<MobFactsHolder.Label> labels = facts.labels.values().iterator();
        while (labels.hasNext()) {
            MobFactsHolder.Label label = labels.next();
            if (player.tickCount - label.seenAt() > LABEL_EXPIRY_TICKS || label.seenAt() > player.tickCount) {
                labels.remove();
            } else if (matches(entry, label.text())) {
                return true;
            }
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

    private static String plain(Component text) {
        String plain = ChatFormatting.stripFormatting(text.getString());
        return plain == null ? "" : plain;
    }

    private record Preview(DoubleSupplier model, DoubleSupplier tag) {
    }
}
