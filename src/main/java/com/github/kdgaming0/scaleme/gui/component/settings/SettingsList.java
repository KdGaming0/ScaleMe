package com.github.kdgaming0.scaleme.gui.component.settings;

//? if >=1.21.10 {
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.widget.ScrollContainerWidget;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.input.MouseButtonEvent;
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

    // Rows scrolled out of view are only hidden by the scissor, so their widgets would still take clicks outside the list.
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return isMouseOver(event.x(), event.y()) && super.mouseClicked(event, doubleClick);
    }

    /**
     * What the setting under the mouse changes, or null when the mouse isn't on one.
     */
    public @Nullable PreviewTarget hoveredTarget(double mouseX, double mouseY) {
        if (!isMouseOver(mouseX, mouseY)) return null;
        for (IWidget widget : getWidgets()) {
            if (widget instanceof SettingWidget setting && widget.isMouseOver(mouseX, mouseY)) {
                return setting.target();
            }
        }
        return null;
    }
}
//?}
