package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.override.HighlightColors;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.ScaleMeButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.function.Supplier;

/**
 * Square button showing the current highlight color; clicking cycles through preset colors.
 */
final class ColorSwatchButton extends ScaleMeButton {
    private static final int BORDER_COLOR = 0xFF202020;

    private final Supplier<String> color;
    private final Runnable onPress;

    ColorSwatchButton(Supplier<String> color, Component tooltip, Runnable onPress) {
        super(0, 0, ScaleMeStyle.ROW_HEIGHT, ScaleMeStyle.ROW_HEIGHT, Rows.text("highlight.color.swatch"));
        this.color = color;
        this.onPress = onPress;
        setTooltip(Tooltip.create(tooltip));
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        onPress.run();
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.nextStratum();
        extractDefaultSprite(graphics);
        int x0 = getX() + 4;
        int y0 = getY() + 4;
        int x1 = getX() + getWidth() - 4;
        int y1 = getY() + getHeight() - 4;
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, BORDER_COLOR);
        graphics.fill(x0, y0, x1, y1, HighlightColors.argb(color.get()));
    }
}
//?}
