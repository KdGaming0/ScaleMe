package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.MobOverride;
import com.github.kdgaming0.scaleme.config.MobOverrides;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;

import java.util.*;
import java.util.function.DoubleSupplier;
import java.util.regex.Pattern;

/**
 * Decides a mob's scale: the enabled entity override that matches it most specifically (name > type, list order breaks
 * ties), else its category's slider. Overrides also match entities that aren't mobs, which otherwise use the Other
 * Entities slider.
 */
public final class MobScales {
    // The menu's preview mobs, which show a set scale whatever the rules say. Empty outside the menu.
    private static final Map<Entity, DoubleSupplier> PREVIEW = new IdentityHashMap<>();
    private static final Map<Entity, DoubleSupplier> PREVIEW_HELD_ITEM = new IdentityHashMap<>();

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
    public static void preview(Entity entity, DoubleSupplier scale) {
        PREVIEW.put(entity, scale);
    }

    /**
     * Also gives the preview entity a held item size, as an open override's page does.
     */
    public static void preview(Entity entity, DoubleSupplier scale, DoubleSupplier heldItem) {
        PREVIEW.put(entity, scale);
        PREVIEW_HELD_ITEM.put(entity, heldItem);
    }

    /**
     * The held item size a menu preview mob was given, or null for any other mob.
     */
    public static Float previewHeldItemScale(Mob mob) {
        DoubleSupplier preview = PREVIEW_HELD_ITEM.isEmpty() ? null : PREVIEW_HELD_ITEM.get(mob);
        return preview == null ? null : (float) preview.getAsDouble();
    }

    public static boolean hasPreview() {
        return !PREVIEW_HELD_ITEM.isEmpty();
    }

    public static void clearPreview() {
        PREVIEW.clear();
        PREVIEW_HELD_ITEM.clear();
    }

    public static float otherScale(Entity entity) {
        if (entity instanceof FishingHook) return 1.0F;
        if (!PREVIEW.isEmpty()) {
            DoubleSupplier preview = PREVIEW.get(entity);
            if (preview != null) return (float) preview.getAsDouble();
        }
        float slider = entity instanceof Display ? 1.0F : ScaleMeConfig.otherEntityScale;
        if (!MobOverrides.anyEnabled()) return slider;
        MobOverride override = overrideFor(entity);
        return override != null ? override.scale : slider;
    }

    public static MobOverride overrideFor(Entity entity) {
        if (!MobOverrides.anyEnabled() || entity instanceof Player) return null;
        OverrideFacts<MobOverride> facts = OverrideFacts.of(entity);
        if (facts.stale(entity, MobOverrides.revision())) facts.override = best(entity, facts);
        return facts.override;
    }

    public static String typeId(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }

    private static MobOverride best(Entity mob, OverrideFacts<MobOverride> facts) {
        MobOverride best = null;
        int bestRank = -1;
        OverrideFacts.Text customName = mob.hasCustomName() ? OverrideFacts.Text.of(OverrideFacts.plain(Objects.requireNonNull(mob.getCustomName()))) : null;
        for (MobOverride override : MobOverrides.all()) {
            if (!override.enabled) continue;
            int rank = rank(override, mob, customName, facts);
            if (rank > bestRank) {
                best = override;
                bestRank = rank;
            }
        }
        return best;
    }

    private static int rank(MobOverride override, Entity mob, OverrideFacts.Text customName, OverrideFacts<MobOverride> facts) {
        int rank = -1;
        for (MobOverride.Entry entry : override.entries) {
            if (entry.type.ordinal() > rank && matches(entry, mob, customName, facts)) rank = entry.type.ordinal();
        }
        return rank;
    }

    private static boolean matches(MobOverride.Entry entry, Entity mob, OverrideFacts.Text customName, OverrideFacts<MobOverride> facts) {
        String wanted = entry.lower();
        if (wanted.isEmpty()) return false;
        if (entry.type == MobOverride.Type.TYPE) return facts.typeId(mob).equals(entry.id());

        if (customName != null && nameMatches(entry, wanted, customName)) return true;
        return facts.anyLabel(mob, label -> nameMatches(entry, wanted, label));
    }

    private static boolean nameMatches(MobOverride.Entry entry, String wanted, OverrideFacts.Text name) {
        if (entry.regex) {
            Pattern pattern = entry.pattern();
            return pattern != null && pattern.matcher(name.plain()).find();
        }
        return name.lower().contains(wanted);
    }
}
