package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.daqem.uilib.gui.widget.EditBoxWidget;
import com.github.kdgaming0.scaleme.config.OverrideEntry;
import com.github.kdgaming0.scaleme.config.OverrideList;
import com.github.kdgaming0.scaleme.config.OverrideVisibility;
import com.github.kdgaming0.scaleme.gui.OverrideKind;
import com.github.kdgaming0.scaleme.gui.ScaleMeScreen;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.IconButton;
import com.github.kdgaming0.scaleme.gui.component.settings.ResetWidget;
import com.github.kdgaming0.scaleme.gui.component.settings.SectionHeaderComponent;
import com.github.kdgaming0.scaleme.gui.component.settings.SettingsList;
import com.github.kdgaming0.scaleme.gui.component.settings.SliderWidget;
import com.github.kdgaming0.scaleme.gui.settings.Setting;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static com.github.kdgaming0.scaleme.gui.component.overrides.Rows.button;

/**
 * The rows item, entity and player overrides share: the list of overrides, and on an override's own page its name, what
 * it applies to, and the copy and delete buttons. What only one kind has stays in that kind's class.
 */
public final class OverrideRows<T extends OverrideList.Listed<E>, E extends OverrideEntry> {
    private static final int ARROW_WIDTH = 20;
    private static final int SMALL_BUTTON = ScaleMeStyle.ROW_HEIGHT;
    private static final int REGEX_BUTTON_WIDTH = 24;
    private static final int ARROW_SIZE = 8;

    final SettingsList list;
    final ScaleMeScreen screen;
    final int rowWidth;
    final OverrideKind<T, E> kind;
    // False greys the rows out. Only item overrides are, while Custom Hand is off.
    final boolean enabled;

    public OverrideRows(SettingsList list, ScaleMeScreen screen, int rowWidth, OverrideKind<T, E> kind, boolean enabled) {
        this.list = list;
        this.screen = screen;
        this.rowWidth = rowWidth;
        this.kind = kind;
        this.enabled = enabled;
    }

    public void addList() {
        int gap = ScaleMeStyle.GAP;
        Runnable changed = screen::refresh;
        OverrideList<T, E> overrides = kind.list();
        List<T> all = overrides.all();

        addViewSwitch();
        list.addComponent(new NoteComponent(rowWidth, kind.text(all.isEmpty() ? "intro.empty" : "intro")));

        int deleteX = rowWidth - ARROW_WIDTH;
        int arrowsX = deleteX - (ARROW_WIDTH + gap) * 2;
        int toggleX = arrowsX - gap - OverrideToggleWidget.WIDTH;
        for (int i = 0; i < all.size(); i++) {
            T override = all.get(i);
            EmptyComponent row = row();
            place(row, new OverrideRowButton(toggleX - gap, kind.displayName(override), kind.summary(override), override.entries(),
                    kind::icon, override::enabled, () -> kind.open(screen, override)), 0, enabled);
            place(row, toggle(override, changed), toggleX, enabled);
            place(row, button(Component.literal("▲"), ARROW_WIDTH, "move_up", () -> {
                overrides.move(override, -1);
                changed.run();
            }), arrowsX, enabled && i > 0);
            place(row, button(Component.literal("▼"), ARROW_WIDTH, "move_down", () -> {
                overrides.move(override, 1);
                changed.run();
            }), arrowsX + ARROW_WIDTH + gap, enabled && i < all.size() - 1);
            place(row, button(Component.literal("✕"), ARROW_WIDTH, "delete.tooltip", () -> {
                overrides.delete(override);
                changed.run();
            }), deleteX, enabled);
            list.addComponent(row);
        }

        EmptyComponent createRow = row();
        place(createRow, button(kind.text("new"), rowWidth, kind.text("new.tooltip"), () -> kind.open(screen, kind.create())), 0, enabled);
        list.addComponent(createRow);

        int width = (rowWidth - gap) / 2;
        EmptyComponent codeRow = row();
        place(codeRow, button(Rows.text("code.copy_all"), width, "code.copy_all.tooltip", () -> {
            Rows.copy(kind.code, all, all.size());
            changed.run();
        }), 0, enabled && !all.isEmpty());
        place(codeRow, button(Rows.text("code.paste"), rowWidth - width - gap, "code.paste.tooltip", () -> {
            Rows.paste(kind.code);
            changed.run();
        }), width + gap, enabled);
        list.addComponent(codeRow);
    }

