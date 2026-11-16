package com.github.kdgaming0.scaleme.gui.component.preview;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.AbstractComponent;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * A row of controls centred over the preview, in a box of its own: the preview frame's 2px outline around the
 * panel's fill.
 */
public abstract class ToolbarComponent extends AbstractComponent {
    private static final int PADDING = 2;
    private static final int EDGE = ScaleMeStyle.FRAME_EDGE;
    protected static final int ROOM = (ScaleMeStyle.PADDING + EDGE + PADDING) * 2;

    private final int previewX;
    protected final int previewWidth;
    private final boolean hanging;

    protected ToolbarComponent(int previewX, int previewWidth, int top, boolean hanging) {
        super(previewX, top + PADDING + (hanging ? 0 : EDGE), previewWidth, ScaleMeStyle.ROW_HEIGHT);
        this.previewX = previewX;
        this.previewWidth = previewWidth;
        this.hanging = hanging;
    }

    protected void setRowWidth(int width) {
        setX(previewX + (previewWidth - width) / 2);
        setWidth(width);
    }

    public int bottom() {
        return getY() + getHeight() + PADDING + EDGE;
    }

    @Override
    public final void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        graphics.nextStratum();
        int x = getTotalX() - PADDING - EDGE;
        int y = getTotalY() - PADDING - (hanging ? 0 : EDGE);
        int right = getTotalX() + getWidth() + PADDING + EDGE;
        int bottom = getTotalY() + getHeight() + PADDING + EDGE;
        graphics.fill(x + EDGE, y + (hanging ? 0 : EDGE), right - EDGE, bottom - EDGE, ScaleMeStyle.PANEL_FILL);
        if (hanging) {
            graphics.enableScissor(x, y, right, bottom);
            ScaleMeStyle.sprite(graphics, ScaleMeStyle.FRAME, x, y - EDGE, right - x, bottom - y + EDGE);
            graphics.disableScissor();
        } else {
            ScaleMeStyle.sprite(graphics, ScaleMeStyle.FRAME, x, y, right - x, bottom - y);
        }
        extractRow(graphics);
    }

    /**
     * Draws what the row shows besides its widgets, which are drawn after it.
     */
    protected void extractRow(GuiGraphicsExtractor graphics) {
    }
}
//?}
