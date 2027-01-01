package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.override.PlayerOverrides;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

//? if <1.21.2
//import net.minecraft.world.entity.Mob;

public final class NameTagScales {
    public enum TagKind {OWNER, OTHERS, NPC, ARMOR_STAND, ITEM, OTHER}

    // Past this distance a tag stops shrinking, as far as Name Tag Size at Distance asks.
    private static final double KEEP_SIZE_FROM = 8.0D;

    // Top of the dropped item being drawn, unscaled and including its bob. Render thread only.
    //? if <1.21.2
    //private static double itemTop;

    private NameTagScales() {
    }

    public static boolean showOwnWorldNameTag(Entity cameraEntity) {
        if (!ScaleMeConfig.modEnabled || !ScaleMeConfig.showOwnNameTag.inThirdPerson()) return false;
        //? if <1.21.2
        //if (InventoryModels.isDrawing()) return false;

        Minecraft minecraft = Minecraft.getInstance();
        return cameraEntity == minecraft.player && !minecraft.options.getCameraType().isFirstPerson();
    }

    public static float nameTagScale(Entity entity) {
        if (!ScaleGates.tags || isTagSizeLimited(entity)) return 1.0F;
        if (entity instanceof Player player && !EntityScales.isOwner(player)) {
            float override = PlayerScales.tagScale(player);
            if (override >= 0.0F) return override;
        }

        return configuredTagScale(tagKind(entity));
    }

    private static TagKind tagKind(Entity entity) {
        if (entity instanceof Player player) {
            return EntityScales.isOwner(player) ? TagKind.OWNER : EntityScales.isNpc(player) ? TagKind.NPC : TagKind.OTHERS;
        }
        if (entity instanceof ItemEntity) return TagKind.ITEM;
        return entity instanceof ArmorStand ? TagKind.ARMOR_STAND : TagKind.OTHER;
    }

    public static float configuredTagScale(TagKind kind) {
        if (!ScaleMeConfig.splitNameTagScale) return ScaleMeConfig.nameTagScale;
        return switch (kind) {
            case OWNER -> ScaleMeConfig.ownerNameTagScale;
            case OTHERS -> ScaleMeConfig.othersNameTagScale;
            case NPC -> ScaleMeConfig.npcNameTagScale;
            case ARMOR_STAND -> ScaleMeConfig.armorStandNameTagScale;
            case ITEM -> ScaleMeConfig.itemNameTagScale;
            case OTHER -> ScaleMeConfig.otherNameTagScale;
        };
    }

    public static int configuredDistanceSize(TagKind kind) {
        if (!ScaleMeConfig.splitNameTagDistanceSize) return ScaleMeConfig.nameTagDistanceSize;
        return switch (kind) {
            case OWNER -> ScaleMeConfig.ownerTagDistanceSize;
            case OTHERS -> ScaleMeConfig.othersTagDistanceSize;
            case NPC -> ScaleMeConfig.npcTagDistanceSize;
            case ARMOR_STAND -> ScaleMeConfig.armorStandTagDistanceSize;
            case ITEM -> ScaleMeConfig.itemTagDistanceSize;
            case OTHER -> ScaleMeConfig.otherTagDistanceSize;
        };
    }

    public static float distanceTagScale(Entity entity) {
        if (!ScaleGates.distanceSize) return 1.0F;
        return distanceTagScale(entity, configuredDistanceSize(tagKind(entity)));
    }

    public static float distanceTagScale(Entity entity, int strength) {
        if (strength == 0 || isTagSizeLimited(entity)) return 1.0F;

        Vec3 cam = cameraPosition();
        double dx = cam.x - entity.getX();
        double dy = cam.y - (entity.getY() + entity.getBbHeight());
        double dz = cam.z - entity.getZ();
        double distSq = dx * dx + dy * dy + dz * dz;
        if (distSq <= KEEP_SIZE_FROM * KEEP_SIZE_FROM || !isInLevel(entity)) return 1.0F;
        return (float) Math.pow(Math.sqrt(distSq) / KEEP_SIZE_FROM, strength / 100.0D);
    }

    public static boolean isNameTagTooFar(Entity entity) {
        if (!ScaleMeConfig.modEnabled) return false;
        int max = ScaleMeConfig.nameTagMaxDistance;
        if (max >= 64) return false;
        Vec3 cam = cameraPosition();
        double dx = cam.x - entity.getX();
        double dy = cam.y - entity.getY();
        double dz = cam.z - entity.getZ();
        return dx * dx + dy * dy + dz * dz > (double) max * max && isInLevel(entity);
    }

    public static float labelTagScale(float configured) {
        return EntityScales.isLimitedZone() ? 1.0F : configured;
    }

