package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;
import java.util.Optional;
//? if >=1.21.2 {
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
//?}
//? if >=1.21.2 && <26.1 {
/*import net.minecraft.client.renderer.entity.state.AvatarRenderState;
*///?}
//? if >=1.21 {
import net.minecraft.world.entity.Pose;
//?}
//? if <1.21.10 {
/*import net.minecraft.network.chat.CommonComponents;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
*///?}
//? if >=1.21 && <1.21.10 {
/*import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
*///?}
//? if <1.21 {
/*import net.minecraft.world.scores.Score;
*///?}

/**
 * The size of the model an inventory screen shows, and its optional own name tag. The model itself is drawn at normal
 * size and the size of the whole drawing is changed instead, so it stays centred, and it never grows out of its box.
 */
public final class InventoryModels {
    // Vanilla name tag scale in blocks per font pixel.
    private static final float TAG_SCALE = 0.025F;
    private static final float MIN_TAG_SCALE = 0.5F;
    private static final float MAX_TAG_SCALE = 1.5F;
    private static final float MIN_TEXT_SCALE = 0.4F;
    private static final float HEAD_GAP = 2.0F;
    private static final int LINE_STEP = 10;
    private static final float TOP_PADDING = 2.0F;
    private static final float BOTTOM_PADDING = 2.0F;
    private static final float SIDE_PADDING = 2.0F;

    //? if <1.21.2 {
    /*// Suppresses the 3D world name tag while the inventory draws the player directly.
    private static boolean drawing;
    *///?}

    private InventoryModels() {
    }

    //? if <1.21.2 {
    /*public static void startDrawing() {
        drawing = true;
    }

    public static void endDrawing() {
        drawing = false;
    }

    public static boolean isDrawing() {
        return drawing;
    }
    *///?}

    //? if >=1.21.2 {
    // Suppresses the 3D world tag on the inventory model; the GUI tag replaces it when enabled.
    public static void clearOwnNameTag(Entity entity, EntityRenderState state) {
        if (!ScaleMeConfig.modEnabled || ScaleMeConfig.showOwnNameTag == ScaleMeConfig.OwnNameTag.OFF) return;
        if (!EntityScales.isOwner(entity)) return;
        state.nameTag = null;
        //? if >=26.1 {
        state.scoreText = null;
        //?} else {
        /*if (state instanceof AvatarRenderState avatar) avatar.scoreText = null;
        *///?}
    }
    //?}

    //? if >=1.21 {
    // Room, in blocks, for hair and shoes: they reach past the entity's height when the model tilts toward the mouse.
    private static final float MARGIN = 0.15F;

    public static TagLayout layout(LivingEntity entity, int boxWidth, float baseSize) {
        if (!shouldDrawOwnNameTag(entity)) return null;
        float innerWidth = Math.max(1.0F, (boxWidth - 2) - 2.0F * SIDE_PADDING);
        return layoutTag(Minecraft.getInstance().font, (AbstractClientPlayer) entity, innerWidth, baseSize);
    }

    /**
     * {@code size} is vanilla's, in pixels per block, and {@code offsetY} how far below the middle it draws the model.
     */
    public static float size(LivingEntity entity, float size, int boxHeight, float offsetY, TagLayout layout) {
        float scale = EntityScales.modelScale(entity);
        if (scale == 1.0F && layout == null) return size;
        // Standing height, so sneaking or swimming doesn't change the limit.
        float height = entity.getDimensions(Pose.STANDING).height() / entity.getScale();
        if (layout == null) {
            return size * Math.min(scale, Math.max(1.0F, boxHeight / ((height + 2.0F * offsetY + MARGIN) * size)));
        }
        float available = Math.max(1.0F, boxHeight - reservedTop(layout) - BOTTOM_PADDING);
        return Math.min(size * scale, available / (height + MARGIN));
    }

    /**
     * Pushes the player model down inside the preview box so it uses the full height below the name tag.
     */
    public static float offsetY(float offsetY, float effectiveSize, TagLayout layout) {
        if (layout == null || effectiveSize <= 0.0F) return offsetY;
        return (reservedTop(layout) - BOTTOM_PADDING) / (2.0F * effectiveSize);
    }

    public static void drawOwnNameTag(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1,
                                      float effectiveSize, float offsetY, LivingEntity entity, TagLayout layout) {
        if (layout == null) return;
        float height = entity.getBbHeight() / entity.getScale();
        float heightSize = ScaleMeConfig.moveNameTagWithScale ? effectiveSize : layout.baseSize();
        float headTopY = (y0 + y1) / 2.0F + offsetY * effectiveSize - (height / 2.0F) * heightSize;
        drawTag(graphics, layout, x0 + 1, y0 + 1, x1 - 1, y1 - 1, headTopY);
    }

