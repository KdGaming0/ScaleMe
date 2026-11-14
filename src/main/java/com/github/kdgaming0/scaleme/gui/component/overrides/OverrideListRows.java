package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.github.kdgaming0.scaleme.config.OverrideCode;
import com.github.kdgaming0.scaleme.config.ItemOverride;
import com.github.kdgaming0.scaleme.config.ItemOverrides;
import com.github.kdgaming0.scaleme.gui.ScaleMeScreen;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.OverrideActions;
import com.github.kdgaming0.scaleme.gui.component.settings.SettingsList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

import static com.github.kdgaming0.scaleme.gui.component.overrides.Rows.button;
import static com.github.kdgaming0.scaleme.gui.component.overrides.Rows.text;

/**
 * The Overrides page while no override is open: every override as a row, in list order, each with its on/off switch, move
 * arrows and delete button, and a button to add one.
 */
public final class OverrideListRows {
    private static final int ARROW_WIDTH = 20;

    private OverrideListRows() {
    }

    public static void add(SettingsList list, ScaleMeScreen screen, int rowWidth, boolean enabled) {
        int gap = ScaleMeStyle.GAP;
        Runnable changed = screen::refresh;
        List<ItemOverride> overrides = ItemOverrides.all();

        list.addComponent(new NoteComponent(rowWidth, text(overrides.isEmpty() ? "intro.empty" : "intro")));

        int deleteX = rowWidth - ARROW_WIDTH;
        int arrowsX = deleteX - (ARROW_WIDTH + gap) * 2;
        int toggleX = arrowsX - gap - OverrideToggleWidget.WIDTH;
        for (int i = 0; i < overrides.size(); i++) {
            ItemOverride override = overrides.get(i);
            EmptyComponent row = Rows.row(rowWidth);
            Rows.add(row, new OverrideRowButton(toggleX - gap, override, () -> screen.openOverride(override)), 0, enabled);
            Rows.add(row, new OverrideToggleWidget(override, changed), toggleX, enabled);
            Rows.add(row, button(Component.literal("▲"), ARROW_WIDTH, "move_up", () -> {
                OverrideActions.move(override, -1);
                changed.run();
            }), arrowsX, enabled && i > 0);
            Rows.add(row, button(Component.literal("▼"), ARROW_WIDTH, "move_down", () -> {
                OverrideActions.move(override, 1);
                changed.run();
            }), arrowsX + ARROW_WIDTH + gap, enabled && i < overrides.size() - 1);
            Rows.add(row, button(Component.literal("✕"), ARROW_WIDTH, "delete.tooltip", () -> {
                OverrideActions.delete(override);
                changed.run();
            }), deleteX, enabled);
            list.addComponent(row);
        }

        EmptyComponent row = Rows.row(rowWidth);
        ButtonWidget create = new ButtonWidget(0, 0, rowWidth, ScaleMeStyle.ROW_HEIGHT, text("new"),
                pressed -> screen.openOverride(OverrideActions.create(ItemStack.EMPTY)));
        create.setTooltip(Tooltip.create(text("new.tooltip")));
        Rows.add(row, create, 0, enabled);
        list.addComponent(row);
        Rows.addCodeRow(list, rowWidth, OverrideCode.Kind.ITEMS, changed, enabled);
    }
}
//?}
