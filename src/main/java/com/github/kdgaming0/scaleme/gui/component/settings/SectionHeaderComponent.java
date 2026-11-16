package com.github.kdgaming0.scaleme.gui.component.settings;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.AbstractComponent;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/**
 * A section title with a divider line under it.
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
        graphics.nextStratum();
        Font font = Minecraft.getInstance().font;
        int x = getTotalX();
        int y = getTotalY();
        int textY = y + (HEIGHT - 1 - font.lineHeight) / 2 + 1;
        graphics.text(font, title, x + TEXT_INSET, textY, enabled ? ScaleMeStyle.TEXT : ScaleMeStyle.TEXT_DISABLED, true);
        graphics.fill(x, y + HEIGHT - 1, x + getWidth(), y + HEIGHT, ScaleMeStyle.TRAY_DIVIDER);
    }
}
//?}
