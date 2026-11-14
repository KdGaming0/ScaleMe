package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.daqem.uilib.gui.widget.EditBoxWidget;
import com.github.kdgaming0.scaleme.config.OverrideCode;
import com.github.kdgaming0.scaleme.config.PlayerOverride;
import com.github.kdgaming0.scaleme.config.PlayerOverride.Entry;
import com.github.kdgaming0.scaleme.config.PlayerOverrides;
import com.github.kdgaming0.scaleme.gui.PlayerOverrideActions;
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
import net.minecraft.world.entity.player.Player;

import java.util.List;

import static com.github.kdgaming0.scaleme.gui.component.overrides.Rows.button;

/**
 * The Overrides page's Players view: the list of player overrides, or the open one's page.
 */
public final class PlayerOverrideRows {
    private static final String KEY = "scaleme.screen.player_override.";
    private static final int ARROW_WIDTH = 20;
    private static final int SMALL_BUTTON = ScaleMeStyle.ROW_HEIGHT;
    private static final int REGEX_BUTTON_WIDTH = 24;
    private static final int ARROW_SIZE = 8;
    private static final int BROKEN_TEXT = 0xFFFF5555;

    private PlayerOverrideRows() {
    }

    public static void addList(SettingsList list, ScaleMeScreen screen, int rowWidth) {
        int gap = ScaleMeStyle.GAP;
        Runnable changed = screen::refresh;
        List<PlayerOverride> overrides = PlayerOverrides.all();

        list.addComponent(new NoteComponent(rowWidth, text(overrides.isEmpty() ? "intro.empty" : "intro")));

        int deleteX = rowWidth - ARROW_WIDTH;
        int arrowsX = deleteX - (ARROW_WIDTH + gap) * 2;
        int toggleX = arrowsX - gap - OverrideToggleWidget.WIDTH;
        for (int i = 0; i < overrides.size(); i++) {
            PlayerOverride override = overrides.get(i);
            EmptyComponent row = Rows.row(rowWidth);
            add(row, new OverrideRowButton(toggleX - gap, PlayerOverrideActions.displayName(override), PlayerOverrideActions.summary(override),
                    override.entries, PlayerOverrideActions::icon, () -> override.enabled, () -> screen.openPlayerOverride(override)), 0);
            add(row, toggle(override, changed), toggleX);
            ButtonWidget up = button(Component.literal("▲"), ARROW_WIDTH, "move_up", () -> {
                PlayerOverrideActions.move(override, -1);
                changed.run();
            });
            up.active = i > 0;
            add(row, up, arrowsX);
            ButtonWidget down = button(Component.literal("▼"), ARROW_WIDTH, "move_down", () -> {
                PlayerOverrideActions.move(override, 1);
                changed.run();
            });
            down.active = i < overrides.size() - 1;
            add(row, down, arrowsX + ARROW_WIDTH + gap);
            add(row, button(Component.literal("✕"), ARROW_WIDTH, "delete.tooltip", () -> {
                PlayerOverrideActions.delete(override);
                changed.run();
            }), deleteX);
            list.addComponent(row);
        }

        EmptyComponent row = Rows.row(rowWidth);
        ButtonWidget create = new ButtonWidget(0, 0, rowWidth, ScaleMeStyle.ROW_HEIGHT, text("new"),
                pressed -> screen.openPlayerOverride(PlayerOverrideActions.create()));
        create.setTooltip(Tooltip.create(text("new.tooltip")));
        add(row, create, 0);
        list.addComponent(row);
        Rows.addCodeRow(list, rowWidth, OverrideCode.Kind.PLAYERS, changed, true);
    }

    public static void addPage(SettingsList list, ScaleMeScreen screen, int rowWidth, PlayerOverride override) {
        int gap = ScaleMeStyle.GAP;

        EmptyComponent nameRow = Rows.row(rowWidth);
        int nameX = SMALL_BUTTON + gap;
        int nameWidth = rowWidth - nameX - OverrideToggleWidget.WIDTH - gap;
        add(nameRow, new IconButton(0, 0, SMALL_BUTTON, SMALL_BUTTON, text("back"), ScaleMeStyle.ICON_ARROW, ARROW_SIZE, true,
                screen::showOverrideList), 0);
        EditBoxWidget name = editBox(nameWidth, text("name"), 48, override.name);
        name.setResponder(value -> override.name = value);
        add(nameRow, name, nameX);
        add(nameRow, toggle(override, screen::refresh), nameX + nameWidth + gap);
        list.addComponent(nameRow);

        list.addComponent(new SectionHeaderComponent(rowWidth, text("applies_to"), true));
        if (override.entries.isEmpty()) list.addComponent(new NoteComponent(rowWidth, text("applies_to.empty")));
        for (Entry entry : override.entries) list.addComponent(entryRow(screen, rowWidth, override, entry));
        addEntryButtons(list, screen, rowWidth, override);

        list.addComponent(new SectionHeaderComponent(rowWidth, text("size"), true));
        addSlider(list, screen, rowWidth, Setting.ofObject(override, "scale", KEY + "scale", 1.0F, PreviewTarget.PLAYER_OVERRIDE));
        addSlider(list, screen, rowWidth, Setting.ofObject(override, "nameTagScale", KEY + "name_tag_scale", 1.0F, PreviewTarget.PLAYER_OVERRIDE));
        addSlider(list, screen, rowWidth, Setting.ofObject(override, "heldItemScale", KEY + "held_item_scale", 1.0F, PreviewTarget.PLAYER_OVERRIDE));

        EmptyComponent visibilityRow = Rows.row(rowWidth);
        add(visibilityRow, Rows.visibilityButton(rowWidth, () -> override.visibility, value -> override.visibility = value, true, () -> {
            PlayerOverrides.changed();
            screen.refresh();
        }), 0);
        list.addComponent(visibilityRow);

        EmptyComponent deleteRow = Rows.row(rowWidth);
        int width = (rowWidth - gap) / 2;
        add(deleteRow, Rows.copyOneButton(width, OverrideCode.Kind.PLAYERS, override, screen::refresh), 0);
        add(deleteRow, button(text("delete"), rowWidth - width - gap, "delete.tooltip", () -> {
            PlayerOverrideActions.delete(override);
            screen.showOverrideList();
        }), width + gap);
        list.addComponent(deleteRow);
    }

