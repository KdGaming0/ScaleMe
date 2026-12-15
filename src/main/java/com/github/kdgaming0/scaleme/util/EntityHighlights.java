package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.override.HighlightColors;
import com.github.kdgaming0.scaleme.config.override.MobOverride;
import com.github.kdgaming0.scaleme.config.override.MobOverrides;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.github.kdgaming0.scaleme.config.override.PlayerOverrides;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Decides whether an entity should be outlined and in which color. On Hypixel, through-wall highlights are disabled
 * and entity and player highlights are disabled in minigames.
 */
public final class EntityHighlights {
    private EntityHighlights() {
    }

    /**
     * Returns an opaque ARGB outline color for the entity, or {@code 0} when it should not be highlighted.
     */
    public static int outlineColor(Entity entity) {
        if (!ScaleGates.highlights || !EntityFacts.isInLevel(entity)) return 0;
        if (EntityScales.isOwner(entity) || entity.isInvisible()) return 0;

        HypixelLocation.Zone zone = HypixelLocation.zone();
        if (zone == HypixelLocation.Zone.MINIGAME) return 0;

        if (entity instanceof Player player) {
            if (!PlayerOverrides.anyHighlights()) return 0;
            PlayerOverride override = PlayerScales.overrideFor(player);
            if (override == null || !override.highlight) return 0;
            boolean throughWalls = zone == HypixelLocation.Zone.OFF_HYPIXEL && override.highlightThroughWalls;
            if (!throughWalls && !hasLineOfSight(entity)) return 0;
            return HighlightColors.argb(override.highlightColor);
        }

        if (!MobOverrides.anyHighlights()) return 0;
        MobOverride override = MobScales.overrideFor(entity);
        if (override == null || !override.highlight) return 0;
        boolean throughWalls = zone == HypixelLocation.Zone.OFF_HYPIXEL && override.highlightThroughWalls;
        if (!throughWalls && !hasLineOfSight(entity)) return 0;
        return HighlightColors.argb(override.highlightColor);
    }

    /**
     * Whether any enabled highlight setting is currently restricted by Hypixel rules.
     */
    public static boolean isLimited() {
        HypixelLocation.Zone zone = HypixelLocation.zone();
        if (zone == HypixelLocation.Zone.OFF_HYPIXEL) return false;
        if (PlayerOverrides.anyThroughWallsHighlights() || MobOverrides.anyThroughWallsHighlights()) return true;
        return zone == HypixelLocation.Zone.MINIGAME
                && (PlayerOverrides.anyHighlights() || MobOverrides.anyHighlights());
    }

    private static boolean hasLineOfSight(Entity entity) {
        EntityFacts<?> facts = EntityFacts.of(entity);
        int bucket = EntityScales.refreshBucket(entity);
        if (facts.losBucket == bucket) return facts.losVisible;
        facts.losBucket = bucket;
        facts.losVisible = checkLineOfSight(entity);
        return facts.losVisible;
    }

    private static boolean checkLineOfSight(Entity entity) {
        Minecraft client = Minecraft.getInstance();
        Entity viewer = client.player;
        Level level = client.level;
        if (viewer == null || level == null) return false;

        Vec3 eye = viewer.getEyePosition();
        AABB box = entity.getBoundingBox();
        Vec3 center = box.getCenter();
        if (clearRay(level, viewer, eye, center)) return true;

        Vec3 upper = new Vec3(center.x, entity.getY() + entity.getBbHeight() * 0.85D, center.z);
        return clearRay(level, viewer, eye, upper);
    }

    private static boolean clearRay(Level level, Entity viewer, Vec3 from, Vec3 to) {
        // VISUAL ignores non-solid visual pass-throughs, Fluid.NONE lets underwater mobs remain visible.
        return level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, viewer))
                .getType() == HitResult.Type.MISS;
    }
}
