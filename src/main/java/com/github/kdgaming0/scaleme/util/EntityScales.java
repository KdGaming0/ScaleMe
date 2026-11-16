package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ItemOverride;
import com.github.kdgaming0.scaleme.config.ItemOverrides;
import com.github.kdgaming0.scaleme.config.MobOverride;
import com.github.kdgaming0.scaleme.config.MobOverrides;
import com.github.kdgaming0.scaleme.config.OverrideVisibility;
import com.github.kdgaming0.scaleme.config.PlayerOverride;
import com.github.kdgaming0.scaleme.config.PlayerOverrides;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.duck.InLevelHolder;
import com.github.kdgaming0.scaleme.duck.StandLayoutHolder;
import com.github.kdgaming0.scaleme.duck.TagWidthHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Shared scaling rules used by mixins. With Hypixel safeguards to protect against giving players an unfair advantage in certain locations.
public final class EntityScales {
    // Vanilla draws name tag text at this size.
    private static final double TAG_BLOCKS_PER_PIXEL = 0.025D;

    // Top of the dropped item being drawn, unscaled and including its bob. Render thread only.
    //? if <1.21.2
    //private static double itemTop;

    private EntityScales() {
    }

    // Your player, or the menu's stand-in for you.
    private static boolean isOwner(Entity entity) {
        return entity == Minecraft.getInstance().player || PlayerScales.isOwnerPreview(entity);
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
        if (isOwner(entity)) return ScaleMeConfig.ownerScale;
        if (entity instanceof Player player) {
            if (isResizableNpc(player)) return npcScale(player);
            return isNpc(player) ? 1.0F : othersScale(PlayerScales.modelScale(player, ScaleMeConfig.othersScale));
        }
        if (entity instanceof Mob mob) return mobScale(mob);
        return otherEntityScale(entity);
    }

    public static float otherEntityScale(Entity entity) {
        if (entity instanceof LivingEntity || entity instanceof ItemEntity) return 1.0F;
        return isLimitedZone() ? 1.0F : MobScales.otherScale(entity);
    }

    public static boolean isHidden(Entity entity) {
        if (ScaleMeConfig.hideOtherPlayersMode == ScaleMeConfig.HideOtherPlayers.OFF && !PlayerOverrides.anyHides()
                && !MobOverrides.anyHides()) return false;
        if (isOwner(entity)) return false;
        if (entity instanceof Player player) {
            PlayerOverride override = PlayerScales.overrideFor(player);
            OverrideVisibility visibility = override != null ? override.visibility : OverrideVisibility.DEFAULT;
            if (visibility != OverrideVisibility.DEFAULT) return visibility == OverrideVisibility.HIDE;
            return ScaleMeConfig.hideOtherPlayersMode != ScaleMeConfig.HideOtherPlayers.OFF && !isNpc(player) && hiddenByDistance(player);
        }
        if (entity instanceof ArmorStand stand) return ArmorStandNameTags.labelsHiddenOwner(stand);
        if (entity instanceof ItemEntity || !MobOverrides.anyHides()) return false;
        MobOverride override = MobScales.overrideFor(entity);
        return override != null && override.visibility == OverrideVisibility.HIDE;
    }

    private static boolean hiddenByDistance(Player player) {
        return switch (ScaleMeConfig.hideOtherPlayersMode) {
            case OFF -> false;
            case EVERYWHERE -> true;
            case WITHIN -> {
                Player own = Minecraft.getInstance().player;
                double distance = ScaleMeConfig.hideOtherPlayersDistance;
                yield own != null && own.distanceToSqr(player) <= distance * distance;
            }
        };
    }

    public static boolean isNameTagTooFar(Entity entity) {
        int max = ScaleMeConfig.nameTagMaxDistance;
        if (max >= 64) return false;
        return cameraPosition().distanceToSqr(entity.position()) > (double) max * max && isInLevel(entity);
    }

    public static float mobScale(Mob mob) {
        return isLimitedZone() ? 1.0F : MobScales.scale(mob);
    }

    /**
     * How much higher a rider sits on a resized mob. It only moves the drawing and the camera, never the rider itself,
     * so servers see nothing.
     */
    public static Vec3 seatOffset(Entity rider) {
        // A label stand riding a mob is moved by ArmorStandNameTags, which follows Move Name Tag With Scale.
        Entity vehicle = rider.getVehicle();
        if (rider instanceof ArmorStand || vehicle == null || vehicle instanceof Player) return Vec3.ZERO;
        float scale = modelScale(vehicle);
        if (scale == 1.0F) return Vec3.ZERO;
        // Seats became attachment points in 1.20.5.
        //? if >=1.21 {
        Vec3 seat = vehicle.getPassengerRidingPosition(rider).subtract(vehicle.position());
        //?} else
        //Vec3 seat = new Vec3(0.0D, vehicle.getPassengersRidingOffset(), 0.0D);
        return seat.scale(scale - 1.0D);
    }

