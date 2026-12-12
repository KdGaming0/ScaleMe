package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
// 26.4 replaced RenderPipelines.GUI_TEXTURED with GuiPipeline.TEXTURED.
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?}
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;

/**
 * Colours, sizes and sprites shared by the menu. Frames and panels are Scale Me's own sprites; buttons, sliders and
 * tabs keep vanilla's, so resource packs restyle them.
 */
public final class ScaleMeStyle {
    public static final int PANEL_BACKGROUND = 0xB0000000;
    /**
     * The fill colour of the panel sprite.
     */
    public static final int PANEL_FILL = 0xFF1C1C1C;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int TEXT_DISABLED = 0xFF8A8A8A;
    /**
     * Vanilla's text colour for inactive buttons and unselected tabs.
     */
    public static final int VANILLA_INACTIVE_TEXT = 0xFFA0A0A0;
    public static final int SECONDARY_TEXT = VANILLA_INACTIVE_TEXT;
    /**
     * Only for what differs from the default or is being edited right now, so a menu left at defaults shows almost none.
     */
    public static final int ACCENT = 0xFFF5C842;
    public static final int WARNING = 0xFFE8735A;
    /**
     * The fill colour of a dropdown's list.
     */
    public static final int TRAY_FILL = 0xFF161616;
    public static final int TRAY_HOVER = 0xFF282828;
    public static final int TRAY_DIVIDER = 0xFF434343;
    public static final int VALUE_OFF = 0xFF8A8A8A;
    public static final int GUIDE_LINE = 0x66FFFFFF;

    public static final int PADDING = 6;
    public static final int GAP = 3;
    public static final int ROW_HEIGHT = 20;
    public static final int MIN_PANEL_WIDTH = 190;
    public static final int MAX_PANEL_WIDTH = 250;
    /**
     * Space between the screen edge and the panel or preview frame.
     */
    public static final int MARGIN = 4;
    /**
     * How thick the panel sprite's edge is.
     */
    public static final int PANEL_EDGE = 3;
    /**
     * How thick the preview frame sprite's edge is.
     */
    public static final int FRAME_EDGE = 2;

    public static final Identifier PANEL = sprite("panel/panel");
    public static final Identifier FRAME = sprite("preview/frame");
    public static final Identifier FRAME_ACTIVE = sprite("preview/frame_active");
    public static final Identifier SLOT = sprite("slot/slot");
    public static final Identifier ICON_SWAP = sprite("icon/swap");
    public static final Identifier ICON_RESET = sprite("icon/reset");
    public static final Identifier ICON_ARROW = sprite("icon/arrow");
    public static final Identifier ICON_CHECKMARK = sprite("icon/checkmark");

    private ScaleMeStyle() {
    }

    private static Identifier sprite(String path) {
        return Identifier.fromNamespaceAndPath("scaleme", path);
    }

    public static int panelWidth(int screenWidth) {
        return Math.clamp(Math.round(screenWidth * 0.38F), MIN_PANEL_WIDTH, MAX_PANEL_WIDTH) + MARGIN * 2;
    }

    public static int textY(Font font, int y, int height) {
        return y + (height - font.lineHeight) / 2 + 1;
    }

    private static final int MAX_CACHED_TEXT = 1024;
    private static final Map<String, FitEntry> FITTED = new HashMap<>();
    private static final Map<String, FormattedCharSequence> LINES = new HashMap<>();
    private static Language linesLanguage;

    private record FitEntry(int width, String fitted) {
    }

    public static void clearTextCache() {
        FITTED.clear();
        LINES.clear();
    }

    public static String fit(Font font, String text, int width) {
        FitEntry entry = FITTED.get(text);
        if (entry != null && entry.width == width) return entry.fitted;
        if (FITTED.size() > MAX_CACHED_TEXT) FITTED.clear();
        String fitted = font.width(text) <= width ? text
                : font.plainSubstrByWidth(text, Math.max(0, width - font.width("..."))) + "...";
        FITTED.put(text, new FitEntry(width, fitted));
        return fitted;
    }

    /**
     * The text laid out for drawing, as {@code graphics.text} does with a string, kept for the next frame.
     */
    public static FormattedCharSequence line(String text) {
        Language language = Language.getInstance();
        if (language != linesLanguage || LINES.size() > MAX_CACHED_TEXT) {
            LINES.clear();
            linesLanguage = language;
        }
        FormattedCharSequence cached = LINES.get(text);
        if (cached != null) return cached;
        FormattedCharSequence built = language.getVisualOrder(FormattedText.of(text));
        LINES.put(text, built);
        return built;
    }

    public static void sprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        //? if >=26.4 {
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height);
        //?} else {
        /*graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
        *///?}
    }

    public static void tray(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        graphics.fill(x + FRAME_EDGE, y + FRAME_EDGE, x + width - FRAME_EDGE, y + height - FRAME_EDGE, TRAY_FILL);
        sprite(graphics, FRAME_ACTIVE, x, y, width, height);
    }

    public static void icon(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height,
                            int color, boolean mirrored) {
        icon(graphics, sprite, x, y, width, height, color, mirrored ? (float) Math.PI : 0.0F);
    }

    /**
     * @param rotation turns the icon around its centre, in radians, clockwise; for square icons with even sides
     */
    public static void icon(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height,
                            int color, float rotation) {
        iconLayer(graphics, sprite, x + 1, y + 1, width, height, ARGB.scaleRGB(color, 0.25F), rotation);
        iconLayer(graphics, sprite, x, y, width, height, color, rotation);
    }

    private static void iconLayer(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height,
                                  int color, float rotation) {
        if (rotation == 0.0F) {
            //? if >=26.4 {
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height, color);
            //?} else {
            /*graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, color);
            *///?}
            return;
        }
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + width / 2.0F, y + height / 2.0F);
        graphics.pose().rotate(rotation);
        //? if >=26.4 {
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, -width / 2, -height / 2, width, height, color);
        //?} else {
        /*graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, -width / 2, -height / 2, width, height, color);
        *///?}
        graphics.pose().popMatrix();
    }
}
//?}
