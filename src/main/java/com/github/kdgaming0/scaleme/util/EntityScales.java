package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.duck.StandLayoutHolder;
import com.github.kdgaming0.scaleme.duck.TagWidthHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

// Shared scaling rules used by mixins. With Hypixel safeguards to protect against giving players an unfair advantage in certain locations.
public final class EntityScales {
    // Vanilla draws name tag text at this size.
    private static final double TAG_BLOCKS_PER_PIXEL = 0.025D;

    // Top of the dropped item being drawn, unscaled and including its bob. Render thread only.
    //? if <1.21.2
    //private static double itemTop;

    private EntityScales() {
    }

    public static boolean isNpc(Player player) {
        return player.getUUID().version() != 4;
    }

    // In minigames only version 2 UUIDs count, so a real player with another UUID version is never resized as an NPC.
    public static boolean isResizableNpc(Player player) {
        if (!isNpc(player)) return false;
        return HypixelLocation.zone() != HypixelLocation.Zone.MINIGAME || player.getUUID().version() == 2;
    }

    public static float modelScale(Entity entity) {
        if (entity == Minecraft.getInstance().player) return ScaleMeConfig.ownerScale;
        if (entity instanceof Player player) {
            if (isResizableNpc(player)) return npcScale();
            return isNpc(player) ? 1.0F : othersScale();
        }
        return 1.0F;
    }

    private static float othersScale() {
        return switch (HypixelLocation.zone()) {
            case MINIGAME -> 1.0F;
            case DUNGEON -> Math.min(ScaleMeConfig.othersScale, 1.0F);
            default -> ScaleMeConfig.othersScale;
        };
    }

    public static float npcScale() {
        return HypixelLocation.zone() == HypixelLocation.Zone.DUNGEON ? 1.0F : ScaleMeConfig.npcScale;
    }

    public static float droppedItemScale() {
        return isLimitedZone() ? 1.0F : ScaleMeConfig.droppedItemScale;
    }

    public static float nameTagScale(Entity entity) {
        HypixelLocation.Zone zone = HypixelLocation.zone();
        if (zone == HypixelLocation.Zone.MINIGAME) return 1.0F;
        if (zone == HypixelLocation.Zone.DUNGEON && (!(entity instanceof Player player) || isNpc(player))) return 1.0F;

        return ScaleMeConfig.splitNameTagScale ? splitNameTagScale(entity) : ScaleMeConfig.nameTagScale;
    }

    public static float labelTagScale(float configured) {
        return isLimitedZone() ? 1.0F : configured;
    }

    public static boolean isLimitedZone() {
        HypixelLocation.Zone zone = HypixelLocation.zone();
        return zone == HypixelLocation.Zone.MINIGAME || zone == HypixelLocation.Zone.DUNGEON;
    }

    public static boolean hasLimitedSettings() {
        return othersScale() != ScaleMeConfig.othersScale
                || npcScale() != ScaleMeConfig.npcScale
                || droppedItemScale() != ScaleMeConfig.droppedItemScale
                || ThirdPersonCamera.isLimited()
                || ScreenOverlays.isLimited()
                || hasLimitedNameTags();
    }

    private static boolean hasLimitedNameTags() {
        if (!isLimitedZone()) return false;

        if (!ScaleMeConfig.splitNameTagScale) return ScaleMeConfig.nameTagScale != 1.0F;

        boolean labelsChanged = ScaleMeConfig.npcNameTagScale != 1.0F
                || ScaleMeConfig.armorStandNameTagScale != 1.0F
                || ScaleMeConfig.itemNameTagScale != 1.0F
                || ScaleMeConfig.otherNameTagScale != 1.0F;
        if (labelsChanged || HypixelLocation.zone() == HypixelLocation.Zone.DUNGEON) return labelsChanged;

        return ScaleMeConfig.ownerNameTagScale != 1.0F || ScaleMeConfig.othersNameTagScale != 1.0F;
    }