    /**
     * Where a lead attaches to a resized mob, relative to the mob.
     */
    public static Vec3 leashOffset(Entity leashed, Vec3 offset) {
        if (!(leashed instanceof Mob mob)) return offset;
        float scale = mobScale(mob);
        return scale == 1.0F ? offset : offset.scale(scale);
    }

    private static float othersScale(float configured) {
        return switch (HypixelLocation.zone()) {
            case MINIGAME -> 1.0F;
            case DUNGEON -> Math.min(configured, 1.0F);
            default -> configured;
        };
    }

    /**
     * How big an item held in third person is drawn, relative to the hand. A player or mob override's size wins, then
     * the item override for that item, then the main Hand settings.
     */
    public static float heldItemScale(LivingEntity holder, int slot, ItemStack stack) {
        if (!ScaleMeConfig.customHandEnabled || stack.isEmpty() || holder instanceof ArmorStand) return 1.0F;
        if (isOwner(holder)) return heldItemSize(holder, slot, stack, Holder.OWNER);

        // A menu preview's size stands in for the override's, under the same limits.
        if (holder instanceof Player player) {
            Float preview = PlayerScales.previewHeldItemScale(player);
            if (isResizableNpc(player)) {
                if (HypixelLocation.zone() == HypixelLocation.Zone.DUNGEON) return 1.0F;
                if (preview != null) return preview;
                PlayerOverride override = PlayerScales.overrideFor(player);
                return override != null ? override.heldItemScale : heldItemSize(holder, slot, stack, Holder.NPC);
            }
            if (isNpc(player)) return 1.0F;
            if (preview != null) return othersScale(preview);
            PlayerOverride override = PlayerScales.overrideFor(player);
            return othersScale(override != null ? override.heldItemScale : heldItemSize(holder, slot, stack, Holder.OTHERS));
        }

        if (holder instanceof Mob mob) {
            if (isLimitedZone()) return 1.0F;
            Float preview = MobScales.previewHeldItemScale(mob);
            if (preview != null) return preview;
            MobOverride override = MobScales.overrideFor(mob);
            return override != null ? override.heldItemScale : heldItemSize(holder, slot, stack, Holder.MOB);
        }
        return 1.0F;
    }

    private enum Holder { OWNER, OTHERS, NPC, MOB }

    private static final double HELD_ITEM_REACH = 0.75D;

    public static double heldItemReach(LivingEntity holder) {
        return heldItemReach(holder, modelScale(holder));
    }

    private static double heldItemReach(LivingEntity holder, float modelScale) {
        return HELD_ITEM_REACH * modelScale * Math.max(0.0D, largestHeldItemScale(holder) - 1.0D);
    }

    private static float largestHeldItemScale(LivingEntity holder) {
        if (!canEnlargeHeldItems()) return 1.0F;
        boolean rightHanded = holder.getMainArm() == HumanoidArm.RIGHT;
        ItemStack right = rightHanded ? holder.getMainHandItem() : holder.getOffhandItem();
        ItemStack left = rightHanded ? holder.getOffhandItem() : holder.getMainHandItem();
        return Math.max(heldItemScale(holder, 0, right), heldItemScale(holder, 1, left));
    }

    private static float heldItemSize(LivingEntity holder, int slot, ItemStack stack, Holder kind) {
        ItemOverride override = HandOverrides.heldOverride(holder, slot, stack);
        if (override != null) {
            HandSettings settings = override.settings;
            if (!settings.splitHeldItemSize) return settings.heldItemSize;
            return switch (kind) {
                case OWNER -> settings.ownerHeldItemSize;
                case OTHERS -> settings.othersHeldItemSize;
                case NPC -> settings.npcHeldItemSize;
                case MOB -> settings.mobHeldItemSize;
            };
        }
        if (!ScaleMeConfig.splitHeldItemSize) return ScaleMeConfig.heldItemSize;
        return switch (kind) {
            case OWNER -> ScaleMeConfig.ownerHeldItemSize;
            case OTHERS -> ScaleMeConfig.othersHeldItemSize;
            case NPC -> ScaleMeConfig.npcHeldItemSize;
            case MOB -> ScaleMeConfig.mobHeldItemSize;
        };
    }

