package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.component.AbstractComponent;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.ScaleMeButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

/**
 * The item groups an override can apply to, as a grid of icons in a tray under the + Group button. Styled like the
 * preset dropdown's tray: a dark surface in the gold active frame, with flat cells that light up under the mouse.
 */
public class GroupPickerComponent extends AbstractComponent {
    private static final int COLUMNS = 6;
    private static final int CELL_HEIGHT = 20;
    private static final int PADDING = ScaleMeStyle.FRAME_EDGE + 1;
    private static final int ICON_SIZE = 16;
    private static final int CHECK_SIZE = 8;

    private int cells;

    public GroupPickerComponent(int width) {
        super(0, 0, width, PADDING * 2);
    }

    /**
     * @param added the override already has the group, so the cell is checked and can't be clicked
     */
    public void add(ItemStack icon, Component label, boolean added, boolean enabled, Runnable onPress) {
        int cellWidth = (getWidth() - PADDING * 2) / COLUMNS;
        int column = cells % COLUMNS;
        int row = cells / COLUMNS;
        Cell cell = new Cell(PADDING + column * cellWidth, PADDING + row * CELL_HEIGHT, cellWidth, icon, label, added, onPress);
        cell.active = enabled && !added;
        addWidget((IWidget) cell);
        cells++;
        setHeight(PADDING * 2 + (row + 1) * CELL_HEIGHT);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        graphics.nextStratum();
        ScaleMeStyle.tray(graphics, getTotalX(), getTotalY(), getWidth(), getHeight());
    }

    private static class Cell extends ScaleMeButton {
        private final ItemStack icon;
        private final boolean added;
        private final Runnable onPress;

        Cell(int x, int y, int width, ItemStack icon, Component label, boolean added, Runnable onPress) {
            super(x, y, width, CELL_HEIGHT, label);
            this.icon = icon;
            this.added = added;
            this.onPress = onPress;
            setTooltip(Tooltip.create(label));
        }

        @Override
        public void onPress(@NonNull InputWithModifiers input) {
            onPress.run();
        }

        @Override
        protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            graphics.nextStratum();
            if (active && isHoveredOrFocused()) {
                graphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), ScaleMeStyle.TRAY_HOVER);
            }
            int iconX = getX() + (getWidth() - ICON_SIZE) / 2;
            int iconY = getY() + (getHeight() - ICON_SIZE) / 2;
            graphics.fakeItem(icon, iconX, iconY);
            if (added) {
                ScaleMeStyle.icon(graphics, ScaleMeStyle.ICON_CHECKMARK, iconX + ICON_SIZE - CHECK_SIZE + 2, iconY + ICON_SIZE - CHECK_SIZE + 1,
                        CHECK_SIZE, CHECK_SIZE, ScaleMeStyle.ACCENT, false);
            }
        }
    }
}
//?}