    private static void addSlider(SettingsList list, ScaleMeScreen screen, int rowWidth, Setting setting) {
        int contentWidth = rowWidth - ResetWidget.WIDTH - ScaleMeStyle.GAP;
        EmptyComponent row = Rows.row(rowWidth);
        add(row, new SliderWidget(contentWidth, setting, null, screen::commit), 0);
        add(row, new ResetWidget(List.of(setting), true, screen::commit), contentWidth + ScaleMeStyle.GAP);
        list.addComponent(row);
    }

    private static EmptyComponent entryRow(ScaleMeScreen screen, int rowWidth, PlayerOverride override, Entry entry) {
        int gap = ScaleMeStyle.GAP;
        int removeX = rowWidth - SMALL_BUTTON;
        int regexX = removeX - gap - REGEX_BUTTON_WIDTH;
        EmptyComponent row = Rows.row(rowWidth);
        EditBoxWidget box = editBox(regexX - gap, text("entry.name.box"), 256, entry.value);
        box.setHint(text(entry.regex ? "entry.regex.hint" : "entry.name.hint"));
        showBroken(box, entry);
        box.setResponder(value -> {
            entry.value = value;
            PlayerOverrides.changed();
            showBroken(box, entry);
        });
        add(row, box, 0);
        Component regexLabel = Component.literal(".*").withStyle(entry.regex ? ChatFormatting.YELLOW : ChatFormatting.WHITE);
        add(row, button(regexLabel, REGEX_BUTTON_WIDTH, entry.regex ? "regex.on.tooltip" : "regex.off.tooltip", () -> {
            entry.regex = !entry.regex;
            PlayerOverrides.changed();
            screen.refresh();
        }), regexX);
        add(row, button(Component.literal("✕"), SMALL_BUTTON, "entry.remove", () -> {
            override.entries.remove(entry);
            PlayerOverrides.changed();
            screen.refresh();
        }), removeX);
        return row;
    }

    private static void addEntryButtons(SettingsList list, ScaleMeScreen screen, int rowWidth, PlayerOverride override) {
        int gap = ScaleMeStyle.GAP;
        int width = (rowWidth - gap) / 2;
        Player targeted = PlayerOverrideActions.targetedPlayer();
        EmptyComponent row = Rows.row(rowWidth);
        ButtonWidget lookedAt = new ButtonWidget(0, 0, width, ScaleMeStyle.ROW_HEIGHT, text("add_targeted"), pressed -> {
            Player player = PlayerOverrideActions.targetedPlayer();
            if (player == null) return;
            String name = PlayerOverrideActions.nameOf(player);
            ScaleMeState.session().notice = PlayerOverrideActions.addName(override, name) ? null
                    : Component.translatable(KEY + "add_targeted.already", name);
            screen.refresh();
        });
        lookedAt.setTooltip(Tooltip.create(targeted == null ? text("add_targeted.none")
                : Component.translatable(KEY + "add_targeted.tooltip", PlayerOverrideActions.nameOf(targeted))));
        lookedAt.active = targeted != null;
        add(row, lookedAt, 0);
        ButtonWidget addName = new ButtonWidget(0, 0, rowWidth - width - gap, ScaleMeStyle.ROW_HEIGHT, text("add_name"), pressed -> {
            override.entries.add(new Entry(""));
            PlayerOverrides.changed();
            screen.refresh();
        });
        addName.setTooltip(Tooltip.create(text("add_name.tooltip")));
        add(row, addName, width + gap);
        list.addComponent(row);
    }

    private static OverrideToggleWidget toggle(PlayerOverride override, Runnable onChange) {
        return new OverrideToggleWidget(() -> override.enabled, () -> {
            override.enabled = !override.enabled;
            PlayerOverrides.changed();
            onChange.run();
        });
    }

    private static void add(EmptyComponent row, AbstractWidget widget, int x) {
        widget.setX(x);
        widget.setY(0);
        // UI Lib's AbstractWidgetMixin makes every vanilla widget an IWidget at runtime.
        row.addWidget((IWidget) widget);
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
