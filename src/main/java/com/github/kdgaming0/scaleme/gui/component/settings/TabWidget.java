package com.github.kdgaming0.scaleme.gui.component.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.ScaleMeButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.input.InputWithModifiers;
// 26.4 replaced RenderPipelines.GUI_TEXTURED with GuiPipeline.TEXTURED.
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?}
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.function.BooleanSupplier;

public class TabWidget extends ScaleMeButton {
    private static final WidgetSprites SPRITES = new WidgetSprites(
            Identifier.withDefaultNamespace("widget/tab_selected"),
            Identifier.withDefaultNamespace("widget/tab"),
            Identifier.withDefaultNamespace("widget/tab_selected_highlighted"),
            Identifier.withDefaultNamespace("widget/tab_highlighted"));
    public static final int HEIGHT = 24;
    private static final int UNSELECTED_DROP = 3;

    private static final Identifier SEPARATOR = Identifier.withDefaultNamespace("textures/gui/inworld_header_separator.png");
    private static final int SEPARATOR_HEIGHT = 2;
    private static final int TEXT_ROOM = 6;
    private static final int DOT_SIZE = 3;
    private static final int DOT_GAP = 3;
    public static final int DOT_ROOM = DOT_SIZE + DOT_GAP;

    private final BooleanSupplier selected;
    private final boolean changed;
    private final Runnable onPress;

    /**
     * @param changed the tab holds settings changed since the menu opened, shown as a small dot after the title
     */
    public TabWidget(int x, int y, int width, Component label, boolean changed, BooleanSupplier selected, Runnable onPress) {
        super(x, y, width, HEIGHT, label);
        this.changed = changed;
        this.selected = selected;
        this.onPress = onPress;
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        if (!selected.getAsBoolean()) onPress.run();
    }

    @Override
    protected void drawContents(@NonNull GuiGraphicsExtractor graphics) {
        graphics.nextStratum();
        boolean selected = this.selected.getAsBoolean();
        boolean highlighted = isHovered() || isFocused();
        ScaleMeStyle.sprite(graphics, SPRITES.get(selected, highlighted), getX(), getY(), getWidth(), getHeight());
        var font = Minecraft.getInstance().font;
        int color = selected || highlighted ? ScaleMeStyle.TEXT : ScaleMeStyle.VANILLA_INACTIVE_TEXT;
        int textY = getY() + (getHeight() - font.lineHeight) / 2 + (selected ? 0 : UNSELECTED_DROP) - 1;
        int dotRoom = changed ? DOT_ROOM : 0;
        String label = ScaleMeStyle.fit(font, getMessage().getString(), getWidth() - TEXT_ROOM - dotRoom);
        int centerX = getX() + (getWidth() - dotRoom) / 2;
        graphics.centeredText(font, ScaleMeStyle.line(label), centerX, textY, color);
        if (changed) {
            int dotX = centerX + (font.width(label) + 1) / 2 + DOT_GAP;
            graphics.fill(dotX, textY + 2, dotX + DOT_SIZE, textY + 2 + DOT_SIZE, ScaleMeStyle.ACCENT);
        }
    }

    public static void separator(GuiGraphicsExtractor graphics, int x0, int x1, int tabsY) {
        if (x1 <= x0) return;
        //? if >=26.4 {
        graphics.blit(GuiPipeline.TEXTURED, SEPARATOR, x0, tabsY + HEIGHT - SEPARATOR_HEIGHT,
                0.0F, 0.0F, x1 - x0, SEPARATOR_HEIGHT, 32, SEPARATOR_HEIGHT);
        //?} else {
        /*graphics.blit(RenderPipelines.GUI_TEXTURED, SEPARATOR, x0, tabsY + HEIGHT - SEPARATOR_HEIGHT,
                0.0F, 0.0F, x1 - x0, SEPARATOR_HEIGHT, 32, SEPARATOR_HEIGHT);
        *///?}
    }
}
//?}
