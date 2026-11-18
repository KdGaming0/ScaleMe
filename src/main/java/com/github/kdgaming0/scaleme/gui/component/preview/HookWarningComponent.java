package com.github.kdgaming0.scaleme.gui.component.preview;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.AbstractComponent;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/**
 * A warning sign in a corner of the preview, explained by its tooltip. Shown when a hook the preview needs was turned
 * off because another mod changed its target.
 */
public class HookWarningComponent extends AbstractComponent {
    private static final Component SIGN = Component.literal("⚠");
    private static final Component TOOLTIP = Component.translatable("scaleme.screen.preview_hooks_off");

    public HookWarningComponent(int right, int y) {
        super(right - Minecraft.getInstance().font.width(SIGN), y, Minecraft.getInstance().font.width(SIGN),
                Minecraft.getInstance().font.lineHeight);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        graphics.nextStratum();
        Font font = Minecraft.getInstance().font;
        int x = getTotalX();
        int y = getTotalY();
        graphics.text(font, SIGN, x, y, ScaleMeStyle.WARNING, true);
        boolean hovered = mouseX >= x && mouseX < x + getWidth() && mouseY >= y && mouseY < y + getHeight();
        if (hovered) graphics.setTooltipForNextFrame(font, TOOLTIP, mouseX, mouseY);
    }
}
//?}
