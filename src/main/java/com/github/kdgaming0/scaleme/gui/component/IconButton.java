package com.github.kdgaming0.scaleme.gui.component;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

/**
 * A vanilla button showing a square white icon instead of text. The label is kept for the tooltip and narration.
 */
public class IconButton extends ScaleMeButton {
    private final Identifier icon;
    private final int iconSize;
    private final boolean mirrored;
    private final Runnable onPress;

    /**
     * @param mirrored flips the icon left to right, see {@link ScaleMeStyle#icon}
     */
    public IconButton(int x, int y, int width, int height, Component label, Identifier icon, int iconSize,
                      boolean mirrored, Runnable onPress) {
        super(x, y, width, height, label);
        this.icon = icon;
        this.iconSize = iconSize;
        this.mirrored = mirrored;
        this.onPress = onPress;
        setTooltip(Tooltip.create(label));
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        onPress.run();
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.nextStratum();
        extractDefaultSprite(graphics);
        ScaleMeStyle.icon(graphics, icon, getX() + (getWidth() - iconSize) / 2, getY() + (getHeight() - iconSize) / 2,
                iconSize, iconSize, active ? ScaleMeStyle.TEXT : ScaleMeStyle.VANILLA_INACTIVE_TEXT, mirrored);
    }
}
//?}
