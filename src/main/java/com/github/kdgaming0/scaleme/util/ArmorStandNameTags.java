package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.override.MobOverrides;
import com.github.kdgaming0.scaleme.config.override.PlayerOverrides;
import com.github.kdgaming0.scaleme.util.NameTagScales.TagKind;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;

import java.util.List;

public final class ArmorStandNameTags {
    // The widest gap between two tags that still counts as one stack.
    private static final double MAX_STACK_GAP = 0.6D;
    // How far above a mob's top a label stack's bottom can float and still be the mob's.
    private static final double MAX_MOB_LABEL_RISE = 2.0D;

    private ArmorStandNameTags() {
    }

    // What a stand remembers about the NPC or mob under it, and the tag size and offset decided from them.
    public static final class Layout {
        int npcHeightBucket = -1;
        int stackHeightBucket = -1;

        float npcHeight;
        double stackHeight;
        double ownTagGap;

        Player npc;
        Mob mob;

        public float tagScale = 1.0F;
        public double tagYOffset;
    }

    // Returns the stand's layout with tagScale and tagYOffset filled in, or null if it needs no change.
    public static Layout resolve(ArmorStand stand) {
        if (!ScaleMeConfig.modEnabled) return null;
        float npcScale = EntityScales.npcScale();
        // An NPC's labels follow the NPC's distance setting, so the stack grows with the NPC's own tag.
        float npcDistanceScale = NameTagScales.distanceTagScale(stand, NameTagScales.configuredDistanceSize(TagKind.NPC));
        float npcTagScale = NameTagScales.labelTagScale(NameTagScales.configuredTagScale(TagKind.NPC)) * npcDistanceScale;
        float standTagScale = NameTagScales.labelTagScale(NameTagScales.configuredTagScale(TagKind.ARMOR_STAND))
                * NameTagScales.distanceTagScale(stand, NameTagScales.configuredDistanceSize(TagKind.ARMOR_STAND));
        boolean moveTagWithNpcScale = ScaleMeConfig.moveNameTagWithScale && npcScale != 1.0F;

        // A player override can give one NPC, and so its labels, its own sizes.
        boolean playerOverrides = PlayerOverrides.anyEnabled();
        boolean needsStackHeight = npcTagScale != 1.0F || standTagScale != 1.0F || playerOverrides;
        // Labels are linked to mobs to move with them, and for mob overrides that match by name.
        boolean linkMobs = linkMobs();

        if (!moveTagWithNpcScale && !needsStackHeight && !linkMobs) return null;

        Layout layout = refresh(stand, needsStackHeight, linkMobs, playerOverrides);

        boolean isNpcLabel = layout.npcHeight > 0.0F;
        if (isNpcLabel && playerOverrides && layout.npc != null) {
            npcScale = EntityScales.npcScale(layout.npc);
            moveTagWithNpcScale = ScaleMeConfig.moveNameTagWithScale && npcScale != 1.0F;
            float overrideTag = PlayerScales.tagScale(layout.npc);
            if (overrideTag >= 0.0F) npcTagScale = NameTagScales.labelTagScale(overrideTag) * npcDistanceScale;
        }

        float tagScale = isNpcLabel ? npcTagScale : standTagScale;

        double verticalOffset = 0.0D;

        if (moveTagWithNpcScale && isNpcLabel) {
            verticalOffset += layout.npcHeight * (npcScale - 1.0D);
        } else if (layout.mob != null && ScaleMeConfig.moveNameTagWithScale) {
            verticalOffset += layout.mob.getBbHeight() * (EntityScales.mobScale(layout.mob) - 1.0D);
        }

        verticalOffset += (layout.stackHeight + layout.ownTagGap) * (tagScale - 1.0D);

        if (tagScale == 1.0F && standTagScale == 1.0F && verticalOffset == 0.0D) return null;

        layout.tagScale = tagScale;
        layout.tagYOffset = verticalOffset;

        return layout;
    }

    private static boolean linkMobs() {
        return MobOverrides.anyHides()
                || (MobOverrides.anyHighlights() && MobOverrides.anyNameEntry()
                && HypixelLocation.zone() != HypixelLocation.Zone.MINIGAME)
                || !EntityScales.isLimitedZone() && MobScales.configured()
                && (ScaleMeConfig.moveNameTagWithScale || MobOverrides.anyNameEntry());
    }

