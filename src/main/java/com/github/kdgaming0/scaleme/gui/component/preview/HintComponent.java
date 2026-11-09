package com.github.kdgaming0.scaleme.gui.component.preview;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.AbstractComponent;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

public class HintComponent extends AbstractComponent {
    private static final int PADDING = 4;

    private final Supplier<@Nullable Component> hint;

    public HintComponent(int x, int y, int width, Supplier<@Nullable Component> hint) {
        super(x, y, width, Minecraft.getInstance().font.lineHeight + PADDING * 2);
        this.hint = hint;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        Component text = hint.get();
        if (text == null) return;

        Font font = Minecraft.getInstance().font;
        int textWidth = Math.min(font.width(text), getWidth() - PADDING * 2);
        int centerX = getTotalX() + getWidth() / 2;
        int x0 = centerX - textWidth / 2 - PADDING;
        graphics.fill(x0, getTotalY(), x0 + textWidth + PADDING * 2, getTotalY() + getHeight(), ScaleMeStyle.PANEL_BACKGROUND);
        graphics.centeredText(font, text, centerX, getTotalY() + PADDING, ScaleMeStyle.ACCENT);
    }
}
//?}
