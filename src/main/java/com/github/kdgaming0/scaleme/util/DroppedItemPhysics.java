package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;

//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.duck.RenderExtrasHolder;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.util.Mth;
//?} else {
/*import net.minecraft.client.renderer.block.model.ItemTransform;
*///?}

public final class DroppedItemPhysics {
    private static final float FLAT_DEPTH = 0.0625F;
    private static final float HOVER = 0.0625F;
    private static final float CLUSTER_SPREAD = 0.15F;
    private static final float GROUND_GAP = 0.002F;

    private static boolean drawingFlatCluster;

    private DroppedItemPhysics() {
    }

    // Water pushes items along the floor, flipping onGround from tick to tick, so they only lie flat out of it.
    public static boolean resting(ItemEntity entity) {
        return entity.onGround() && !entity.isInWater();
    }

    public static boolean liesFlat(boolean onGround) {
        return ScaleMeConfig.modEnabled && ScaleMeConfig.droppedItemsLieFlat && onGround;
    }

    public static float bobWave(boolean liesFlat, float vanillaWave) {
        return liesFlat || (ScaleMeConfig.modEnabled && !ScaleMeConfig.droppedItemBobbing) ? -1.0F : vanillaWave;
    }

    public static boolean keepsDirection(boolean liesFlat) {
        return liesFlat || (ScaleMeConfig.modEnabled && !ScaleMeConfig.droppedItemSpin);
    }

    public static float spinAge(float ageInTicks) {
        return ScaleMeConfig.modEnabled ? ageInTicks * ScaleMeConfig.droppedItemSpinSpeed / 100.0F : ageInTicks;
    }

    public static void raise(PoseStack poseStack, AABB bounds, int count) {
        if (isFlat(bounds)) {
            poseStack.translate(0.0F, flatClusterSpread(bounds, count) - (float) bounds.minZ + GROUND_GAP, 0.0F);
        } else {
            poseStack.translate(0.0F, -(float) bounds.minY + GROUND_GAP, 0.0F);
        }
    }

    public static void layDown(PoseStack poseStack, AABB bounds) {
        if (!isFlat(bounds)) return;

        // PoseStack.rotateDegrees was added in 26.3.
        //? if >=26.3 {
        poseStack.rotateDegrees(Axis.XP, -90.0F);
        //?} else
        //poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
        poseStack.translate(0.0F, -(float) (bounds.minY + bounds.maxY) / 2.0F, 0.0F);
    }

    public static void startCluster(boolean liesFlat) {
        drawingFlatCluster = liesFlat;
    }

    public static void endCluster() {
        drawingFlatCluster = false;
    }

    public static float clusterOffsetY(float vanillaY) {
        return drawingFlatCluster ? Math.abs(vanillaY) : vanillaY;
    }

    public static float lyingTop(AABB bounds, int count) {
        if (isFlat(bounds)) return (float) bounds.getZsize() + 2.0F * flatClusterSpread(bounds, count) + GROUND_GAP;
        return (float) bounds.getYsize() + (count > 1 ? CLUSTER_SPREAD : 0.0F) + GROUND_GAP;
    }

    private static boolean isFlat(AABB bounds) {
        return bounds.getZsize() <= FLAT_DEPTH;
    }

    private static float flatClusterSpread(AABB bounds, int count) {
        return (float) bounds.getZsize() * 1.5F * (count - 1) / 2.0F;
    }

    //? if >=1.21.2 {
    public static boolean liesFlat(ItemEntityRenderState state) {
        return liesFlat(RenderExtrasHolder.of(state).scaleme$onGround());
    }

    public static float bobWave(ItemEntityRenderState state, float vanillaWave) {
        return bobWave(liesFlat(state), vanillaWave);
    }

    public static boolean keepsDirection(ItemEntityRenderState state) {
        return keepsDirection(liesFlat(state));
    }

    public static float restAngle(ItemEntityRenderState state) {
        return RenderExtrasHolder.of(state).scaleme$restAngle();
    }

    public static void raise(PoseStack poseStack, ItemEntityRenderState state) {
        raise(poseStack, state.item.getModelBoundingBox(), state.count);
    }

    public static void layDown(PoseStack poseStack, ItemEntityRenderState state) {
        layDown(poseStack, state.item.getModelBoundingBox());
    }

    public static void startCluster(ItemEntityRenderState state) {
        startCluster(liesFlat(state));
    }

    public static void raiseNameTag(ItemEntityRenderState state) {
        raiseNameTag(null, state);
    }

    public static void raiseNameTag(ItemEntity entity, ItemEntityRenderState state) {
        if (!ScaleMeConfig.moveNameTagWithScale) return;

        float scale = EntityScales.droppedItemScale();
        if (scale == 1.0F || state.nameTag == null || state.nameTagAttachment == null || state.item.isEmpty()) return;

        AABB bounds = modelBounds(entity, state);
        float top = itemTop(state, bounds, Mth.sin(state.ageInTicks / 10.0F + state.bobOffset));
        state.nameTagAttachment = state.nameTagAttachment.add(0.0D, (scale - 1.0D) * top, 0.0D);
    }

    private static AABB modelBounds(ItemEntity entity, ItemEntityRenderState state) {
        if (entity == null) return state.item.getModelBoundingBox();
        EntityFacts<?> facts = EntityFacts.of(entity);
        int bucket = EntityScales.refreshBucket(entity);
        net.minecraft.world.item.ItemStack stack = entity.getItem();
        if (facts.itemBounds == null || facts.itemBoundsStack != stack || facts.itemBoundsBucket != bucket) {
            facts.itemBounds = state.item.getModelBoundingBox();
            facts.itemBoundsStack = stack;
            facts.itemBoundsBucket = bucket;
        }
        return facts.itemBounds;
    }

    public static float itemTop(ItemEntityRenderState state) {
        return itemTop(state, Mth.sin(state.ageInTicks / 10.0F + state.bobOffset));
    }

    // At a point of the bob: vanillaWave -1 is its bottom, 1 its top.
    public static float itemTop(ItemEntityRenderState state, float vanillaWave) {
        return itemTop(state, state.item.getModelBoundingBox(), vanillaWave);
    }

    private static float itemTop(ItemEntityRenderState state, AABB bounds, float vanillaWave) {
        if (liesFlat(state)) return lyingTop(bounds, state.count);

        return bobWave(state, vanillaWave) * 0.1F + 0.1F + HOVER + (float) bounds.getYsize();
    }
    //?} else {
    
    /*public static AABB groundBounds(ItemTransform ground, boolean gui3d) {
        float halfX = ground.scale.x() / 2.0F;
        float halfY = ground.scale.y() / 2.0F;
        float halfZ = (gui3d ? ground.scale.z() : ground.scale.z() / 16.0F) / 2.0F;
        return new AABB(ground.translation.x() - halfX, ground.translation.y() - halfY, ground.translation.z() - halfZ,
                ground.translation.x() + halfX, ground.translation.y() + halfY, ground.translation.z() + halfZ);
    }

    // Before 1.21.2 the whole render call is the cluster, so the flag also says whether this item lies flat.
    public static boolean drawingFlat() {
        return drawingFlatCluster;
    }
    *///?}
}