    private static float splitNameTagScale(Entity entity) {
        if (entity instanceof Player player) {
            if (player == Minecraft.getInstance().player) return ScaleMeConfig.ownerNameTagScale;
            return isNpc(player) ? ScaleMeConfig.npcNameTagScale : ScaleMeConfig.othersNameTagScale;
        }
        if (entity instanceof ItemEntity) return ScaleMeConfig.itemNameTagScale;
        if (entity instanceof ArmorStand) return ScaleMeConfig.armorStandNameTagScale;
        return ScaleMeConfig.otherNameTagScale;
    }

    //? if <1.21.2 {
    /*public static float shadowScale(Entity entity) {
        return entity instanceof ItemEntity ? ScaleMeConfig.droppedItemScale : modelScale(entity);
    }

    // The item renderer sets this just before the same item's name tag is drawn.
    public static void setItemTop(double top) {
        itemTop = top;
    }

    // Keeps a name tag above a resized model. Armor stands use ArmorStandNameTags instead.
    public static double nameTagYOffset(Entity entity) {
        if (!ScaleMeConfig.moveNameTagWithScale) return 0.0D;
        if (entity instanceof Player) return entity.getBbHeight() * (modelScale(entity) - 1.0D);
        if (entity instanceof ItemEntity) return itemTop * (ScaleMeConfig.droppedItemScale - 1.0D);
        return 0.0D;
    }
    *///?}

    // Grows the culling box so scaled models and name tags don't vanish at the screen edge.
    public static AABB expandCullingBox(AABB box, Entity entity) {
        if (entity instanceof ArmorStand stand) {
            StandLayoutHolder.Layout layout = ArmorStandNameTags.cullLayout(stand);
            if (layout == null) return box;

            double standTagHeight = Math.max(0.0D, layout.tagYOffset) + layout.tagScale;
            return grow(box, nameTagHalfWidth(stand, layout.tagScale), standTagHeight);
        }

        float tagScale = enlargedTagScale(entity);
        double tagHalfWidth = nameTagHalfWidth(entity, tagScale);

        if (entity instanceof ItemEntity) {
            double extra = Math.max(0.0D, droppedItemScale() - 1.0D);
            return grow(box, Math.max(0.25D * extra, tagHalfWidth), 0.5D * extra + tagScale);
        }

        if (entity instanceof Player player) {
            double extra = Math.max(0.0D, modelScale(player) - 1.0D);
            return grow(box, Math.max(player.getBbWidth() * 0.5D * extra, tagHalfWidth), player.getBbHeight() * extra + tagScale);
        }

        return grow(box, tagHalfWidth, tagScale);
    }

    private static float enlargedTagScale(Entity entity) {
        if (!(entity instanceof Player) && !entity.hasCustomName()) return 0.0F;

        float tagScale = nameTagScale(entity);
        return tagScale > 1.0F ? tagScale : 0.0F;
    }

    private static double nameTagHalfWidth(Entity entity, float tagScale) {
        if (tagScale <= 1.0F) return 0.0D;

        TagWidthHolder holder = (TagWidthHolder) entity;
        int refreshBucket = (entity.tickCount + entity.getId()) >> 2;

        if (holder.scaleme$tagWidthBucket() != refreshBucket) {
            holder.scaleme$setTagWidth(Minecraft.getInstance().font.width(entity.getDisplayName()), refreshBucket);
        }

        return holder.scaleme$tagWidth() * TAG_BLOCKS_PER_PIXEL * 0.5D * tagScale;
    }

    private static AABB grow(AABB box, double horizontal, double vertical) {
        if (horizontal == 0.0D && vertical == 0.0D) return box;

        return new AABB(
                box.minX - horizontal,
                box.minY,
                box.minZ - horizontal,
                box.maxX + horizontal,
                box.maxY + vertical,
                box.maxZ + horizontal
        );
    }
}
