package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.EmptyComponent;
import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ItemOverride;
import com.github.kdgaming0.scaleme.config.ItemOverride.Entry;
import com.github.kdgaming0.scaleme.config.ItemOverride.Type;
import com.github.kdgaming0.scaleme.config.ItemOverrides;
import com.github.kdgaming0.scaleme.gui.OverrideActions;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.preview.HandPreview;
import com.github.kdgaming0.scaleme.gui.component.settings.PresetDropdownComponent;
import com.github.kdgaming0.scaleme.gui.component.settings.SectionHeaderComponent;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.util.ItemGroup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import static com.github.kdgaming0.scaleme.gui.component.overrides.Rows.button;
import static com.github.kdgaming0.scaleme.gui.component.overrides.Rows.text;

/**
 * What only an item override's page has: the buttons that add items, groups and names, and the actions that fill in
 * its hand settings. The hand settings themselves follow as ordinary rows.
 */
public final class OverridePageRows {
    private OverridePageRows() {
    }

    /**
     * The rows above the override's hand settings.
     */
    public static void addTop(OverrideRows<ItemOverride, Entry> rows, ItemOverride override) {
        rows.addNameRow(override);
        rows.addEntries(override);
        addEntryButtons(rows, override);
        if (ScaleMeState.session().groupPickerOpen) addGroupPicker(rows, override);

        rows.list.addComponent(new SectionHeaderComponent(rows.rowWidth, text("settings"), rows.enabled));
        rows.list.addComponent(new PresetDropdownComponent(rows.rowWidth, rows.enabled, rows.screen::refresh));
        EmptyComponent copyRow = rows.row();
        rows.place(copyRow, button(text("copy_main"), rows.rowWidth, "copy_main.tooltip", () -> {
            override.settings = new HandSettings().loadFromConfig();
            rows.screen.commit(PreviewTarget.BOTH_HANDS);
        }), 0, rows.enabled);
        rows.list.addComponent(copyRow);
    }

    private static void addEntryButtons(OverrideRows<ItemOverride, Entry> rows, ItemOverride override) {
        int gap = ScaleMeStyle.GAP;
        int width = (rows.rowWidth - gap * 2) / 3;
        EmptyComponent row = rows.row();
        rows.place(row, button(text("add_held"), width, "add_held.tooltip", () -> {
            ItemStack item = HandPreview.shownItem();
            if (item.isEmpty()) return;
            rows.notice(ItemOverrides.list().addEntry(override, OverrideActions.entryFor(item)), item.getHoverName());
            rows.screen.refresh();
        }), 0, rows.enabled && !HandPreview.shownItem().isEmpty());
        rows.place(row, button(text("add_group"), width, "add_group.tooltip", () -> {
            ScaleMeState.session().groupPickerOpen = !ScaleMeState.session().groupPickerOpen;
            rows.screen.refresh();
        }), width + gap, rows.enabled);
        rows.place(row, button(text("add_name"), rows.rowWidth - (width + gap) * 2, "add_name.tooltip", () -> {
            override.entries.add(new Entry(Type.NAME, ""));
            ItemOverrides.changed();
            rows.screen.refresh();
        }), (width + gap) * 2, rows.enabled);
        rows.list.addComponent(row);
    }

    private static void addGroupPicker(OverrideRows<ItemOverride, Entry> rows, ItemOverride override) {
        GroupPickerComponent picker = new GroupPickerComponent(rows.rowWidth);
        for (ItemGroup group : ItemGroup.values()) {
            if (!group.exists()) continue;
            rows.addPickerOption(picker, override, new Entry(Type.GROUP, group.id()), new ItemStack(group.icon()),
                    Component.translatable(group.translationKey()), "group");
        }
        rows.list.addComponent(picker);
    }
}
//?}
