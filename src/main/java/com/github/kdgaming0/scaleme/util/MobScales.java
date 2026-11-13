package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.MobOverride;
import com.github.kdgaming0.scaleme.config.MobOverrides;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.duck.MobFactsHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Enemy;

import java.util.*;
import java.util.function.DoubleSupplier;
import java.util.regex.Pattern;

/**
 * Decides a mob's scale: the enabled mob override that matches it most specifically (name > type, list order breaks
 * ties), else its category's slider.
 */
public final class MobScales {
    private static final int LABEL_EXPIRY_TICKS = 20;
    // The menu's preview mobs, which show a set scale whatever the rules say. Empty outside the menu.
    private static final Map<Mob, DoubleSupplier> PREVIEW = new IdentityHashMap<>();

    private MobScales() {
    }

    public enum Category {
        HOSTILE,
        NEUTRAL,
        PASSIVE,
        BOSS
    }

    public static Category category(Mob mob) {
        if (mob instanceof WitherBoss || mob instanceof EnderDragon || mob instanceof ElderGuardian)
            return Category.BOSS;
        if (mob instanceof NeutralMob) return Category.NEUTRAL;
        if (mob instanceof Enemy) return Category.HOSTILE;
        return Category.PASSIVE;
    }

    public static float categoryScale(Category category) {
        return switch (category) {
            case HOSTILE -> ScaleMeConfig.hostileMobScale;
            case NEUTRAL -> ScaleMeConfig.neutralMobScale;
            case PASSIVE -> ScaleMeConfig.passiveMobScale;
            case BOSS -> ScaleMeConfig.bossMobScale;
        };
    }

    /**
     * Whether any mob could be resized, before Hypixel limits. Lets every mob skip the override lookup otherwise.
     */
    public static boolean configured() {
        return ScaleMeConfig.hostileMobScale != 1.0F || ScaleMeConfig.neutralMobScale != 1.0F
                || ScaleMeConfig.passiveMobScale != 1.0F || ScaleMeConfig.bossMobScale != 1.0F
                || MobOverrides.anyEnabled();
    }

    public static float scale(Mob mob) {
        if (!PREVIEW.isEmpty()) {
            DoubleSupplier preview = PREVIEW.get(mob);
            if (preview != null) return (float) preview.getAsDouble();
        }
        if (!configured()) return 1.0F;
        MobOverride override = overrideFor(mob);
        return override != null ? override.scale : categoryScale(category(mob));
    }

    /**
     * Shows a menu preview mob at the given scale, read every frame so a slider shows at once. Cleared with
     * {@link #clearPreview()}, which the menu calls whenever it rebuilds or closes.
     */
    public static void preview(Mob mob, DoubleSupplier scale) {
        PREVIEW.put(mob, scale);
    }

    public static void clearPreview() {
        PREVIEW.clear();
    }

    public static MobOverride overrideFor(Mob mob) {
        if (!MobOverrides.anyEnabled()) return null;
        MobFactsHolder.Facts facts = ((MobFactsHolder) mob).scaleme$mobFacts();
        int bucket = (mob.tickCount + mob.getId()) >> 2;
        if (facts.bucket != bucket || facts.revision != MobOverrides.revision()) {
            facts.bucket = bucket;
            facts.revision = MobOverrides.revision();
            facts.override = best(mob, facts);
        }
        return facts.override;
    }

    public static boolean matches(MobOverride override, Mob mob) {
        return rank(override, mob, ((MobFactsHolder) mob).scaleme$mobFacts()) >= 0;
    }

    /**
     * Remembers a floating label found above the mob, so name entries can match it.
     */
    public static void recordLabel(Mob mob, ArmorStand stand) {
        Map<Integer, MobFactsHolder.Label> labels = ((MobFactsHolder) mob).scaleme$mobFacts().labels;
        labels.put(stand.getId(), new MobFactsHolder.Label(plain(stand.getDisplayName()), mob.tickCount));
    }

    public static String typeId(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }

    private static MobOverride best(Mob mob, MobFactsHolder.Facts facts) {
        MobOverride best = null;
        int bestRank = -1;
        for (MobOverride override : MobOverrides.all()) {
            if (!override.enabled) continue;
            int rank = rank(override, mob, facts);
            if (rank > bestRank) {
                best = override;
                bestRank = rank;
            }
        }
        return best;
    }

    private static int rank(MobOverride override, Mob mob, MobFactsHolder.Facts facts) {
        int rank = -1;
        for (MobOverride.Entry entry : override.entries) {
            if (entry.type.ordinal() > rank && matches(entry, mob, facts)) rank = entry.type.ordinal();
        }
        return rank;
    }

    private static boolean matches(MobOverride.Entry entry, Mob mob, MobFactsHolder.Facts facts) {
        String wanted = entry.value.trim();
        if (wanted.isEmpty()) return false;
        if (entry.type == MobOverride.Type.TYPE) {
            String full = wanted.indexOf(':') >= 0 ? wanted : "minecraft:" + wanted;
            return typeId(mob).equals(full.toLowerCase(Locale.ROOT));
        }

        if (mob.hasCustomName() && nameMatches(entry, wanted, plain(Objects.requireNonNull(mob.getCustomName()))))
            return true;
        Iterator<MobFactsHolder.Label> labels = facts.labels.values().iterator();
        while (labels.hasNext()) {
            MobFactsHolder.Label label = labels.next();
            if (mob.tickCount - label.seenAt() > LABEL_EXPIRY_TICKS || label.seenAt() > mob.tickCount) {
                labels.remove();
            } else if (nameMatches(entry, wanted, label.text())) {
                return true;
            }
        }
        return false;
    }

    private static boolean nameMatches(MobOverride.Entry entry, String wanted, String name) {
        if (entry.regex) {
            Pattern pattern = entry.pattern();
            return pattern != null && pattern.matcher(name).find();
        }
        return name.toLowerCase(Locale.ROOT).contains(wanted.toLowerCase(Locale.ROOT));
    }

    private static String plain(Component text) {
        return ChatFormatting.stripFormatting(text.getString());
    }
}
