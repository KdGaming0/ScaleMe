package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.AbstractComponent;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * A short explanation in the list, wrapped to the row width.
 */
public class NoteComponent extends AbstractComponent {
    private static final int INSET = 2;
    private static final int LINE_GAP = 1;

    private final List<FormattedCharSequence> lines;

    public NoteComponent(int width, Component text) {
        super(0, 0, width, 0);
        Font font = Minecraft.getInstance().font;
        lines = font.split(text, width - INSET * 2);
        setHeight(lines.size() * (font.lineHeight + LINE_GAP) + INSET);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        graphics.nextStratum();
        Font font = Minecraft.getInstance().font;
        int y = getTotalY() + INSET;
        for (FormattedCharSequence line : lines) {
            graphics.text(font, line, getTotalX() + INSET, y, ScaleMeStyle.SECONDARY_TEXT, true);
            y += font.lineHeight + LINE_GAP;
        }
    }
}
//?}
