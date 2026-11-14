package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The rules for the first-person screen overlays and the Totem of Undying animation. In Hypixel minigames the pumpkin
 * and powder snow overlays stay at full strength.
 */
public final class ScreenOverlays {
    private static final float FIRE_TOP = 0.2F;
    private static final float FIRE_DEPTH = 0.5F;
    private static final int TOTEM_TICKS = 40;
    private static final float TOTEM_HALF_SIZE = 0.6F;
    private static final int PREVIEW_PAUSE_TICKS = 10;

    public enum Preview {NONE, FIRE, PUMPKIN, POWDER_SNOW, PORTAL, UNDERWATER, SPYGLASS, TOTEM}

    private static Preview preview = Preview.NONE;
    private static int previewTicks;

    private ScreenOverlays() {
    }

    public static float fireLower() {
        if (ScaleMeConfig.fireOverlayLower == 0) return 0.0F;
        float outOfView = FIRE_TOP + FIRE_DEPTH * tanHalfFov();
        return ScaleMeConfig.fireOverlayLower / 100.0F * outOfView;
    }

    public static float fireOpacity() {
        return ScaleMeConfig.fireOverlayOpacity / 100.0F;
    }

    public static float pumpkinOpacity() {
        return limited() ? 1.0F : ScaleMeConfig.pumpkinOverlayOpacity / 100.0F;
    }

    public static float powderSnowOpacity() {
        return limited() ? 1.0F : ScaleMeConfig.powderSnowOverlayOpacity / 100.0F;
    }

    public static float portalOpacity() {
        return ScaleMeConfig.portalOverlayOpacity / 100.0F;
    }

    public static float underwaterOpacity() {
        return ScaleMeConfig.underwaterOverlayOpacity / 100.0F;
    }

    public static float spyglassOpacity() {
        return ScaleMeConfig.spyglassOverlayOpacity / 100.0F;
    }

    public static int withOpacity(int argb, float opacity) {
        int alpha = Math.round((argb >>> 24) * opacity);
        return alpha << 24 | argb & 0xFFFFFF;
    }

    public static float totemSize() {
        return ScaleMeConfig.totemAnimationSize / 100.0F;
    }

    public static int totemTicks() {
        return Math.max(1, Math.round(TOTEM_TICKS * ScaleMeConfig.totemAnimationDuration / 100.0F));
    }

    public static boolean totemHidden(int ticksLeft, float partialTick) {
        if (ScaleMeConfig.totemAnimationSize == 0) return true;
        float progress = (totemTicks() - ticksLeft + partialTick) / totemTicks();
        return progress < 0.0F || progress >= 1.0F;
    }

    public static float totemHeight(float depth, float scale) {
        if (ScaleMeConfig.totemAnimationHeight == 0) return 0.0F;
        float edge = Math.abs(depth) * tanHalfFov() + TOTEM_HALF_SIZE * scale * totemSize();
        return ScaleMeConfig.totemAnimationHeight / 100.0F * edge;
    }

    // Before 1.21.10 the animation is drawn flat over the screen, in GUI pixels.
    //? if <1.21.10 {
    /*public static float totemHeightOnGui(float screenHeight, float maxScale) {
        if (ScaleMeConfig.totemAnimationHeight == 0) return 0.0F;
        float edge = screenHeight / 2.0F + TOTEM_HALF_SIZE * maxScale * totemSize();
        return ScaleMeConfig.totemAnimationHeight / 100.0F * edge;
    }
    *///?}

    private static float tanHalfFov() {
        return (float) Math.tan(Math.toRadians(HandAnimations.handFov(HandPresets.VANILLA_HAND_FOV) / 2.0F));
    }

    public static boolean isLimited() {
        return limited() && (ScaleMeConfig.pumpkinOverlayOpacity != 100 || ScaleMeConfig.powderSnowOverlayOpacity != 100);
    }

    private static boolean limited() {
        return HypixelLocation.zone() == HypixelLocation.Zone.MINIGAME;
    }

    public static Preview preview() {
        return preview;
    }

    public static void setPreview(Preview shown) {
        if (preview != Preview.TOTEM && shown == Preview.TOTEM) previewTicks = Integer.MAX_VALUE;
        if (preview == Preview.TOTEM && shown != Preview.TOTEM) resetTotem();
        preview = shown;
    }

    public static void tickPreview() {
        if (preview != Preview.TOTEM || Minecraft.getInstance().player == null) return;
        if (previewTicks++ < totemTicks() + PREVIEW_PAUSE_TICKS) return;
        previewTicks = 0;
        //? if >=26.3 {
        Minecraft.getInstance().player.displayItemActivation(new ItemStack(Items.TOTEM_OF_UNDYING));
        //?} else
        //Minecraft.getInstance().gameRenderer.displayItemActivation(new ItemStack(Items.TOTEM_OF_UNDYING));
    }

    private static void resetTotem() {
        //? if >=26.3 {
        if (Minecraft.getInstance().player != null) Minecraft.getInstance().player.resetItemActivation();
        //?}
    }
}
