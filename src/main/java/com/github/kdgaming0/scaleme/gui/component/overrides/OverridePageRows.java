package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.widget.EditBoxWidget;
import com.github.kdgaming0.scaleme.config.OverrideCode;
import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ItemOverride;
import com.github.kdgaming0.scaleme.config.ItemOverride.Entry;
import com.github.kdgaming0.scaleme.config.ItemOverride.Type;
import com.github.kdgaming0.scaleme.config.ItemOverrides;
import com.github.kdgaming0.scaleme.gui.ScaleMeScreen;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.OverrideActions;
import com.github.kdgaming0.scaleme.gui.component.IconButton;
import com.github.kdgaming0.scaleme.gui.component.preview.HandPreview;
import com.github.kdgaming0.scaleme.gui.component.settings.PresetDropdownComponent;
import com.github.kdgaming0.scaleme.gui.component.settings.SectionHeaderComponent;
import com.github.kdgaming0.scaleme.gui.component.settings.SettingsList;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.util.ItemGroup;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

import static com.github.kdgaming0.scaleme.gui.component.overrides.Rows.add;
import static com.github.kdgaming0.scaleme.gui.component.overrides.Rows.button;
import static com.github.kdgaming0.scaleme.gui.component.overrides.Rows.text;

/**
 * The Overrides page while an override is open: the arrow back to the list, the override's name and on/off switch, the items it
 * applies to, and the actions that fill in its hand settings. The hand settings themselves follow as ordinary rows,
 * and a delete button ends the page.
 */
public final class OverridePageRows {
    private static final int SMALL_BUTTON = ScaleMeStyle.ROW_HEIGHT;
    private static final int REGEX_BUTTON_WIDTH = 24;
    private static final int ARROW_SIZE = 8;
    private static final int BROKEN_TEXT = 0xFFFF5555;

    private final SettingsList list;
    private final ScaleMeScreen screen;
    private final int rowWidth;
    private final ItemOverride override;
    private final boolean enabled;
    private final ScaleMeState state = ScaleMeState.session();

    public OverridePageRows(SettingsList list, ScaleMeScreen screen, int rowWidth, ItemOverride override, boolean enabled) {
        this.list = list;
        this.screen = screen;
        this.rowWidth = rowWidth;
        this.override = override;
        this.enabled = enabled;
    }

    /**
     * The rows above the override's hand settings.
     */
    public void addTop() {
        int gap = ScaleMeStyle.GAP;

        // Going back is a small arrow beside the name, so it reads as moving around the menu, not as a rival to Done.
        EmptyComponent nameRow = row();
        int nameX = SMALL_BUTTON + gap;
        int nameWidth = rowWidth - nameX - OverrideToggleWidget.WIDTH - gap;
        add(nameRow, new IconButton(0, 0, SMALL_BUTTON, SMALL_BUTTON, text("back"), ScaleMeStyle.ICON_ARROW, ARROW_SIZE, true,
                screen::showOverrideList), 0, true);
        EditBoxWidget name = editBox(nameWidth, text("name"), 48, override.name, value -> override.name = value);
        add(nameRow, name, nameX, enabled);
        add(nameRow, new OverrideToggleWidget(override, screen::refresh), nameX + nameWidth + gap, enabled);
        list.addComponent(nameRow);

        list.addComponent(new SectionHeaderComponent(rowWidth, text("applies_to"), enabled));
        if (override.entries.isEmpty()) list.addComponent(new NoteComponent(rowWidth, text("applies_to.empty")));
        for (Entry entry : override.entries) list.addComponent(entryRow(entry));
        addEntryButtons();
        if (state.groupPickerOpen) addGroupPicker();

        list.addComponent(new SectionHeaderComponent(rowWidth, text("settings"), enabled));
        list.addComponent(new PresetDropdownComponent(rowWidth, enabled, screen::refresh));
        EmptyComponent copyRow = row();
        add(copyRow, button(text("copy_main"), rowWidth, "copy_main.tooltip", () -> {
            override.settings = new HandSettings().loadFromConfig();
            screen.commit(PreviewTarget.BOTH_HANDS);
        }), 0, enabled);
        list.addComponent(copyRow);
    }

    /**
     * The row below the override's hand settings.
     */
    public void addBottom() {
        EmptyComponent row = row();
        int width = (rowWidth - ScaleMeStyle.GAP) / 2;
        add(row, Rows.copyOneButton(width, OverrideCode.Kind.ITEMS, override, screen::refresh), 0, enabled);
        add(row, button(text("delete"), rowWidth - width - ScaleMeStyle.GAP, "delete.tooltip", () -> {
            OverrideActions.delete(override);
            screen.showOverrideList();
        }), width + ScaleMeStyle.GAP, enabled);
        list.addComponent(row);
    }

