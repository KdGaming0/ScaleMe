package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.daqem.uilib.gui.widget.EditBoxWidget;
import com.github.kdgaming0.scaleme.config.OverrideCode;
import com.github.kdgaming0.scaleme.config.MobOverride;
import com.github.kdgaming0.scaleme.config.MobOverride.Entry;
import com.github.kdgaming0.scaleme.config.MobOverride.Type;
import com.github.kdgaming0.scaleme.config.MobOverrides;
import com.github.kdgaming0.scaleme.gui.MobOverrideActions;
import com.github.kdgaming0.scaleme.gui.ScaleMeScreen;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.IconButton;
import com.github.kdgaming0.scaleme.gui.component.settings.ResetWidget;
import com.github.kdgaming0.scaleme.gui.component.settings.SectionHeaderComponent;
import com.github.kdgaming0.scaleme.gui.component.settings.SettingsList;
import com.github.kdgaming0.scaleme.gui.component.settings.SliderWidget;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.gui.settings.Setting;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;

import static com.github.kdgaming0.scaleme.gui.component.overrides.Rows.button;

/**
 * The Overrides page's Mobs view: the list of mob overrides, or the open one's page.
 */
public final class MobOverrideRows {
    private static final String KEY = "scaleme.screen.mob_override.";
    private static final int ARROW_WIDTH = 20;
    private static final int SMALL_BUTTON = ScaleMeStyle.ROW_HEIGHT;
    private static final int REGEX_BUTTON_WIDTH = 24;
    private static final int ARROW_SIZE = 8;
    private static final int BROKEN_TEXT = 0xFFFF5555;

    private MobOverrideRows() {
    }

    public static void addViewSwitch(SettingsList list, ScaleMeScreen screen, int rowWidth) {
        int gap = ScaleMeStyle.GAP;
        ScaleMeState.OverrideView[] views = ScaleMeState.OverrideView.values();
        int width = (rowWidth - gap * (views.length - 1)) / views.length;
        ScaleMeState.OverrideView shown = ScaleMeState.session().overrideView;
        EmptyComponent row = Rows.row(rowWidth);
        for (int i = 0; i < views.length; i++) {
            ScaleMeState.OverrideView view = views[i];
            int x = (width + gap) * i;
            int buttonWidth = i == views.length - 1 ? rowWidth - x : width;
            ButtonWidget button = new ButtonWidget(0, 0, buttonWidth, ScaleMeStyle.ROW_HEIGHT,
                    text("view." + view.name().toLowerCase(Locale.ROOT)), pressed -> screen.showOverrideView(view));
            add(row, button, x, true);
            // The view being shown can't be picked again.
            button.active = view != shown;
        }
        list.addComponent(row);
    }

    public static void addList(SettingsList list, ScaleMeScreen screen, int rowWidth) {
        int gap = ScaleMeStyle.GAP;
        Runnable changed = screen::refresh;
        List<MobOverride> overrides = MobOverrides.all();

        list.addComponent(new NoteComponent(rowWidth, text(overrides.isEmpty() ? "intro.empty" : "intro")));

        int deleteX = rowWidth - ARROW_WIDTH;
        int arrowsX = deleteX - (ARROW_WIDTH + gap) * 2;
        int toggleX = arrowsX - gap - OverrideToggleWidget.WIDTH;
        for (int i = 0; i < overrides.size(); i++) {
            MobOverride override = overrides.get(i);
            EmptyComponent row = Rows.row(rowWidth);
            add(row, new OverrideRowButton(toggleX - gap, MobOverrideActions.displayName(override), MobOverrideActions.summary(override),
                    override.entries, MobOverrideActions::icon, () -> override.enabled, () -> screen.openMobOverride(override)), 0, true);
            add(row, toggle(override, changed), toggleX, true);
            add(row, button(Component.literal("▲"), ARROW_WIDTH, "move_up", () -> {
                MobOverrideActions.move(override, -1);
                changed.run();
            }), arrowsX, i > 0);
            add(row, button(Component.literal("▼"), ARROW_WIDTH, "move_down", () -> {
                MobOverrideActions.move(override, 1);
                changed.run();
            }), arrowsX + ARROW_WIDTH + gap, i < overrides.size() - 1);
            add(row, button(Component.literal("✕"), ARROW_WIDTH, "delete.tooltip", () -> {
                MobOverrideActions.delete(override);
                changed.run();
            }), deleteX, true);
            list.addComponent(row);
        }

        EmptyComponent row = Rows.row(rowWidth);
        ButtonWidget create = new ButtonWidget(0, 0, rowWidth, ScaleMeStyle.ROW_HEIGHT, text("new"),
                pressed -> screen.openMobOverride(MobOverrideActions.create()));
        create.setTooltip(Tooltip.create(text("new.tooltip")));
        add(row, create, 0, true);
        list.addComponent(row);
        Rows.addCodeRow(list, rowWidth, OverrideCode.Kind.MOBS, changed, true);
    }

