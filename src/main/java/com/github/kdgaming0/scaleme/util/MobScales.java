package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.override.MobOverride;
import com.github.kdgaming0.scaleme.config.override.MobOverrides;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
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

import java.util.Objects;

/**
 * Decides a mob's scale: the enabled entity override that matches it most specifically (name > type, list order breaks
 * ties), else its category's slider. Overrides also match entities that aren't mobs, which otherwise use the Other
 * Entities slider.
 */
public final class MobScales {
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
        float preview = MenuPreview.scale(mob);
        if (preview >= 0.0F) return preview;
        if (!ScaleGates.mobConfigured) return 1.0F;
        MobOverride override = overrideFor(mob);
        return override != null ? override.scale : categoryScale(category(mob));
    }

    public static float otherScale(Entity entity) {
        if (entity instanceof FishingHook) return 1.0F;
        float preview = MenuPreview.scale(entity);
        if (preview >= 0.0F) return preview;
        float slider = entity instanceof Display ? 1.0F : ScaleMeConfig.otherEntityScale;
        if (!MobOverrides.anyEnabled()) return slider;
        MobOverride override = overrideFor(entity);
        return override != null ? override.scale : slider;
    }

    public static MobOverride overrideFor(Entity entity) {
        if (!MobOverrides.anyEnabled() || entity instanceof Player) return null;
        EntityFacts<MobOverride> facts = EntityFacts.of(entity);
        if (facts.stale(entity, MobOverrides.revision())) facts.override = best(entity, facts);
        return facts.override;
    }

    public static String typeId(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }

    private static MobOverride best(Entity mob, EntityFacts<MobOverride> facts) {
        MobOverride best = null;
        int bestRank = -1;
        EntityFacts.Text customName = mob.hasCustomName() ? EntityFacts.Text.of(EntityFacts.plain(Objects.requireNonNull(mob.getCustomName()))) : null;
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

    private static int rank(MobOverride override, Entity mob, EntityFacts.Text customName, EntityFacts<MobOverride> facts) {
        int rank = -1;
        for (MobOverride.Entry entry : override.entries) {
            if (entry.type.ordinal() > rank && matches(entry, mob, customName, facts)) rank = entry.type.ordinal();
        }
        return rank;
    }

    private static boolean matches(MobOverride.Entry entry, Entity mob, EntityFacts.Text customName, EntityFacts<MobOverride> facts) {
        String wanted = entry.lower();
        if (wanted.isEmpty()) return false;
        if (entry.type == MobOverride.Type.TYPE) return facts.typeId(mob).equals(entry.id());

        if (customName != null && nameMatches(entry, wanted, customName)) return true;
        return facts.anyLabel(mob, label -> nameMatches(entry, wanted, label));
    }

    private static boolean nameMatches(MobOverride.Entry entry, String wanted, EntityFacts.Text name) {
        if (entry.regex) {
            return entry.find(name.plain());
        }
        return name.lower().contains(wanted);
    }
}
