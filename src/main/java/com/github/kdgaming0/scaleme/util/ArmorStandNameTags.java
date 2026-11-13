package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.duck.StandLayoutHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.scores.Team;

import java.util.List;

public final class ArmorStandNameTags {
    // The widest gap between two tags that still counts as one stack.
    private static final double MAX_STACK_GAP = 0.6D;

    private ArmorStandNameTags() {
    }

    // Returns the stand's layout with tagScale and tagYOffset filled in, or null if it needs no change.
    public static StandLayoutHolder.Layout resolve(ArmorStand stand) {
        boolean splitNameTagScale = ScaleMeConfig.splitNameTagScale;
        boolean splitDistance = ScaleMeConfig.splitNameTagDistanceSize;
        float npcScale = EntityScales.npcScale();
        // An NPC's labels follow the NPC's distance setting, so the stack grows with the NPC's own tag.
        float npcTagScale = EntityScales.labelTagScale(splitNameTagScale ? ScaleMeConfig.npcNameTagScale : ScaleMeConfig.nameTagScale)
                * EntityScales.distanceTagScale(stand, splitDistance ? ScaleMeConfig.npcTagDistanceSize : ScaleMeConfig.nameTagDistanceSize);
        float standTagScale = EntityScales.labelTagScale(splitNameTagScale ? ScaleMeConfig.armorStandNameTagScale : ScaleMeConfig.nameTagScale)
                * EntityScales.distanceTagScale(stand, splitDistance ? ScaleMeConfig.armorStandTagDistanceSize : ScaleMeConfig.nameTagDistanceSize);
        boolean moveTagWithNpcScale = ScaleMeConfig.moveNameTagWithScale && npcScale != 1.0F;

        boolean needsStackHeight = npcTagScale != 1.0F || standTagScale != 1.0F;

        if (!moveTagWithNpcScale && !needsStackHeight) return null;

        StandLayoutHolder.Layout layout = refresh(stand, needsStackHeight);

        boolean isNpcLabel = layout.npcHeight > 0.0F;

        float tagScale = isNpcLabel ? npcTagScale : standTagScale;

        double verticalOffset = 0.0D;

        if (moveTagWithNpcScale && isNpcLabel) {
            verticalOffset += layout.npcHeight * (npcScale - 1.0D);
        }

        verticalOffset += (layout.stackHeight + layout.ownTagGap) * (tagScale - 1.0D);

        layout.tagScale = tagScale;
        layout.tagYOffset = verticalOffset;

        return layout;
    }

    // Runs from the culling check, so a tag raised above its stand is found before the stand is ever drawn.
    public static StandLayoutHolder.Layout cullLayout(ArmorStand stand) {
        return stand.shouldShowName() ? resolve(stand) : null;
    }

    private static StandLayoutHolder.Layout refresh(ArmorStand stand, boolean needsStackHeight) {
        StandLayoutHolder.Layout layout = ((StandLayoutHolder) stand).scaleme$layout();

        int refreshBucket = (stand.tickCount + stand.getId()) >> 2;

        if (needsStackHeight && layout.stackHeightBucket != refreshBucket) {
            layout.stackHeight = findStackHeight(stand);
            layout.stackHeightBucket = refreshBucket;
        }

        if (layout.npcHeightBucket != refreshBucket) {
            Player npc = findNpc(stand);
            layout.npcHeight = npc == null ? 0.0F : npc.getBbHeight();
            layout.ownTagGap = npc == null ? 0.0D : ownTagGap(stand, npc, layout.stackHeight);
            layout.npcHeightBucket = refreshBucket;
        }

        return layout;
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

        String name = ChatFormatting.stripFormatting(npc.getDisplayName().getString());
        if (name.isBlank()) return false;

        Team team = npc.getTeam();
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