    public static void addPage(SettingsList list, ScaleMeScreen screen, int rowWidth, MobOverride override) {
        int gap = ScaleMeStyle.GAP;
        ScaleMeState state = ScaleMeState.session();

        EmptyComponent nameRow = Rows.row(rowWidth);
        int nameX = SMALL_BUTTON + gap;
        int nameWidth = rowWidth - nameX - OverrideToggleWidget.WIDTH - gap;
        add(nameRow, new IconButton(0, 0, SMALL_BUTTON, SMALL_BUTTON, text("back"), ScaleMeStyle.ICON_ARROW, ARROW_SIZE, true,
                screen::showOverrideList), 0, true);
        EditBoxWidget name = editBox(nameWidth, text("name"), 48, override.name);
        name.setResponder(value -> override.name = value);
        add(nameRow, name, nameX, true);
        add(nameRow, toggle(override, screen::refresh), nameX + nameWidth + gap, true);
        list.addComponent(nameRow);

        list.addComponent(new SectionHeaderComponent(rowWidth, text("applies_to"), true));
        if (override.entries.isEmpty()) list.addComponent(new NoteComponent(rowWidth, text("applies_to.empty")));
        for (Entry entry : override.entries) list.addComponent(entryRow(screen, rowWidth, override, entry));
        addEntryButtons(list, screen, rowWidth, override);
        if (state.groupPickerOpen) addTypePicker(list, screen, rowWidth, override);

        list.addComponent(new SectionHeaderComponent(rowWidth, text("size"), true));
        Setting scale = Setting.ofObject(override, "scale", KEY + "scale", 1.0F, PreviewTarget.MOB_OVERRIDE);
        int contentWidth = rowWidth - ResetWidget.WIDTH - gap;
        EmptyComponent scaleRow = Rows.row(rowWidth);
        add(scaleRow, new SliderWidget(contentWidth, scale, null, screen::commit), 0, true);
        add(scaleRow, new ResetWidget(List.of(scale), true, screen::commit), contentWidth + gap, true);
        list.addComponent(scaleRow);

        Setting heldItemScale = Setting.ofObject(override, "heldItemScale", KEY + "held_item_scale", 1.0F, PreviewTarget.MOB_OVERRIDE);
        EmptyComponent heldItemRow = Rows.row(rowWidth);
        add(heldItemRow, new SliderWidget(contentWidth, heldItemScale, null, screen::commit), 0, true);
        add(heldItemRow, new ResetWidget(List.of(heldItemScale), true, screen::commit), contentWidth + gap, true);
        list.addComponent(heldItemRow);

        EmptyComponent visibilityRow = Rows.row(rowWidth);
        add(visibilityRow, Rows.visibilityButton(rowWidth, () -> override.visibility, value -> override.visibility = value, false, () -> {
            MobOverrides.changed();
            screen.refresh();
        }), 0, true);
        list.addComponent(visibilityRow);

        EmptyComponent deleteRow = Rows.row(rowWidth);
        int width = (rowWidth - gap) / 2;
        add(deleteRow, Rows.copyOneButton(width, OverrideCode.Kind.MOBS, override, screen::refresh), 0, true);
        add(deleteRow, button(text("delete"), rowWidth - width - gap, "delete.tooltip", () -> {
            MobOverrideActions.delete(override);
            screen.showOverrideList();
        }), width + gap, true);
        list.addComponent(deleteRow);
    }

    private static EmptyComponent entryRow(ScaleMeScreen screen, int rowWidth, MobOverride override, Entry entry) {
        int gap = ScaleMeStyle.GAP;
        int removeX = rowWidth - SMALL_BUTTON;
        EmptyComponent row = Rows.row(rowWidth);
        if (entry.type == Type.NAME) {
            int regexX = removeX - gap - REGEX_BUTTON_WIDTH;
            EditBoxWidget box = editBox(regexX - gap, text("entry.name.box"), 256, entry.value);
            box.setHint(text(entry.regex ? "entry.regex.hint" : "entry.name.hint"));
            showBroken(box, entry);
            box.setResponder(value -> {
                entry.value = value;
                MobOverrides.changed();
                showBroken(box, entry);
            });
            add(row, box, 0, true);
            Component regexLabel = Component.literal(".*").withStyle(entry.regex ? ChatFormatting.YELLOW : ChatFormatting.WHITE);
            add(row, button(regexLabel, REGEX_BUTTON_WIDTH, entry.regex ? "regex.on.tooltip" : "regex.off.tooltip", () -> {
                entry.regex = !entry.regex;
                MobOverrides.changed();
                screen.refresh();
            }), regexX, true);
        } else {
            row.addComponent(new EntryLabelComponent(removeX - gap, MobOverrideActions.icon(entry), MobOverrideActions.describe(entry)));
        }
        add(row, button(Component.literal("✕"), SMALL_BUTTON, "entry.remove", () -> {
            override.entries.remove(entry);
            MobOverrides.changed();
            screen.refresh();
        }), removeX, true);
        return row;
    }

