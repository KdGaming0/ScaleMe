package com.github.kdgaming0.scaleme.gui.component.settings;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.AbstractComponent;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/**
 * A section title on a header strip across the row.
 */
public class SectionHeaderComponent extends AbstractComponent {
    public static final int HEIGHT = 14;
    private static final int TEXT_INSET = 4;

    private final Component title;
    private final boolean enabled;

    public SectionHeaderComponent(int width, Component title, boolean enabled) {
        super(0, 0, width, HEIGHT);
        this.title = title;
        this.enabled = enabled;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        Font font = Minecraft.getInstance().font;
        int x = getTotalX();
        int y = getTotalY();
        ScaleMeStyle.sprite(graphics, ScaleMeStyle.SECTION_HEADER, x, y, getWidth(), HEIGHT);
        // The strip's last row is its shadow, so the text is centred on the rows above it.
        int textY = y + (HEIGHT - 1 - font.lineHeight) / 2 + 1;
        graphics.text(font, title, x + TEXT_INSET, textY, enabled ? ScaleMeStyle.ACCENT : ScaleMeStyle.TEXT_DISABLED, true);
    }
}
//?}