    private EmptyComponent entryRow(Entry entry) {
        int gap = ScaleMeStyle.GAP;
        int removeX = rowWidth - SMALL_BUTTON;
        EmptyComponent row = row();
        if (entry.type == Type.NAME) {
            int regexX = removeX - gap - REGEX_BUTTON_WIDTH;
            EditBoxWidget box = editBox(regexX - gap, text("entry.name.box"), 256, entry.value, value -> {
            });
            box.setHint(text(entry.regex ? "entry.regex.hint" : "entry.name.hint"));
            showBroken(box, entry);
            box.setResponder(value -> {
                entry.value = value;
                ItemOverrides.changed();
                showBroken(box, entry);
            });
            add(row, box, 0, enabled);
            Component regexLabel = Component.literal(".*").withStyle(entry.regex ? ChatFormatting.YELLOW : ChatFormatting.WHITE);
            add(row, button(regexLabel, REGEX_BUTTON_WIDTH, entry.regex ? "regex.on.tooltip" : "regex.off.tooltip", () -> {
                entry.regex = !entry.regex;
                ItemOverrides.changed();
                screen.refresh();
            }), regexX, enabled);
        } else {
            EntryLabelComponent label = new EntryLabelComponent(removeX - gap, OverrideActions.icon(entry), OverrideActions.describe(entry));
            row.addComponent(label);
        }
        add(row, button(Component.literal("✕"), SMALL_BUTTON, "entry.remove", () -> {
            override.entries.remove(entry);
            ItemOverrides.changed();
            screen.refresh();
        }), removeX, enabled);
        return row;
    }

    private void addEntryButtons() {
        int gap = ScaleMeStyle.GAP;
        int width = (rowWidth - gap * 2) / 3;
        EmptyComponent row = row();
        add(row, button(text("add_held"), width, "add_held.tooltip", () -> {
            ItemStack item = HandPreview.shownItem();
            if (item.isEmpty()) return;
            notice(OverrideActions.addEntry(override, OverrideActions.entryFor(item)), item.getHoverName());
            screen.refresh();
        }), 0, enabled && !HandPreview.shownItem().isEmpty());
        add(row, button(text("add_group"), width, "add_group.tooltip", () -> {
            state.groupPickerOpen = !state.groupPickerOpen;
            screen.refresh();
        }), width + gap, enabled);
        add(row, button(text("add_name"), rowWidth - (width + gap) * 2, "add_name.tooltip", () -> {
            override.entries.add(new Entry(Type.NAME, ""));
            ItemOverrides.changed();
            screen.refresh();
        }), (width + gap) * 2, enabled);
        list.addComponent(row);
    }

    private void addGroupPicker() {
        GroupPickerComponent picker = new GroupPickerComponent(rowWidth);
        for (ItemGroup group : ItemGroup.values()) {
            if (!group.exists()) continue;
            Entry entry = new Entry(Type.GROUP, group.id());
            Component name = Component.translatable(group.translationKey());
            boolean added = OverrideActions.has(override, entry);
            ItemOverride owner = OverrideActions.ownerOf(entry, override);
            Component label = added ? Component.translatable(Rows.KEY + "group.added", name)
                    : owner != null ? Component.translatable(Rows.KEY + "group.used", name, OverrideActions.displayName(owner)) : name;
            picker.add(new ItemStack(group.icon()), label, added, enabled, () -> {
                notice(OverrideActions.addEntry(override, entry), name);
                screen.refresh();
            });
        }
        list.addComponent(picker);
    }

    // Says so in the preview when adding an entry took it away from another override.
    private void notice(@Nullable ItemOverride movedFrom, Component what) {
        state.notice = movedFrom == null ? null
                : Component.translatable(Rows.KEY + "moved", what, OverrideActions.displayName(movedFrom));
    }

    // A regex with a mistake in it turns red and says so.
    private static void showBroken(EditBoxWidget box, Entry entry) {
        box.setTextColor(entry.isBroken() ? BROKEN_TEXT : ScaleMeStyle.TEXT);
        box.setTooltip(Tooltip.create(text(entry.isBroken() ? "entry.regex.broken" : entry.regex ? "entry.regex.tooltip" : "entry.name.tooltip")));
    }

    private EmptyComponent row() {
        return Rows.row(rowWidth);
    }

    // Typing must not rebuild the menu, which would take the focus away from the box.
    private static EditBoxWidget editBox(int width, Component label, int maxLength, String value, Consumer<String> onChange) {
        EditBoxWidget box = new EditBoxWidget(Minecraft.getInstance().font, 0, 0, width, ScaleMeStyle.ROW_HEIGHT, label);
        box.setMaxLength(maxLength);
        box.setValue(value);
        box.setHint(label);
        box.setResponder(onChange);
        return box;
    }
}
//?}