    private void addViewSwitch() {
        int gap = ScaleMeStyle.GAP;
        ScaleMeState.OverrideView[] views = ScaleMeState.OverrideView.values();
        int width = (rowWidth - gap * (views.length - 1)) / views.length;
        ScaleMeState.OverrideView shown = ScaleMeState.session().overrideView;
        EmptyComponent row = row();
        for (int i = 0; i < views.length; i++) {
            ScaleMeState.OverrideView view = views[i];
            int x = (width + gap) * i;
            ButtonWidget button = new ButtonWidget(0, 0, i == views.length - 1 ? rowWidth - x : width, ScaleMeStyle.ROW_HEIGHT,
                    OverrideKind.MOBS.text("view." + view.name().toLowerCase(Locale.ROOT)), pressed -> screen.showOverrideView(view));
            // The view being shown can't be picked again, whether or not its rows are greyed out.
            button.setX(x);
            button.active = view != shown;
            row.addWidget((IWidget) button);
        }
        list.addComponent(row);
    }

    void addNameRow(T override) {
        int gap = ScaleMeStyle.GAP;
        int nameX = SMALL_BUTTON + gap;
        int nameWidth = rowWidth - nameX - OverrideToggleWidget.WIDTH - gap;
        EmptyComponent row = row();
        // Going back is a small arrow beside the name, so it reads as moving around the menu, not as a rival to Done.
        place(row, new IconButton(0, 0, SMALL_BUTTON, SMALL_BUTTON, kind.text("back"), ScaleMeStyle.ICON_ARROW, ARROW_SIZE, true,
                screen::showOverrideList), 0, true);
        EditBoxWidget name = editBox(nameWidth, kind.text("name"), 48, override.name(), () -> false);
        name.setResponder(override::setName);
        place(row, name, nameX, enabled);
        place(row, toggle(override, screen::refresh), nameX + nameWidth + gap, enabled);
        list.addComponent(row);
    }

    void addEntries(T override) {
        list.addComponent(new SectionHeaderComponent(rowWidth, kind.text("applies_to"), enabled));
        if (override.entries().isEmpty()) list.addComponent(new NoteComponent(rowWidth, kind.text("applies_to.empty")));
        for (E entry : override.entries()) list.addComponent(entryRow(override, entry));
    }

    private EmptyComponent entryRow(T override, E entry) {
        int gap = ScaleMeStyle.GAP;
        int removeX = rowWidth - SMALL_BUTTON;
        EmptyComponent row = row();
        if (entry.isName()) {
            int regexX = removeX - gap - REGEX_BUTTON_WIDTH;
            EditBoxWidget box = editBox(regexX - gap, kind.text("entry.name.box"), 256, entry.value, entry::isBroken);
            box.setHint(kind.text(entry.regex ? "entry.regex.hint" : "entry.name.hint"));
            showTooltip(box, entry);
            // Typing must not rebuild the menu, which would take the focus away from the box.
            box.setResponder(value -> {
                entry.value = value;
                kind.list().changed();
                showTooltip(box, entry);
            });
            place(row, box, 0, enabled);
            Component regexLabel = Component.literal(".*").withStyle(entry.regex ? ChatFormatting.YELLOW : ChatFormatting.WHITE);
            place(row, button(regexLabel, REGEX_BUTTON_WIDTH, entry.regex ? "regex.on.tooltip" : "regex.off.tooltip", () -> {
                entry.regex = !entry.regex;
                kind.list().changed();
                screen.refresh();
            }), regexX, enabled);
        } else {
            row.addComponent(new EntryLabelComponent(removeX - gap, kind.icon(entry), kind.describe(entry)));
        }
        place(row, button(Component.literal("✕"), SMALL_BUTTON, "entry.remove", () -> {
            override.entries().remove(entry);
            kind.list().changed();
            screen.refresh();
        }), removeX, enabled);
        return row;
    }

