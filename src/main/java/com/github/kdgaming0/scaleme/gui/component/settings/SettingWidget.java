package com.github.kdgaming0.scaleme.gui.component.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;

/**
 * A widget that edits one setting, so the preview can point at what is hovered.
 */
public interface SettingWidget {
    int TEXT_INSET = 6;
    int VALUE_GAP = 6;

    PreviewTarget target();

    /**
     * The label on the left and the value on the right, as every row in the list draws them.
     */
    static void drawLabelAndValue(GuiGraphicsExtractor graphics, AbstractWidget widget, String label, String value, int valueColor) {
        Font font = Minecraft.getInstance().font;
        int textY = ScaleMeStyle.textY(font, widget.getY(), widget.getHeight());
        int valueWidth = font.width(value);
        int valueX = widget.getX() + widget.getWidth() - TEXT_INSET - valueWidth;
        int labelWidth = valueX - VALUE_GAP - widget.getX() - TEXT_INSET;
        int labelColor = widget.active ? ScaleMeStyle.TEXT : ScaleMeStyle.TEXT_DISABLED;

        graphics.text(font, ScaleMeStyle.line(ScaleMeStyle.fit(font, label, labelWidth)), widget.getX() + TEXT_INSET, textY, labelColor, true);
        graphics.text(font, ScaleMeStyle.line(value), valueX, textY, widget.active ? valueColor : ScaleMeStyle.TEXT_DISABLED, true);
    }
}
//?}
