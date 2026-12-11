package com.github.kdgaming0.scaleme.preview;

import com.github.kdgaming0.scaleme.config.override.ItemOverride;
import com.github.kdgaming0.scaleme.util.EntityFacts;
import com.github.kdgaming0.scaleme.util.ScaleGates;
import com.github.kdgaming0.scaleme.util.ScreenOverlays;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.DoubleSupplier;

/**
 * What the settings menu makes the game show beyond its rules: set sizes for its preview entities, a stand-in for you,
 * the item override being edited, the sword block pose and a screen overlay. The rules ask here first. Everything is
 * empty outside the menu, which calls {@link #clear()} when it closes.
 */
public final class MenuPreview {
    public static final String VIEW_HOOK = "Settings menu preview";
    public static final String HUD_HOOK = "HUD in the settings menu preview";
    public static final String OVERLAY_HOOK = "Overlay previews in the settings menu";

    public enum Overlay {NONE, FIRE, PUMPKIN, POWDER_SNOW, PORTAL, UNDERWATER, SPYGLASS, TOTEM}

    private static final int TOTEM_PAUSE_TICKS = 10;
    private static final Map<Entity, Sizes> SIZES = new IdentityHashMap<>();
    private static boolean hasSizes;
    private static Entity ownerStandIn;
    private static ItemOverride edited;
    private static boolean blockPose;
    private static Overlay overlay = Overlay.NONE;
    private static int totemTicks;
    private static boolean totemResetPending;

    private MenuPreview() {
    }

    /**
     * Gives a preview entity set sizes, read every frame so a slider shows at once. A null size is left to the rules.
     */
    public static void show(Entity entity, DoubleSupplier model, DoubleSupplier tag, DoubleSupplier heldItem) {
        SIZES.put(entity, new Sizes(model, tag, heldItem));
        hasSizes = true;
        ScaleGates.refresh();
    }

    /**
     * Returns the preview model scale, or {@code -1.0F} when none is set for this entity.
     */
    public static float scale(Entity entity) {
        if (!hasSizes) return -1.0F;
        Sizes sizes = SIZES.get(entity);
        return sizes == null ? -1.0F : (float) sizes.model.getAsDouble();
    }

    /**
     * Returns the preview name tag scale, or {@code -1.0F} when none is set for this entity.
     */
    public static float tagScale(Entity entity) {
        if (!hasSizes) return -1.0F;
        Sizes sizes = SIZES.get(entity);
        return sizes == null || sizes.tag == null ? -1.0F : (float) sizes.tag.getAsDouble();
    }

    /**
     * Returns the preview held item scale, or {@code -1.0F} when none is set for this entity.
     */
    public static float heldItemScale(Entity entity) {
        if (!hasSizes) return -1.0F;
        Sizes sizes = SIZES.get(entity);
        return sizes == null || sizes.heldItem == null ? -1.0F : (float) sizes.heldItem.getAsDouble();
    }

    public static boolean showsSizes() {
        return hasSizes;
    }

    /**
     * The entity drawn as you in the held item lineup, which the rules treat as your own player.
     */
    public static void setOwnerStandIn(Entity entity) {
        ownerStandIn = entity;
    }

    public static boolean isOwnerStandIn(Entity entity) {
        return entity == ownerStandIn;
    }

    /**
     * Cleared each time the menu rebuilds, before the shown page sets its own.
     */
    public static void clearEntities() {
        SIZES.clear();
        hasSizes = false;
        ownerStandIn = null;
        ScaleGates.refresh();
    }

    public static ItemOverride edited() {
        return edited;
    }

    /**
     * The edited override for this holder: only your own player and the menu's entities, which aren't in the level.
     */
    public static ItemOverride editedFor(Entity holder) {
        if (edited == null) return null;
        return holder == Minecraft.getInstance().player || !EntityFacts.isInLevel(holder) ? edited : null;
    }

    public static void setEdited(ItemOverride override) {
        edited = override;
        ScaleGates.refresh();
    }

    public static boolean blockPose() {
        return blockPose;
    }

    public static void setBlockPose(boolean shown) {
        blockPose = shown;
    }

    public static Overlay overlay() {
        return overlay;
    }

    public static void setOverlay(Overlay shown) {
        if (overlay != Overlay.TOTEM && shown == Overlay.TOTEM) totemTicks = Integer.MAX_VALUE;
        if (overlay == Overlay.TOTEM && shown != Overlay.TOTEM) resetTotem();
        overlay = shown;
    }

    // Replays the totem animation while it is shown, with a short pause between plays.
    public static void tick() {
        if (overlay != Overlay.TOTEM || Minecraft.getInstance().player == null) return;
        if (totemTicks++ < ScreenOverlays.totemTicks() + TOTEM_PAUSE_TICKS) return;
        totemTicks = 0;
        //? if >=26.3 {
        Minecraft.getInstance().player.displayItemActivation(new ItemStack(Items.TOTEM_OF_UNDYING));
        //?} else
        //Minecraft.getInstance().gameRenderer.displayItemActivation(new ItemStack(Items.TOTEM_OF_UNDYING));
    }

    private static void resetTotem() {
        //? if >=26.3 {
        if (Minecraft.getInstance().player != null) Minecraft.getInstance().player.resetItemActivation();
        //?} else
        //totemResetPending = true;
    }

    // Before 26.3 the totem hook clears the animation, which ScreenEffectRenderer keeps privately.
    public static boolean takeTotemReset() {
        boolean pending = totemResetPending;
        totemResetPending = false;
        return pending;
    }

    /**
     * Ends the whole preview, as when the menu closes. The items chosen for your hands are kept, but no longer shown.
     */
    public static void clear() {
        clearEntities();
        edited = null;
        ScaleGates.refresh();
        blockPose = false;
        setOverlay(Overlay.NONE);
        PreviewViewport.clear();
        //? if >=1.21.10
        PreviewHeldItem.hide();
    }

    private record Sizes(DoubleSupplier model, DoubleSupplier tag, DoubleSupplier heldItem) {
    }
}
