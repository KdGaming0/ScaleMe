package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.component.text.TextComponent;
import com.daqem.uilib.gui.widget.EditBoxWidget;
import com.github.kdgaming0.scaleme.gui.component.RowParts;
import com.github.kdgaming0.scaleme.config.override.HighlightColors;
import com.github.kdgaming0.scaleme.config.override.OverrideEntry;
import com.github.kdgaming0.scaleme.config.override.OverrideList;
import com.github.kdgaming0.scaleme.config.override.OverrideVisibility;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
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
 * it applies to, and the copy and delete buttons.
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
    // False greys the rows out.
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

        addTitleRow();
        list.addComponent(new NoteComponent(rowWidth, kind.text("intro")));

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
    }

    // Going back is the same small arrow as on an override's own page, beside the list's name.
    private void addTitleRow() {
        EmptyComponent row = row();
        place(row, new IconButton(0, 0, SMALL_BUTTON, SMALL_BUTTON, kind.text("back_to_page"), ScaleMeStyle.ICON_ARROW, ARROW_SIZE, true,
                screen::closeList), 0, true);
        int textY = (ScaleMeStyle.ROW_HEIGHT - Minecraft.getInstance().font.lineHeight) / 2 + 1;
        row.addComponent(new TextComponent(SMALL_BUTTON + ScaleMeStyle.GAP * 2, textY, kind.text("title"), ScaleMeStyle.ACCENT));
        list.addComponent(row);
    }

    void addNameRow(T override) {
        int gap = ScaleMeStyle.GAP;
        int nameX = SMALL_BUTTON + gap;
        int nameWidth = rowWidth - nameX - OverrideToggleWidget.WIDTH - gap;
        EmptyComponent row = row();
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
            EditBoxWidget box = editBox(regexX - gap, kind.text("entry.name.box"), OverrideEntry.MAX_LENGTH, entry.value, entry::isBroken);
            box.setHint(kind.text(entry.regex ? "entry.regex.hint" : "entry.name.hint"));
            showTooltip(box, entry);
            box.setResponder(value -> {
                entry.value = value;
                kind.list().changed();
                showTooltip(box, entry);
            });
            place(row, box, 0, enabled);
            Component regexLabel = Component.literal(".*").withColor(entry.regex ? ScaleMeStyle.ACCENT : ScaleMeStyle.VALUE_OFF);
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

    void addHighlight(BooleanSupplier highlight, Consumer<Boolean> setHighlight,
                      Supplier<String> color, Consumer<String> setColor,
                      BooleanSupplier throughWalls, Consumer<Boolean> setThroughWalls,
                      boolean isPlayer) {
        boolean on = highlight.getAsBoolean();
        Component toggleLabel = Component.translatable(Rows.KEY + "highlight",
                (on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF).copy()
                        .withColor(on ? ScaleMeStyle.ACCENT : ScaleMeStyle.VALUE_OFF));
        EmptyComponent toggleRow = row();
        place(toggleRow, button(toggleLabel, rowWidth, isPlayer ? "highlight.players.tooltip" : "highlight.tooltip", () -> {
            setHighlight.accept(!highlight.getAsBoolean());
            kind.list().changed();
            screen.refresh();
        }), 0, true);
        list.addComponent(toggleRow);
        if (!on) return;

        int gap = ScaleMeStyle.GAP;
        EmptyComponent colorRow = row();
        place(colorRow, new ColorSwatchButton(color, Rows.text("highlight.color.swatch.tooltip"), () -> {
            setColor.accept(HighlightColors.nextPreset(color.get()));
            kind.list().changed();
            screen.refresh();
        }), 0, true);
        EditBoxWidget hex = hexBox(rowWidth - SMALL_BUTTON - gap, color.get());
        hex.setTooltip(Tooltip.create(Rows.text("highlight.color.tooltip")));
        hex.setResponder(value -> {
            if (HighlightColors.isValid(value)) {
                setColor.accept(HighlightColors.normalize(value));
                kind.list().changed();
            }
        });
        place(colorRow, hex, SMALL_BUTTON + gap, true);
        list.addComponent(colorRow);

        boolean walls = throughWalls.getAsBoolean();
        Component wallsLabel = Component.translatable(Rows.KEY + "highlight.through_walls",
                (walls ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF).copy()
                        .withColor(walls ? ScaleMeStyle.ACCENT : ScaleMeStyle.VALUE_OFF));
        EmptyComponent wallsRow = row();
        place(wallsRow, button(wallsLabel, rowWidth, "highlight.through_walls.tooltip", () -> {
            setThroughWalls.accept(!throughWalls.getAsBoolean());
            kind.list().changed();
            screen.refresh();
        }), 0, true);
        list.addComponent(wallsRow);
    }

    public void addBottom(T override) {
        int gap = ScaleMeStyle.GAP;
        int width = (rowWidth - gap) / 2;
        EmptyComponent row = row();
        place(row, button(Rows.text("code.copy_one"), width, "code.copy_one.tooltip", () -> {
            Rows.copy(kind.code, List.of(override));
            screen.refresh();
        }), 0, enabled);
        place(row, button(kind.text("delete"), rowWidth - width - gap, "delete.tooltip", () -> {
            kind.list().delete(override);
            screen.showOverrideList();
        }), width + gap, enabled);
        list.addComponent(row);
    }

    EmptyComponent row() {
        return RowParts.row(rowWidth);
    }

    void place(EmptyComponent row, AbstractWidget widget, int x, boolean active) {
        if (!active && !enabled) widget.setTooltip(Tooltip.create(Rows.text("custom_hand_off")));
        RowParts.place(row, widget, x, active);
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

    private static EditBoxWidget hexBox(int width, String value) {
        EditBoxWidget box = new EditBoxWidget(Minecraft.getInstance().font, 0, 0, width, ScaleMeStyle.ROW_HEIGHT,
                Rows.text("highlight.color")) {
            @Override
            public List<Component> validateInput(String input) {
                List<Component> errors = new ArrayList<>();
                if (!HighlightColors.isValid(input)) errors.add(Rows.text("highlight.color.invalid"));
                return errors;
            }
        };
        box.setMaxLength(7);
        box.setValue(value);
        box.setHint(Component.literal(HighlightColors.DEFAULT));
        return box;
    }
}
//?}
