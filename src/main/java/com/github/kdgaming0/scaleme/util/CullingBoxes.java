package com.github.kdgaming0.scaleme.util;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Grows the culling box so scaled models and name tags don't vanish at the screen edge. Anything Scale Me draws outside
// the vanilla box has to be covered here.
public final class CullingBoxes {
    // Vanilla draws name tag text at this size.
    private static final double TAG_BLOCKS_PER_PIXEL = 0.025D;

    private CullingBoxes() {
    }

    public static AABB expandCullingBox(AABB box, Entity entity) {
        if (!ScaleGates.culling) return box;
        Vec3 seat = EntityScales.seatOffset(entity);
        if (seat != Vec3.ZERO) box = box.expandTowards(seat);

        if (entity instanceof ArmorStand stand) {
            ArmorStandNameTags.Layout layout = ArmorStandNameTags.cullLayout(stand);
            if (layout == null) return box;

            double standTagHeight = Math.max(0.0D, layout.tagYOffset) + layout.tagScale;
            return grow(stand, box, nameTagHalfWidth(stand, layout.tagScale), standTagHeight);
        }

        float tagScale = enlargedTagScale(entity);
        double tagHalfWidth = nameTagHalfWidth(entity, tagScale);

        if (entity instanceof ItemEntity) {
            double extra = Math.max(0.0D, EntityScales.droppedItemScale() - 1.0D);
            return grow(entity, box, Math.max(0.25D * extra, tagHalfWidth), 0.5D * extra + tagScale);
        }

        if (entity instanceof Player || entity instanceof Mob) {
            float modelScale = EntityScales.modelScale(entity);
            double extra = Math.max(0.0D, modelScale - 1.0D);
            double heldReach = EntityScales.heldItemReach((LivingEntity) entity, modelScale);
            return grow(entity, box, Math.max(Math.max(entity.getBbWidth() * 0.5D * extra, heldReach), tagHalfWidth),
                    Math.max(entity.getBbHeight() * extra, heldReach) + tagScale);
        }

        float scale = EntityScales.otherEntityScale(entity);
        // Other entities are scaled around their position, which can sit in the middle of the box (item frames).
        if (scale > 1.0F) {
            Vec3 p = entity.position();
            double minX = Math.min(box.minX, p.x + (box.minX - p.x) * scale) - tagHalfWidth;
            double minY = Math.min(box.minY, p.y + (box.minY - p.y) * scale);
            double minZ = Math.min(box.minZ, p.z + (box.minZ - p.z) * scale) - tagHalfWidth;
            double maxX = Math.max(box.maxX, p.x + (box.maxX - p.x) * scale) + tagHalfWidth;
            double maxY = Math.max(box.maxY, p.y + (box.maxY - p.y) * scale) + tagScale;
            double maxZ = Math.max(box.maxZ, p.z + (box.maxZ - p.z) * scale) + tagHalfWidth;
            return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
        }
        return grow(entity, box, tagHalfWidth, tagScale);
    }

    private static float enlargedTagScale(Entity entity) {
        if (!ScaleGates.enlargeTags || !(entity instanceof Player) && !entity.hasCustomName()) return 0.0F;

        float tagScale = NameTagScales.nameTagScale(entity) * NameTagScales.distanceTagScale(entity);
        return tagScale > 1.0F ? tagScale : 0.0F;
    }

    private static double nameTagHalfWidth(Entity entity, float tagScale) {
        if (tagScale <= 1.0F) return 0.0D;

        EntityFacts<?> facts = EntityFacts.of(entity);
        int refreshBucket = EntityScales.refreshBucket(entity);

        if (facts.tagWidthBucket != refreshBucket) {
            facts.tagWidth = Minecraft.getInstance().font.width(entity.getDisplayName());
            facts.tagWidthBucket = refreshBucket;
        }

        return facts.tagWidth * TAG_BLOCKS_PER_PIXEL * 0.5D * tagScale;
    }

    private static AABB grow(Entity entity, AABB box, double horizontal, double vertical) {
        if (horizontal == 0.0D && vertical == 0.0D) return box;

        EntityFacts<?> facts = EntityFacts.of(entity);
        if (facts.cullBase == box && facts.cullH == horizontal && facts.cullV == vertical) {
            return facts.cullExpanded;
        }

        AABB expanded = new AABB(
                box.minX - horizontal,
                box.minY,
                box.minZ - horizontal,
                box.maxX + horizontal,
                box.maxY + vertical,
                box.maxZ + horizontal
        );
        facts.cullBase = box;
        facts.cullH = horizontal;
        facts.cullV = vertical;
        facts.cullExpanded = expanded;
        return expanded;
    }
}