    // Whether anyone's held item could be drawn larger, checked before reading what a holder holds.
    private static boolean canEnlargeHeldItems() {
        if (!ScaleMeConfig.customHandEnabled) return false;
        if (ScaleMeConfig.splitHeldItemSize
                ? ScaleMeConfig.ownerHeldItemSize > 1.0F || ScaleMeConfig.othersHeldItemSize > 1.0F
                || ScaleMeConfig.npcHeldItemSize > 1.0F || ScaleMeConfig.mobHeldItemSize > 1.0F
                : ScaleMeConfig.heldItemSize > 1.0F) return true;
        return !ItemOverrides.all().isEmpty() || HandOverrides.edited() != null || PlayerOverrides.anyEnabled()
                || MobOverrides.anyEnabled() || PlayerScales.hasPreview() || MobScales.hasPreview();
    }

    // Whether a held item size other than your own is set, before Hypixel limits.
    private static boolean changesOthersHeldItems() {
        if (!ScaleMeConfig.customHandEnabled) return false;
        if (changesOthersHeldItems(ScaleMeConfig.splitHeldItemSize, ScaleMeConfig.heldItemSize,
                ScaleMeConfig.othersHeldItemSize, ScaleMeConfig.npcHeldItemSize, ScaleMeConfig.mobHeldItemSize)) return true;
        for (ItemOverride override : ItemOverrides.all()) {
            HandSettings settings = override.settings;
            if (override.enabled && changesOthersHeldItems(settings.splitHeldItemSize, settings.heldItemSize,
                    settings.othersHeldItemSize, settings.npcHeldItemSize, settings.mobHeldItemSize)) return true;
        }
        return false;
    }

    private static boolean changesOthersHeldItems(boolean split, float all, float others, float npc, float mob) {
        return split ? others != 1.0F || npc != 1.0F || mob != 1.0F : all != 1.0F;
    }

    public static float npcScale() {
        return HypixelLocation.zone() == HypixelLocation.Zone.DUNGEON ? 1.0F : ScaleMeConfig.npcScale;
    }

    public static float npcScale(Player npc) {
        return HypixelLocation.zone() == HypixelLocation.Zone.DUNGEON ? 1.0F : PlayerScales.modelScale(npc, ScaleMeConfig.npcScale);
    }

    public static float droppedItemScale() {
        return isLimitedZone() ? 1.0F : ScaleMeConfig.droppedItemScale;
    }

    public static float nameTagScale(Entity entity) {
        if (isTagSizeLimited(entity)) return 1.0F;
        if (entity instanceof Player player && player != Minecraft.getInstance().player) {
            Float override = PlayerScales.tagScale(player);
            if (override != null) return override;
        }

        return ScaleMeConfig.splitNameTagScale ? splitNameTagScale(entity) : ScaleMeConfig.nameTagScale;
    }

    // Past this distance a tag stops shrinking, as far as Name Tag Size at Distance asks.
    private static final double KEEP_SIZE_FROM = 8.0D;

    public static float distanceTagScale(Entity entity) {
        return distanceTagScale(entity, ScaleMeConfig.splitNameTagDistanceSize ? splitDistanceSize(entity) : ScaleMeConfig.nameTagDistanceSize);
    }

    public static float distanceTagScale(Entity entity, int strength) {
        if (strength == 0 || isTagSizeLimited(entity)) return 1.0F;

        double distance = cameraPosition().distanceTo(entity.position().add(0.0D, entity.getBbHeight(), 0.0D));
        if (distance <= KEEP_SIZE_FROM || !isInLevel(entity)) return 1.0F;
        return (float) Math.pow(distance / KEEP_SIZE_FROM, strength / 100.0D);
    }

    private static boolean usesDistanceSize() {
        if (!ScaleMeConfig.splitNameTagDistanceSize) return ScaleMeConfig.nameTagDistanceSize > 0;
        return ScaleMeConfig.ownerTagDistanceSize > 0 || ScaleMeConfig.othersTagDistanceSize > 0
                || ScaleMeConfig.npcTagDistanceSize > 0 || ScaleMeConfig.otherTagDistanceSize > 0
                || ScaleMeConfig.armorStandTagDistanceSize > 0 || ScaleMeConfig.itemTagDistanceSize > 0;
    }

    private static boolean isTagSizeLimited(Entity entity) {
        HypixelLocation.Zone zone = HypixelLocation.zone();
        return zone == HypixelLocation.Zone.MINIGAME
                || zone == HypixelLocation.Zone.DUNGEON && (!(entity instanceof Player player) || isNpc(player));
    }

    private static int splitDistanceSize(Entity entity) {
        if (entity instanceof Player player) {
            if (player == Minecraft.getInstance().player) return ScaleMeConfig.ownerTagDistanceSize;
            return isNpc(player) ? ScaleMeConfig.npcTagDistanceSize : ScaleMeConfig.othersTagDistanceSize;
        }
        if (entity instanceof ItemEntity) return ScaleMeConfig.itemTagDistanceSize;
        if (entity instanceof ArmorStand) return ScaleMeConfig.armorStandTagDistanceSize;
        return ScaleMeConfig.otherTagDistanceSize;
    }