    public static boolean labelsHiddenOwner(ArmorStand stand) {
        if (!PlayerOverrides.anyHides() && !MobOverrides.anyHides() || !stand.isInvisible()) return false;
        Layout layout = refresh(stand, false, linkMobs(), PlayerOverrides.anyEnabled());
        if (layout.npc != null) return EntityScales.isHidden(layout.npc);
        return layout.mob != null && EntityScales.isHidden(layout.mob);
    }

    // Runs from the culling check, so a tag raised above its stand is found before the stand is ever drawn.
    public static Layout cullLayout(ArmorStand stand) {
        return ScaleGates.changeLabels && stand.shouldShowName() ? resolve(stand) : null;
    }

    // Whether resolve could change any stand, from the settings alone, checked before reading a stand's name.
    static boolean canChangeLabels() {
        return NameTagScales.configuredTagScale(TagKind.NPC) != 1.0F || NameTagScales.configuredTagScale(TagKind.ARMOR_STAND) != 1.0F
                || NameTagScales.configuredDistanceSize(TagKind.NPC) != 0 || NameTagScales.configuredDistanceSize(TagKind.ARMOR_STAND) != 0
                || ScaleMeConfig.moveNameTagWithScale && EntityScales.npcScale() != 1.0F
                || PlayerOverrides.anyEnabled() || linkMobs();
    }

    private static Layout refresh(ArmorStand stand, boolean needsStackHeight, boolean linkMobs, boolean linkNpcs) {
        Layout layout = EntityFacts.of(stand).layout();

        int refreshBucket = EntityScales.refreshBucket(stand);

        if (needsStackHeight) refreshStackHeight(stand, layout, refreshBucket);

        if (layout.npcHeightBucket != refreshBucket) {
            Player npc = findNpc(stand);
            layout.npc = npc;
            if (npc != null && linkNpcs) EntityFacts.of(npc).recordLabel(npc, stand);
            layout.npcHeight = npc == null ? 0.0F : npc.getBbHeight();
            layout.ownTagGap = npc == null ? 0.0D : ownTagGap(stand, npc, layout.stackHeight);
            layout.mob = npc == null && linkMobs ? findMob(stand, layout, refreshBucket) : null;
            if (layout.mob != null && MobOverrides.anyNameEntry())
                EntityFacts.of(layout.mob).recordLabel(layout.mob, stand);
            layout.npcHeightBucket = refreshBucket;
        }

        return layout;
    }

    private static void refreshStackHeight(ArmorStand stand, Layout layout, int refreshBucket) {
        if (layout.stackHeightBucket == refreshBucket) return;
        layout.stackHeight = findStackHeight(stand);
        layout.stackHeightBucket = refreshBucket;
    }

    private static Player findNpc(ArmorStand stand) {
        double standX = stand.getX();
        double standY = stand.getY();
        double standZ = stand.getZ();

        AABB searchArea = new AABB(
                standX - 0.5D,
                standY - 2.0D,
                standZ - 0.5D,
                standX + 0.5D,
                standY + 2.0D,
                standZ + 0.5D
        );

        Player closestNpc = null;
        double closestDistanceSquared = 0.25D;

        for (Player candidate : stand.level().getEntitiesOfClass(Player.class, searchArea, EntityScales::isResizableNpc)) {
            double horizontalXDistance = candidate.getX() - standX;
            double horizontalZDistance = candidate.getZ() - standZ;

            double horizontalDistanceSquared = horizontalXDistance * horizontalXDistance + horizontalZDistance * horizontalZDistance;

            if (horizontalDistanceSquared < closestDistanceSquared) {
                closestDistanceSquared = horizontalDistanceSquared;
                closestNpc = candidate;
            }
        }

        return closestNpc;
    }