    // Whether any name tag could be drawn larger, checked before reading an entity's name.
    static boolean canEnlargeTags() {
        return usesDistanceSize() || PlayerOverrides.anyEnabled() || MenuPreview.showsSizes() || enlargesTagScale();
    }

    static boolean enlargesTagScale() {
        if (!ScaleMeConfig.splitNameTagScale) return ScaleMeConfig.nameTagScale > 1.0F;
        return ScaleMeConfig.ownerNameTagScale > 1.0F || ScaleMeConfig.othersNameTagScale > 1.0F
                || ScaleMeConfig.npcNameTagScale > 1.0F || ScaleMeConfig.armorStandNameTagScale > 1.0F
                || ScaleMeConfig.itemNameTagScale > 1.0F || ScaleMeConfig.otherNameTagScale > 1.0F;
    }

    // Whether any name tag size is set to something other than 1, before player overrides and the menu preview.
    static boolean changesTagScale() {
        if (!ScaleMeConfig.splitNameTagScale) return ScaleMeConfig.nameTagScale != 1.0F;
        return ScaleMeConfig.ownerNameTagScale != 1.0F || ScaleMeConfig.othersNameTagScale != 1.0F
                || ScaleMeConfig.npcNameTagScale != 1.0F || ScaleMeConfig.armorStandNameTagScale != 1.0F
                || ScaleMeConfig.itemNameTagScale != 1.0F || ScaleMeConfig.otherNameTagScale != 1.0F;
    }

    // Whether the Hypixel limits change a name tag size that is set here.
    static boolean hasLimitedNameTags() {
        if (!EntityScales.isLimitedZone()) return false;
        if (usesDistanceSize()) return true;

        if (!ScaleMeConfig.splitNameTagScale) return ScaleMeConfig.nameTagScale != 1.0F;

        boolean labelsChanged = ScaleMeConfig.npcNameTagScale != 1.0F
                || ScaleMeConfig.armorStandNameTagScale != 1.0F
                || ScaleMeConfig.itemNameTagScale != 1.0F
                || ScaleMeConfig.otherNameTagScale != 1.0F;
        if (labelsChanged || HypixelLocation.zone() == HypixelLocation.Zone.DUNGEON) return labelsChanged;

        return ScaleMeConfig.ownerNameTagScale != 1.0F || ScaleMeConfig.othersNameTagScale != 1.0F;
    }

    static boolean usesDistanceSize() {
        if (!ScaleMeConfig.splitNameTagDistanceSize) return ScaleMeConfig.nameTagDistanceSize > 0;
        return ScaleMeConfig.ownerTagDistanceSize > 0 || ScaleMeConfig.othersTagDistanceSize > 0
                || ScaleMeConfig.npcTagDistanceSize > 0 || ScaleMeConfig.armorStandTagDistanceSize > 0
                || ScaleMeConfig.itemTagDistanceSize > 0 || ScaleMeConfig.otherTagDistanceSize > 0;
    }

    private static boolean isTagSizeLimited(Entity entity) {
        HypixelLocation.Zone zone = HypixelLocation.zone();
        return zone == HypixelLocation.Zone.MINIGAME
                || zone == HypixelLocation.Zone.DUNGEON && (!(entity instanceof Player player) || EntityScales.isNpc(player));
    }

    private static boolean isInLevel(Entity entity) {
        return EntityFacts.isInLevel(entity);
    }

    // 26.2 renamed getMainCamera, and 1.21.11 renamed getPosition.
    private static Vec3 cameraPosition() {
        //? if >=26.2 {
        return Minecraft.getInstance().gameRenderer.mainCamera().position();
        //?} elif >=1.21.11 {
        /*return Minecraft.getInstance().gameRenderer.getMainCamera().position();
         *///?} else
        //return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
    }

    //? if >=1.21.2 {
    // Keeps a name tag above a resized model.
    public static Vec3 followModel(Vec3 attachment, float scale) {
        if (attachment == null || scale == 1.0F || !ScaleMeConfig.moveNameTagWithScale) return attachment;
        return attachment.scale(scale);
    }
    //?}

    //? if <1.21.2 {
    /*// The item renderer sets this just before the same item's name tag is drawn.
    public static void setItemTop(double top) {
        itemTop = top;
    }

    // Keeps a name tag above a resized model. Armor stands use ArmorStandNameTags instead.
    public static double nameTagYOffset(Entity entity) {
        if (!ScaleMeConfig.moveNameTagWithScale) return 0.0D;
        if (entity instanceof Player || entity instanceof Mob) return entity.getBbHeight() * (EntityScales.modelScale(entity) - 1.0D);
        if (entity instanceof ItemEntity) return itemTop * (ScaleMeConfig.droppedItemScale - 1.0D);
        return 0.0D;
    }
    *///?}
}