    // word is the lang key part naming what is picked: "group" or "type".
    void addPickerOption(GroupPickerComponent picker, T override, E entry, ItemStack icon, Component name, String word) {
        boolean added = kind.list().has(override, entry);
        T owner = kind.list().ownerOf(entry, override);
        Component label = added ? Component.translatable(kind.key + word + ".added", name)
                : owner != null ? Component.translatable(kind.key + word + ".used", name, kind.displayName(owner)) : name;
        picker.add(icon, label, added, enabled, () -> {
            notice(kind.list().addEntry(override, entry), name);
            screen.refresh();
        });
    }

    // Says so in the preview when adding an entry took it away from another override.
    void notice(@Nullable T movedFrom, Component what) {
        ScaleMeState.session().notice = movedFrom == null ? null
                : Component.translatable(Rows.KEY + "moved", what, kind.displayName(movedFrom));
    }

    void addSlider(Setting setting) {
        int contentWidth = rowWidth - ResetWidget.WIDTH - ScaleMeStyle.GAP;
        EmptyComponent row = row();
        place(row, new SliderWidget(contentWidth, setting, null, screen::commit), 0, true);
        place(row, new ResetWidget(List.of(setting), true, screen::commit), contentWidth + ScaleMeStyle.GAP, true);
        list.addComponent(row);
    }

    // Always Show only means something for players.
    void addVisibility(Supplier<OverrideVisibility> value, Consumer<OverrideVisibility> set, boolean alwaysShow) {
        Component label = Component.translatable(Rows.KEY + "visibility",
                Rows.text("visibility." + value.get().name().toLowerCase(Locale.ROOT)));
        EmptyComponent row = row();
        place(row, button(label, rowWidth, alwaysShow ? "visibility.players.tooltip" : "visibility.tooltip", () -> {
            set.accept(switch (value.get()) {
                case DEFAULT -> OverrideVisibility.HIDE;
                case HIDE -> alwaysShow ? OverrideVisibility.ALWAYS_SHOW : OverrideVisibility.DEFAULT;
                case ALWAYS_SHOW -> OverrideVisibility.DEFAULT;
            });
            kind.list().changed();
            screen.refresh();
        }), 0, true);
        list.addComponent(row);
    }

    public void addBottom(T override) {
        int gap = ScaleMeStyle.GAP;
        int width = (rowWidth - gap) / 2;
        EmptyComponent row = row();
        place(row, button(Rows.text("code.copy_one"), width, "code.copy_one.tooltip", () -> {
            Rows.copy(kind.code, List.of(override), 1);
            screen.refresh();
        }), 0, enabled);
        place(row, button(kind.text("delete"), rowWidth - width - gap, "delete.tooltip", () -> {
            kind.list().delete(override);
            screen.showOverrideList();
        }), width + gap, enabled);
        list.addComponent(row);
    }

    EmptyComponent row() {
        return new EmptyComponent(0, 0, rowWidth, ScaleMeStyle.ROW_HEIGHT);
    }

    void place(EmptyComponent row, AbstractWidget widget, int x, boolean active) {
        widget.setX(x);
        widget.setY(0);
        widget.active = active;
        if (!active && !enabled) widget.setTooltip(Tooltip.create(Rows.text("custom_hand_off")));
        // UI Lib's AbstractWidgetMixin makes every vanilla widget an IWidget at runtime.
        row.addWidget((IWidget) widget);
    }

    private OverrideToggleWidget toggle(T override, Runnable onChange) {
        return new OverrideToggleWidget(override::enabled, () -> {
            override.setEnabled(!override.enabled());
            kind.list().changed();
            onChange.run();
        });
    }

    private void showTooltip(EditBoxWidget box, E entry) {
        box.setTooltip(entry.isBroken() ? null : Tooltip.create(kind.text(entry.regex ? "entry.regex.tooltip" : "entry.name.tooltip")));
    }

    private static EditBoxWidget editBox(int width, Component label, int maxLength, String value, BooleanSupplier broken) {
        EditBoxWidget box = new EditBoxWidget(Minecraft.getInstance().font, 0, 0, width, ScaleMeStyle.ROW_HEIGHT, label) {
            @Override
            public List<Component> validateInput(String input) {
                List<Component> errors = new ArrayList<>();
                if (broken.getAsBoolean()) errors.add(Rows.text("entry.regex.broken"));
                return errors;
            }
        };
        box.setMaxLength(maxLength);
        box.setValue(value);
        box.setHint(label);
        return box;
    }
}
//?}
