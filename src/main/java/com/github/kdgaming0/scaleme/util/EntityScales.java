package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.override.*;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

// Shared scaling rules used by mixins. With Hypixel safeguards to protect against giving players an unfair advantage in certain locations.
public final class EntityScales {
    private EntityScales() {
    }

    // Your player, or the menu's stand-in for you.
    static boolean isOwner(Entity entity) {
        return entity == Minecraft.getInstance().player || MenuPreview.isOwnerStandIn(entity);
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
        if (!ScaleGates.sizes) return 1.0F;
        if (isOwner(entity)) return ScaleMeConfig.ownerScale;
        if (entity instanceof Player player) {
            if (isResizableNpc(player)) return npcScale(player);
            return isNpc(player) ? 1.0F : othersScale(PlayerScales.modelScale(player, ScaleMeConfig.othersScale));
        }
        if (entity instanceof Mob mob) return mobScale(mob);
        return otherEntityScale(entity);
    }

    public static float otherEntityScale(Entity entity) {
        if (!ScaleGates.otherEntities || entity instanceof LivingEntity || entity instanceof ItemEntity) return 1.0F;
        return isLimitedZone() ? 1.0F : MobScales.otherScale(entity);
    }

    public static boolean isHidden(Entity entity) {
        if (!ScaleGates.anyHides) return false;
        if (isOwner(entity)) return false;
        if (entity instanceof Player player) {
            PlayerOverride override = PlayerScales.overrideFor(player);
            OverrideVisibility visibility = override != null ? override.visibility : OverrideVisibility.DEFAULT;
            if (visibility != OverrideVisibility.DEFAULT) return visibility == OverrideVisibility.HIDE;
            if (ScaleMeConfig.hideOtherPlayersMode == ScaleMeConfig.HideOtherPlayers.OFF || isNpc(player)) return false;
            // The SkyBlock area filter needs Hypixel's location, known from 1.21.9.
            //? if >=1.21.9 {
            if (!SkyblockAreas.hidesPlayersHere()) return false;
            //?}
            return hiddenByDistance(player);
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

    public static float mobScale(Mob mob) {
        return !ScaleGates.sizes || isLimitedZone() ? 1.0F : MobScales.scale(mob);
    }

    /**
     * How much higher a rider sits on a resized mob. It only moves the drawing and the camera, never the rider itself,
     * so servers see nothing.
     */
    public static Vec3 seatOffset(Entity rider) {
        // A label stand riding a mob is moved by ArmorStandNameTags, which follows Move Name Tag With Scale.
        if (!ScaleGates.sizes || !rider.isPassenger()) return Vec3.ZERO;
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
        if (!ScaleGates.heldItems || stack.isEmpty() || holder instanceof ArmorStand) return 1.0F;
        if (isOwner(holder)) return heldItemSize(holder, slot, stack, Holder.OWNER);

        // A menu preview's size stands in for the override's, under the same limits.
        if (holder instanceof Player player) {
            float preview = MenuPreview.heldItemScale(player);
            if (isResizableNpc(player)) {
                if (HypixelLocation.zone() == HypixelLocation.Zone.DUNGEON) return 1.0F;
                if (preview >= 0.0F) return preview;
                PlayerOverride override = PlayerScales.overrideFor(player);
                return override != null ? override.heldItemScale : heldItemSize(holder, slot, stack, Holder.NPC);
            }
            if (isNpc(player)) return 1.0F;
            if (preview >= 0.0F) return othersScale(preview);
            PlayerOverride override = PlayerScales.overrideFor(player);
            return othersScale(override != null ? override.heldItemScale : heldItemSize(holder, slot, stack, Holder.OTHERS));
        }

        if (holder instanceof Mob mob) {
            if (isLimitedZone()) return 1.0F;
            float preview = MenuPreview.heldItemScale(mob);
            if (preview >= 0.0F) return preview;
            MobOverride override = MobScales.overrideFor(mob);
            return override != null ? override.heldItemScale : heldItemSize(holder, slot, stack, Holder.MOB);
        }
        return 1.0F;
    }

    private enum Holder {OWNER, OTHERS, NPC, MOB}

    private static final double HELD_ITEM_REACH = 0.75D;

    public static double heldItemReach(LivingEntity holder) {
        return heldItemReach(holder, modelScale(holder));
    }

    static double heldItemReach(LivingEntity holder, float modelScale) {
        if (!ScaleGates.enlargeHeldItems) return 0.0D;
        return HELD_ITEM_REACH * modelScale * Math.max(0.0D, largestHeldItemScale(holder) - 1.0D);
    }

    private static float largestHeldItemScale(LivingEntity holder) {
        if (!ScaleGates.enlargeHeldItems) return 1.0F;
        if (holder instanceof Mob && isLimitedZone()) return 1.0F;
        ItemStack main = holder.getMainHandItem();
        ItemStack off = holder.getOffhandItem();
        if (main.isEmpty() && off.isEmpty()) return 1.0F;
        boolean rightHanded = holder.getMainArm() == HumanoidArm.RIGHT;
        ItemStack right = rightHanded ? main : off;
        ItemStack left = rightHanded ? off : main;
        float r = right.isEmpty() ? 1.0F : heldItemScale(holder, 0, right);
        float l = left.isEmpty() ? 1.0F : heldItemScale(holder, 1, left);
        return Math.max(r, l);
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
    static boolean canEnlargeHeldItems() {
        if (!ScaleMeConfig.customHandActive()) return false;
        if (ScaleMeConfig.splitHeldItemSize
                ? ScaleMeConfig.ownerHeldItemSize > 1.0F || ScaleMeConfig.othersHeldItemSize > 1.0F
                || ScaleMeConfig.npcHeldItemSize > 1.0F || ScaleMeConfig.mobHeldItemSize > 1.0F
                : ScaleMeConfig.heldItemSize > 1.0F) return true;
        return !ItemOverrides.all().isEmpty() || MenuPreview.edited() != null || PlayerOverrides.anyEnabled()
                || MobOverrides.anyEnabled() || MenuPreview.showsSizes();
    }

    // Whether a held item size other than your own is set, before Hypixel limits.
    private static boolean changesOthersHeldItems() {
        if (!ScaleMeConfig.customHandActive()) return false;
        if (changesOthersHeldItems(ScaleMeConfig.splitHeldItemSize, ScaleMeConfig.heldItemSize,
                ScaleMeConfig.othersHeldItemSize, ScaleMeConfig.npcHeldItemSize, ScaleMeConfig.mobHeldItemSize))
            return true;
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
        return !ScaleMeConfig.modEnabled || HypixelLocation.zone() == HypixelLocation.Zone.DUNGEON ? 1.0F : ScaleMeConfig.npcScale;
    }

    public static float npcScale(Player npc) {
        return !ScaleMeConfig.modEnabled || HypixelLocation.zone() == HypixelLocation.Zone.DUNGEON ? 1.0F : PlayerScales.modelScale(npc, ScaleMeConfig.npcScale);
    }

    public static float droppedItemScale() {
        return !ScaleMeConfig.modEnabled || isLimitedZone() ? 1.0F : ScaleMeConfig.droppedItemScale;
    }

    public static boolean isLimitedZone() {
        HypixelLocation.Zone zone = HypixelLocation.zone();
        return zone == HypixelLocation.Zone.MINIGAME || zone == HypixelLocation.Zone.DUNGEON;
    }

    public static boolean hasLimitedSettings() {
        if (!ScaleMeConfig.modEnabled) return false;
        return othersScale(ScaleMeConfig.othersScale) != ScaleMeConfig.othersScale
                || npcScale() != ScaleMeConfig.npcScale
                || isLimitedZone() && PlayerOverrides.anyEnabled()
                || droppedItemScale() != ScaleMeConfig.droppedItemScale
                || isLimitedZone() && (MobScales.configured() || ScaleMeConfig.otherEntityScale != 1.0F)
                || isLimitedZone() && changesOthersHeldItems()
                || ThirdPersonCamera.isLimited()
                || ScreenOverlays.isLimited()
                || NameTagScales.hasLimitedNameTags()
                || EntityHighlights.isLimited();
    }

    //? if <1.21.2 {
    /*public static float shadowScale(Entity entity) {
        return entity instanceof ItemEntity ? droppedItemScale() : modelScale(entity);
    }
    *///?}

    // Changes every 4 ticks, on a different tick for each entity, so what is cached per entity isn't all looked up again
    // in the same frame.
    public static int refreshBucket(Entity entity) {
        return (entity.tickCount + entity.getId()) >> 2;
    }
}