    // The mob straight below the stack whose top is close enough under the stack's bottom, nearest first. Mobs are found
    // from the stack's bottom, so every line of a tall stack links to the same mob.
    private static Mob findMob(ArmorStand stand, Layout layout, int refreshBucket) {
        double standX = stand.getX();
        double standY = stand.getY();
        double standZ = stand.getZ();

        // Reaches below the tallest stack findStackHeight measures, so the stack is only measured when a mob is near.
        AABB searchArea = new AABB(standX - 0.5D, standY - 10.0D, standZ - 0.5D, standX + 0.5D, standY, standZ + 0.5D);
        List<Mob> candidates = stand.level().getEntitiesOfClass(Mob.class, searchArea, Entity::isAlive);
        if (candidates.isEmpty()) return null;

        refreshStackHeight(stand, layout, refreshBucket);
        double bottomY = standY - layout.stackHeight;

        Mob closestMob = null;
        double closestDistanceSquared = 0.25D;

        for (Mob candidate : candidates) {
            double rise = bottomY - (candidate.getY() + candidate.getBbHeight());
            if (candidate.getY() > bottomY || rise > MAX_MOB_LABEL_RISE) continue;

            double horizontalXDistance = candidate.getX() - standX;
            double horizontalZDistance = candidate.getZ() - standZ;

            double horizontalDistanceSquared = horizontalXDistance * horizontalXDistance + horizontalZDistance * horizontalZDistance;

            if (horizontalDistanceSquared < closestDistanceSquared) {
                closestDistanceSquared = horizontalDistanceSquared;
                closestMob = candidate;
            }
        }

        return closestMob;
    }

    // The distance from the NPC's own tag up to the lowest stand tag, or 0 if the NPC's tag isn't part of the stack.
    private static double ownTagGap(ArmorStand stand, Player npc, double stackHeight) {
        if (!hasVisibleOwnTag(npc)) return 0.0D;

        double lowestStandTagY = stand.getY() + stand.getBbHeight() - stackHeight;
        double gap = lowestStandTagY - (npc.getY() + npc.getBbHeight());

        return gap > 0.0D && gap <= MAX_STACK_GAP ? gap : 0.0D;
    }

    // Follows the team rules in vanilla's shouldShowName, which is protected and differs between versions.
    private static boolean hasVisibleOwnTag(Player npc) {
        LocalPlayer viewer = Minecraft.getInstance().player;
        if (viewer == null || npc.isInvisibleTo(viewer)) return false;

        // The display name's text, without the hover and click styles getDisplayName builds around it.
        Team team = npc.getTeam();
        String name = ChatFormatting.stripFormatting(PlayerTeam.formatNameForTeam(team, npc.getName()).getString());
        if (name.isBlank()) return false;
        if (team == null) return true;

        Team viewerTeam = viewer.getTeam();
        if (viewerTeam == null) return team.getNameTagVisibility() != Team.Visibility.NEVER;

        boolean sameTeam = team.isAlliedTo(viewerTeam);

        return switch (team.getNameTagVisibility()) {
            case ALWAYS -> true;
            case NEVER -> false;
            case HIDE_FOR_OTHER_TEAMS -> sameTeam;
            case HIDE_FOR_OWN_TEAM -> !sameTeam;
        };
    }

    // Finds the total height of the connected armor stand stack below this stand.
    private static double findStackHeight(ArmorStand stand) {
        double standX = stand.getX();
        double standY = stand.getY();
        double standZ = stand.getZ();

        AABB searchArea = new AABB(
                standX - 0.5D,
                standY - 6.0D,
                standZ - 0.5D,
                standX + 0.5D,
                standY,
                standZ + 0.5D
        );

        List<ArmorStand> candidates = stand.level().getEntitiesOfClass(
                ArmorStand.class,
                searchArea,
                Entity::shouldShowName
        );

        if (candidates.isEmpty()) return 0.0D;

        double lowestStandY = standY;
        boolean foundLowerStand;

        do {
            foundLowerStand = false;

            for (ArmorStand candidate : candidates) {
                double candidateY = candidate.getY();

                if (candidateY >= lowestStandY ||
                        lowestStandY - candidateY > MAX_STACK_GAP) {
                    continue;
                }

                double horizontalXDistance = candidate.getX() - standX;
                double horizontalZDistance = candidate.getZ() - standZ;

                double horizontalDistanceSquared = horizontalXDistance * horizontalXDistance + horizontalZDistance * horizontalZDistance;

                if (horizontalDistanceSquared > 0.0625D) continue;

                lowestStandY = candidateY;
                foundLowerStand = true;
            }
        } while (foundLowerStand);

        return standY - lowestStandY;
    }
}