    private static float reservedTop(TagLayout layout) {
        return 1.0F + TOP_PADDING + layout.totalHeight() + HEAD_GAP;
    }
    //?} else {
    /*// 1.20.1 doesn't say how big the box is. This just fits the smallest one, in the creative inventory.
    private static final float LARGEST = 1.05F;

    public static TagLayout layout(LivingEntity entity, float baseSize) {
        if (!shouldDrawOwnNameTag(entity)) return null;
        int clipWidth = 2 * Math.round(baseSize * 0.8F);
        float innerWidth = Math.max(1.0F, clipWidth - 2.0F * SIDE_PADDING);
        return layoutTag(Minecraft.getInstance().font, (AbstractClientPlayer) entity, innerWidth, baseSize);
    }

    public static float size(LivingEntity entity, float size, TagLayout layout) {
        float scale = EntityScales.modelScale(entity);
        if (layout == null) return size * Math.min(scale, LARGEST);
        float topReserved = TOP_PADDING + layout.totalHeight() + HEAD_GAP;
        float available = Math.max(1.0F, size * 2.15F - topReserved);
        return Math.min(size * scale, available / 1.95F);
    }

    public static void drawOwnNameTag(GuiGraphicsExtractor graphics, int x, int y,
                                      float effectiveSize, LivingEntity entity, TagLayout layout) {
        if (layout == null) return;
        float baseSize = layout.baseSize();
        float heightSize = ScaleMeConfig.moveNameTagWithScale ? effectiveSize : baseSize;
        float headTopY = y - entity.getBbHeight() * heightSize;
        int halfWidth = Math.round(baseSize * 0.8F);
        int top = y - Math.round(baseSize * 2.15F);
        drawTag(graphics, layout, x - halfWidth, top, x + halfWidth, y + 3, headTopY);
    }
    *///?}

    private static boolean shouldDrawOwnNameTag(LivingEntity entity) {
        return ScaleMeConfig.modEnabled
                && ScaleMeConfig.showOwnNameTag.inInventory()
                && entity instanceof AbstractClientPlayer
                && EntityScales.isOwner(entity);
    }

    private static float desiredTextScale(AbstractClientPlayer player, float baseSize) {
        float tagScale = Math.clamp(NameTagScales.nameTagScale(player), MIN_TAG_SCALE, MAX_TAG_SCALE);
        return Math.max(MIN_TEXT_SCALE, baseSize * TAG_SCALE * tagScale);
    }

    public record TagLayout(float baseSize, float textScale, float totalHeight,
                            FormattedCharSequence[] lines, int[] widths) {
    }

    private static TagLayout layoutTag(Font font, AbstractClientPlayer player, float innerWidth, float baseSize) {
        Component name = player.getDisplayName();
        Component score = belowNameDisplay(player);
        float desiredScale = desiredTextScale(player, baseSize);

        int singleWidth = font.width(name);
        FormattedCharSequence nameFirst = null;
        FormattedCharSequence nameSecond = null;
        int w0 = singleWidth;
        int w1 = 0;
        int widest = singleWidth;
        if (singleWidth * desiredScale > innerWidth && hasSpace(name)) {
            int wrapWidth = Math.max(1, (int) Math.ceil(Math.max(innerWidth / desiredScale, singleWidth / 2.0F)));
            List<FormattedCharSequence> split = font.split(name, wrapWidth);
            if (split.size() == 2) {
                int sw0 = font.width(split.get(0));
                int sw1 = font.width(split.get(1));
                int splitWidest = Math.max(sw0, sw1);
                if (splitWidest < singleWidth) {
                    nameFirst = split.get(0);
                    nameSecond = split.get(1);
                    w0 = sw0;
                    w1 = sw1;
                    widest = splitWidest;
                }
            }
        }
        if (nameFirst == null) nameFirst = name.getVisualOrderText();

        int nameCount = nameSecond != null ? 2 : 1;
        int totalLines = nameCount + (score != null ? 1 : 0);
        FormattedCharSequence[] lines = new FormattedCharSequence[totalLines];
        int[] widths = new int[totalLines];
        lines[0] = nameFirst;
        widths[0] = w0;
        if (nameSecond != null) {
            lines[1] = nameSecond;
            widths[1] = w1;
        }
        if (score != null) {
            FormattedCharSequence scoreLine = score.getVisualOrderText();
            int scoreWidth = font.width(scoreLine);
            lines[nameCount] = scoreLine;
            widths[nameCount] = scoreWidth;
            widest = Math.max(widest, scoreWidth);
        }

        float textScale = widest * desiredScale > innerWidth ? innerWidth / widest : desiredScale;
        float totalHeight = ((totalLines - 1) * LINE_STEP + font.lineHeight + 1.0F) * textScale;
        return new TagLayout(baseSize, textScale, totalHeight, lines, widths);
    }

