package com.github.kdgaming0.scaleme.gui.component.preview;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.AbstractComponent;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public class HintComponent extends AbstractComponent {
    private static final int PADDING = 4;

    private final Supplier<@Nullable Component> hint;
    private @Nullable Component splitText;
    private int splitWidth;
    private List<FormattedCharSequence> lines = List.of();

    public HintComponent(int x, int y, int width, Supplier<@Nullable Component> hint) {
        super(x, y, width, Minecraft.getInstance().font.lineHeight + PADDING * 2);
        this.hint = hint;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        graphics.nextStratum();
        Component text = hint.get();
        if (text == null) return;

        Font font = Minecraft.getInstance().font;
        int wrapWidth = getWidth() - PADDING * 2;
        if (!text.equals(splitText) || wrapWidth != splitWidth) {
            lines = font.split(text, wrapWidth);
            splitText = text;
            splitWidth = wrapWidth;
        }
        int textWidth = 0;
        for (FormattedCharSequence line : lines) textWidth = Math.max(textWidth, font.width(line));
        int centerX = getTotalX() + getWidth() / 2;
        int x0 = centerX - textWidth / 2 - PADDING;
        int height = lines.size() * font.lineHeight + PADDING * 2;
        int width = textWidth + PADDING * 2;
        int edge = ScaleMeStyle.FRAME_EDGE;
        graphics.fill(x0 + edge, getTotalY() + edge, x0 + width - edge, getTotalY() + height - edge, ScaleMeStyle.TRAY_FILL);
        ScaleMeStyle.sprite(graphics, ScaleMeStyle.FRAME, x0, getTotalY(), width, height);
        int y = getTotalY() + PADDING;
        for (FormattedCharSequence line : lines) {
            graphics.centeredText(font, line, centerX, y, ScaleMeStyle.TEXT);
            y += font.lineHeight;
        }
    }
}
//?}