    private static void addEntryButtons(SettingsList list, ScaleMeScreen screen, int rowWidth, MobOverride override) {
        int gap = ScaleMeStyle.GAP;
        int width = (rowWidth - gap * 2) / 3;
        Entity targeted = MobOverrideActions.targetedEntity();
        EmptyComponent row = Rows.row(rowWidth);
        ButtonWidget lookedAt = mobButton(text("add_targeted"), width, targeted == null ? text("add_targeted.none")
                : Component.translatable(KEY + "add_targeted.tooltip", targeted.getType().getDescription()), () -> {
            Entity entity = MobOverrideActions.targetedEntity();
            if (entity == null) return;
            notice(MobOverrideActions.addEntry(override, MobOverrideActions.typeEntry(entity.getType())), entity.getType().getDescription());
            screen.refresh();
        });
        add(row, lookedAt, 0, targeted != null);
        if (targeted == null) lookedAt.setTooltip(Tooltip.create(text("add_targeted.none")));
        add(row, mobButton(text("add_type"), width, text("add_type.tooltip"), () -> {
            ScaleMeState.session().groupPickerOpen = !ScaleMeState.session().groupPickerOpen;
            screen.refresh();
        }), width + gap, true);
        add(row, mobButton(text("add_name"), rowWidth - (width + gap) * 2, text("add_name.tooltip"), () -> {
            override.entries.add(new Entry(Type.NAME, ""));
            MobOverrides.changed();
            screen.refresh();
        }), (width + gap) * 2, true);
        list.addComponent(row);
    }

    private static void addTypePicker(SettingsList list, ScaleMeScreen screen, int rowWidth, MobOverride override) {
        GroupPickerComponent picker = new GroupPickerComponent(rowWidth);
        for (EntityType<?> type : MobOverrideActions.pickableTypes()) {
            Entry entry = MobOverrideActions.typeEntry(type);
            Component name = type.getDescription();
            boolean added = MobOverrideActions.has(override, entry);
            MobOverride owner = MobOverrideActions.ownerOf(entry, override);
            Component label = added ? Component.translatable(KEY + "type.added", name)
                    : owner != null ? Component.translatable(KEY + "type.used", name, MobOverrideActions.displayName(owner)) : name;
            picker.add(MobOverrideActions.typeIcon(type), label, added, true, () -> {
                notice(MobOverrideActions.addEntry(override, entry), name);
                screen.refresh();
            });
        }
        list.addComponent(picker);
    }

    // Says so in the preview when adding a type took it away from another override.
    private static void notice(@Nullable MobOverride movedFrom, Component what) {
        ScaleMeState.session().notice = movedFrom == null ? null
                : Component.translatable(Rows.KEY + "moved", what, MobOverrideActions.displayName(movedFrom));
    }

    private static OverrideToggleWidget toggle(MobOverride override, Runnable onChange) {
        return new OverrideToggleWidget(() -> override.enabled, () -> {
            override.enabled = !override.enabled;
            MobOverrides.changed();
            onChange.run();
        });
    }

    private static void add(EmptyComponent row, AbstractWidget widget, int x, boolean active) {
        widget.setX(x);
        widget.setY(0);
        widget.active = active;
        row.addWidget((IWidget) widget);
    }

    private static ButtonWidget mobButton(Component label, int width, Component tooltip, Runnable onPress) {
        ButtonWidget button = new ButtonWidget(0, 0, width, ScaleMeStyle.ROW_HEIGHT, label, pressed -> onPress.run());
        button.setTooltip(Tooltip.create(tooltip));
        return button;
    }

    private static void showBroken(EditBoxWidget box, Entry entry) {
        box.setTextColor(entry.isBroken() ? BROKEN_TEXT : ScaleMeStyle.TEXT);
        box.setTooltip(Tooltip.create(entry.isBroken() ? Rows.text("entry.regex.broken")
                : text(entry.regex ? "entry.regex.tooltip" : "entry.name.tooltip")));
    }

    private static EditBoxWidget editBox(int width, Component label, int maxLength, String value) {
        EditBoxWidget box = new EditBoxWidget(Minecraft.getInstance().font, 0, 0, width, ScaleMeStyle.ROW_HEIGHT, label);
        box.setMaxLength(maxLength);
        box.setValue(value);
        box.setHint(label);
        return box;
    }

    private static Component text(String key) {
        return Component.translatable(KEY + key);
    }
}
//?}