    private static boolean hasSpace(Component name) {
        // 26.4 renamed single-arg FormattedText.visit to visitUnbounded.
        //? if >=26.4 {
        return name.visitUnbounded(text -> text.indexOf(' ') >= 0 ? FormattedText.STOP_ITERATION : Optional.empty()).isPresent();
        //?} else
        //return name.visit(text -> text.indexOf(' ') >= 0 ? FormattedText.STOP_ITERATION : Optional.empty()).isPresent();
    }

    private static void drawTag(GuiGraphicsExtractor graphics, TagLayout layout,
                                int clipLeft, int clipTop, int clipRight, int clipBottom, float headTopY) {
        if (clipRight <= clipLeft || clipBottom <= clipTop) return;
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;

        float textScale = layout.textScale();
        float bottomY = Math.max(clipTop + TOP_PADDING + layout.totalHeight(), headTopY - HEAD_GAP);
        bottomY = Math.min(bottomY, clipBottom - 1.0F);
        float centerX = (clipLeft + clipRight) / 2.0F;

        float opacity = NameTagStyle.backgroundOpacity(mc.options.getBackgroundOpacity(0.25F));
        int bgAlpha = Math.clamp(Math.round(opacity * 255.0F), 0, 255);
        int bgColor = bgAlpha << 24;
        boolean shadow = NameTagStyle.shadow(-1);

        // Enable scissor before pushing the pose so the clip rectangle stays in screen coordinates.
        graphics.enableScissor(clipLeft, clipTop, clipRight, clipBottom);
        //? if >=1.21.10 {
        graphics.pose().pushMatrix();
        graphics.pose().translate(centerX, bottomY);
        graphics.pose().scale(textScale, textScale);
        //?} else {
        /*graphics.pose().pushPose();
        // Above the inventory entity (drawn around z = 50), behind carried items (232) and tooltips (400).
        graphics.pose().translate(centerX, bottomY, 100.0F);
        graphics.pose().scale(textScale, textScale, 1.0F);
        *///?}

        int y = -font.lineHeight;
        FormattedCharSequence[] lines = layout.lines();
        int[] widths = layout.widths();
        for (int i = lines.length - 1; i >= 0; i--) {
            drawLine(graphics, font, lines[i], widths[i], y, bgColor, shadow);
            y -= LINE_STEP;
        }

        //? if >=1.21.10 {
        graphics.pose().popMatrix();
        //?} else {
        /*graphics.pose().popPose();
        *///?}
        graphics.disableScissor();
    }

    private static void drawLine(GuiGraphicsExtractor graphics, Font font, FormattedCharSequence text, int width,
                                 int y, int bgColor, boolean shadow) {
        int left = -width / 2;
        if (bgColor != 0) {
            graphics.fill(left - 1, y - 1, left + width + 1, y + font.lineHeight, bgColor);
        }
        graphics.text(font, text, left, y, -1, shadow);
    }

    private static Component belowNameDisplay(AbstractClientPlayer player) {
        //? if >=1.21.10 {
        return player.belowNameDisplay();
        //?} elif >=1.21 {
        /*Scoreboard scoreboard = player.getScoreboard();
        Objective objective = scoreboard.getDisplayObjective(DisplaySlot.BELOW_NAME);
        if (objective == null) return null;
        ReadOnlyScoreInfo info = scoreboard.getPlayerScoreInfo(player, objective);
        Component formatted = ReadOnlyScoreInfo.safeFormatValue(info, objective.numberFormatOrDefault(StyledFormat.NO_STYLE));
        return Component.empty().append(formatted).append(CommonComponents.SPACE).append(objective.getDisplayName());
        *///?} else {
        /*Scoreboard scoreboard = player.getScoreboard();
        Objective objective = scoreboard.getDisplayObjective(Scoreboard.DISPLAY_SLOT_BELOW_NAME);
        if (objective == null) return null;
        Score score = scoreboard.getOrCreatePlayerScore(player.getScoreboardName(), objective);
        return Component.literal(Integer.toString(score.getScore())).append(CommonComponents.SPACE).append(objective.getDisplayName());
        *///?}
    }
}
