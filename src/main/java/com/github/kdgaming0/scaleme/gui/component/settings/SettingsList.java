package com.github.kdgaming0.scaleme.gui.component.settings;

//? if >=1.21.10 {
import com.daqem.uilib.api.component.IComponent;
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.widget.ScrollContainerWidget;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jspecify.annotations.Nullable;

public class SettingsList extends ScrollContainerWidget {
    private static final int SCROLLBAR_WIDTH = 6;
    private static final int SCROLLBAR_GAP = 4;
    private static final int ROW_SPACING = 3;

    public SettingsList(int width, int height) {
        super(width, height, ROW_SPACING);
    }

    public int rowWidth() {
        return getWidth() - SCROLLBAR_WIDTH - SCROLLBAR_GAP;
    }

    // UI Lib before 20 starts the rows at the parent's top rather than the list's, pushing them up by the tab bar.
    //? if <26.1 {
    /*@Override
    public int uilib$getParentY() {
        return getY();
    }
    *///?}

    // UI Lib's loop, but rows scrolled out of view aren't drawn at all, instead of only being cut off by the scissor.
    // 26.4 moved mouse coordinates and partial ticks onto GuiGraphicsExtractor.
    @Override
    //? if >=26.4 {
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX(), mouseY = graphics.mouseY();
        float partialTick = graphics.partialTicks();
    //?} else {
    /*protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    *///?}
        graphics.enableScissor(getX(), getY(), getX() + width, getY() + height);
        int y = -(int) scrollAmount();
        for (IComponent row : getComponents()) {
            row.setY(y);
            if (y < height && y + row.getHeight() > 0) {
                // UI Lib's render names became extract names in 26.1.
                //? if >=26.1 {
                row.extractRenderStateBase(graphics, mouseX, mouseY, partialTick, width, height);
                //?} else
                //row.renderBase(graphics, mouseX, mouseY, partialTick, width, height);
            }
            y += row.getHeight() + ROW_SPACING;
        }
        graphics.disableScissor();
        //? if >=26.4 {
        extractScrollbar(graphics);
        //?} elif >=26.1 {
        /*extractScrollbar(graphics, mouseX, mouseY);
        *///?} else
        //renderScrollbar(graphics, mouseX, mouseY);
    }

    /**
     * What the setting under the mouse changes, or null when the mouse isn't on one.
     */
    public @Nullable PreviewTarget hoveredTarget(double mouseX, double mouseY) {
        if (!isMouseOver(mouseX, mouseY)) return null;
        // Only the row under the mouse, without collecting every row's widgets each frame.
        for (IComponent row : getComponents()) {
            int top = row.getTotalY();
            if (mouseY < top || mouseY >= top + row.getHeight()) continue;
            for (IWidget widget : row.getAllWidgets()) {
                if (widget instanceof SettingWidget setting && widget.isMouseOver(mouseX, mouseY))
                    return setting.target();
            }
            return null;
        }
        return null;
    }
}
//?}
