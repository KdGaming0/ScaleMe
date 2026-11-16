package com.github.kdgaming0.scaleme.gui.component.preview;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.AbstractComponent;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class PreviewFrameComponent extends AbstractComponent {
    public PreviewFrameComponent(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        graphics.nextStratum();
        ScaleMeStyle.sprite(graphics, ScaleMeStyle.FRAME, getTotalX(), getTotalY(), getWidth(), getHeight());
    }
}
//?}