    private static boolean isInLevel(Entity entity) {
        return ((InLevelHolder) entity).scaleme$isInLevel();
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

    public static float labelTagScale(float configured) {
        return isLimitedZone() ? 1.0F : configured;
    }

    public static boolean isLimitedZone() {
        HypixelLocation.Zone zone = HypixelLocation.zone();
        return zone == HypixelLocation.Zone.MINIGAME || zone == HypixelLocation.Zone.DUNGEON;
    }

    public static boolean hasLimitedSettings() {
        return othersScale(ScaleMeConfig.othersScale) != ScaleMeConfig.othersScale
                || npcScale() != ScaleMeConfig.npcScale
                || isLimitedZone() && PlayerOverrides.anyEnabled()
                || droppedItemScale() != ScaleMeConfig.droppedItemScale
                || isLimitedZone() && (MobScales.configured() || ScaleMeConfig.otherEntityScale != 1.0F)
                || isLimitedZone() && changesOthersHeldItems()
                || ThirdPersonCamera.isLimited()
                || ScreenOverlays.isLimited()
                || hasLimitedNameTags();
    }

    private static boolean hasLimitedNameTags() {
        if (!isLimitedZone()) return false;
        if (usesDistanceSize()) return true;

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
        if (entity instanceof Player || entity instanceof Mob) return entity.getBbHeight() * (modelScale(entity) - 1.0D);
        if (entity instanceof ItemEntity) return itemTop * (ScaleMeConfig.droppedItemScale - 1.0D);
        return 0.0D;
    }
    *///?}

    // Grows the culling box so scaled models and name tags don't vanish at the screen edge.
    public static AABB expandCullingBox(AABB box, Entity entity) {
        Vec3 seat = seatOffset(entity);
        if (seat != Vec3.ZERO) box = box.expandTowards(seat);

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

        if (entity instanceof Player || entity instanceof Mob) {
            float modelScale = modelScale(entity);
            double extra = Math.max(0.0D, modelScale - 1.0D);
            double heldReach = heldItemReach((LivingEntity) entity, modelScale);
            return grow(box, Math.max(Math.max(entity.getBbWidth() * 0.5D * extra, heldReach), tagHalfWidth),
                    Math.max(entity.getBbHeight() * extra, heldReach) + tagScale);
        }

        float scale = otherEntityScale(entity);
        // Other entities are scaled around their position, which can sit in the middle of the box (item frames).
        if (scale > 1.0F) {
            Vec3 p = entity.position();
            box = box.minmax(new AABB(p.x + (box.minX - p.x) * scale, p.y + (box.minY - p.y) * scale, p.z + (box.minZ - p.z) * scale,
                    p.x + (box.maxX - p.x) * scale, p.y + (box.maxY - p.y) * scale, p.z + (box.maxZ - p.z) * scale));
        }
        return grow(box, tagHalfWidth, tagScale);
    }

    private static float enlargedTagScale(Entity entity) {
        if (!canEnlargeTags() || !(entity instanceof Player) && !entity.hasCustomName()) return 0.0F;

        float tagScale = nameTagScale(entity) * distanceTagScale(entity);
        return tagScale > 1.0F ? tagScale : 0.0F;
    }

    // Whether any name tag could be drawn larger, checked before reading an entity's name.
    private static boolean canEnlargeTags() {
        if (usesDistanceSize() || PlayerOverrides.anyEnabled() || PlayerScales.hasPreview()) return true;
        if (!ScaleMeConfig.splitNameTagScale) return ScaleMeConfig.nameTagScale > 1.0F;
        return ScaleMeConfig.ownerNameTagScale > 1.0F || ScaleMeConfig.othersNameTagScale > 1.0F
                || ScaleMeConfig.npcNameTagScale > 1.0F || ScaleMeConfig.itemNameTagScale > 1.0F
                || ScaleMeConfig.armorStandNameTagScale > 1.0F || ScaleMeConfig.otherNameTagScale > 1.0F;
    }

    private static double nameTagHalfWidth(Entity entity, float tagScale) {
        if (tagScale <= 1.0F) return 0.0D;

        TagWidthHolder holder = (TagWidthHolder) entity;
        int refreshBucket = refreshBucket(entity);

        if (holder.scaleme$tagWidthBucket() != refreshBucket) {
            holder.scaleme$setTagWidth(Minecraft.getInstance().font.width(entity.getDisplayName()), refreshBucket);
        }

        return holder.scaleme$tagWidth() * TAG_BLOCKS_PER_PIXEL * 0.5D * tagScale;
    }

    // Changes every 4 ticks, on a different tick for each entity, so what is cached per entity isn't all looked up again
    // in the same frame.
    public static int refreshBucket(Entity entity) {
        return (entity.tickCount + entity.getId()) >> 2;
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
