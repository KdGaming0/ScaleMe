package com.github.kdgaming0.scaleme.gui.component.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.ScaleMeButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.function.BooleanSupplier;

/**
 * A tab drawn with vanilla's tab sprites, as on the world creation screen, so resource packs restyle it. The selected
 * tab has no bottom edge and opens into what is below it. Whether it is selected is read every frame.
 */
public class TabWidget extends ScaleMeButton {
    // Same order and sprites as vanilla's MenuTabButton: get(selected, hovered).
    private static final WidgetSprites SPRITES = new WidgetSprites(
            Identifier.withDefaultNamespace("widget/tab_selected"),
            Identifier.withDefaultNamespace("widget/tab"),
            Identifier.withDefaultNamespace("widget/tab_selected_highlighted"),
            Identifier.withDefaultNamespace("widget/tab_highlighted"));
    public static final int HEIGHT = 24;
    // Unselected tabs are drawn this much lower, under the transparent top of their sprite.
    private static final int UNSELECTED_DROP = 3;

    private static final int SEPARATOR_HEIGHT = 2;
    private static final int TEXT_ROOM = 6;

    private final BooleanSupplier selected;
    private final Runnable onPress;

    public TabWidget(int x, int y, int width, Component label, BooleanSupplier selected, Runnable onPress) {
        super(x, y, width, HEIGHT, label);
        this.selected = selected;
        this.onPress = onPress;
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        if (!selected.getAsBoolean()) onPress.run();
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        boolean selected = this.selected.getAsBoolean();
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITES.get(selected, isHoveredOrFocused()),
                getX(), getY(), getWidth(), getHeight());
        var font = Minecraft.getInstance().font;
        int color = selected || isHoveredOrFocused() ? ScaleMeStyle.TEXT : ScaleMeStyle.VANILLA_INACTIVE_TEXT;
        int textY = getY() + (getHeight() - font.lineHeight) / 2 + (selected ? 0 : UNSELECTED_DROP) - 1;
        String label = ScaleMeStyle.fit(font, getMessage().getString(), getWidth() - TEXT_ROOM);
        graphics.centeredText(font, label, getX() + getWidth() / 2, textY, color);
    }

    /**
     * Vanilla's separator along the bottom of a row of tabs, from x0 to x1 on screen. Like vanilla's tab bar, it is
     * drawn only beside the tabs: unselected tabs have the line in their sprite, and the selected tab is left open.
     *
     * @param tabsY the top of the tabs on screen
     */
    public static void separator(GuiGraphicsExtractor graphics, int x0, int x1, int tabsY) {
        if (x1 <= x0) return;
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.INWORLD_HEADER_SEPARATOR, x0, tabsY + HEIGHT - SEPARATOR_HEIGHT,
                0.0F, 0.0F, x1 - x0, SEPARATOR_HEIGHT, 32, SEPARATOR_HEIGHT);
    }
}
//?}
