package com.github.kdgaming0.scaleme.gui.component.share;

//? if >=1.21.10 {
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.component.text.TextComponent;
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.daqem.uilib.gui.widget.EditBoxWidget;
import com.github.kdgaming0.scaleme.config.PasteBackup;
import com.github.kdgaming0.scaleme.config.ShareCode;
import com.github.kdgaming0.scaleme.config.SharePart;
import com.github.kdgaming0.scaleme.preset.UserHandPreset;
import com.github.kdgaming0.scaleme.gui.ScaleMeScreen;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.ShareChoice;
import com.github.kdgaming0.scaleme.gui.component.IconButton;
import com.github.kdgaming0.scaleme.gui.component.overrides.NoteComponent;
import com.github.kdgaming0.scaleme.gui.component.settings.SectionHeaderComponent;
import com.github.kdgaming0.scaleme.gui.component.settings.SettingsList;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

/**
 * The Share page, shown in place of a tab's rows: Copy Code with a tick for each part, Paste Code, and Undo Last
 * Paste. After Paste Code it shows what the code holds, each part ticked and already applied, with Keep and Discard.
 */
public final class ShareRows {
    private static final String KEY = "scaleme.screen.share.";
    private static final int SMALL_BUTTON = ScaleMeStyle.ROW_HEIGHT;
    private static final int ARROW_SIZE = 8;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT);

    private final SettingsList list;
    private final ScaleMeScreen screen;
    private final int rowWidth;
    private final ShareChoice share = ScaleMeState.session().share;

    private ShareRows(SettingsList list, ScaleMeScreen screen, int rowWidth) {
        this.list = list;
        this.screen = screen;
        this.rowWidth = rowWidth;
    }

    public static void add(SettingsList list, ScaleMeScreen screen, int rowWidth) {
        ShareRows rows = new ShareRows(list, screen, rowWidth);
        ShareCode.Contents pasting = rows.share.pasting();
        if (pasting == null) rows.addCopy();
        else rows.addPaste(pasting);
    }

    private void addCopy() {
        addTitle(text("title"), screen::closeShare);
        addNotice();
        list.addComponent(new SectionHeaderComponent(rowWidth, text("copy_section"), true));
        EditBoxWidget name = new EditBoxWidget(Minecraft.getInstance().font, 0, 0, rowWidth, ScaleMeStyle.ROW_HEIGHT, text("name"));
        name.setMaxLength(UserHandPreset.MAX_NAME_LENGTH);
        name.setValue(share.draftName);
        name.setHint(text("name"));
        name.setTooltip(Tooltip.create(text("name.tooltip")));
        name.setResponder(value -> share.draftName = value);
        addRow(name, true);
        for (SharePart part : SharePart.values()) {
            int count = part.currentCount();
            boolean empty = count == 0 && !part.isTab();
            Component status = part.isTab() ? count == 0 ? text("status.default") : Component.translatable(KEY + "status.changed", count)
                    : empty ? text("status.none") : Component.literal(String.valueOf(count));
            addRow(new SharePartWidget(rowWidth, part, status, partText(part), share.chosen.contains(part) && !empty, () -> {
                share.toggle(part);
                screen.commit(PreviewTarget.NONE);
            }), !empty);
        }
        addRow(button(text("copy"), rowWidth, text("copy.tooltip"), () -> {
            share.copy();
            screen.commit(PreviewTarget.NONE);
        }), share.canCopy());

        list.addComponent(new SectionHeaderComponent(rowWidth, text("paste_section"), true));
        addRow(button(text("paste"), rowWidth, text("paste.tooltip"), () -> {
            share.paste();
            screen.commit(PreviewTarget.NONE);
        }), true);
        PasteBackup undoable = share.undoable();
        if (undoable != null) {
            String time = TIME.format(Instant.ofEpochMilli(undoable.time()).atZone(ZoneId.systemDefault()));
            addRow(button(Component.translatable(KEY + "undo", time), rowWidth,
                    Component.translatable(KEY + "undo.tooltip", SharePart.titles(undoable.parts())), () -> {
                        share.undo();
                        screen.commit(PreviewTarget.NONE);
                    }), true);
        }
    }

    private void addPaste(ShareCode.Contents pasting) {
        addTitle(text("paste_title"), () -> {
            share.keep();
            screen.commit(PreviewTarget.NONE);
        });
        list.addComponent(new NoteComponent(rowWidth, pasting.name().isEmpty() ? text("holds")
                : Component.translatable(KEY + "holds.named", pasting.name())));
        addNotice();
        for (SharePart part : pasting.parts()) {
            int count = pasting.count(part);
            Component status = part.isTab() ? count == 0 ? text("status.all_default") : Component.translatable(KEY + "status.sets", count)
                    : Component.translatable(KEY + "status.adds", count);
            Component tooltip = Component.translatable(KEY + "paste." + (part.isTab() && part != SharePart.HAND ? "tab" : part.id) + ".tooltip", count, part.title());
            addRow(new SharePartWidget(rowWidth, part, status, tooltip, share.pasteChosen.contains(part), () -> {
                share.togglePasted(part);
                screen.commit(PreviewTarget.NONE);
            }), true);
        }
        int gap = ScaleMeStyle.GAP;
        int width = (rowWidth - gap) / 2;
        EmptyComponent row = row();
        place(row, button(text("keep"), width, text("keep.tooltip"), () -> {
            share.keep();
            screen.commit(PreviewTarget.NONE);
        }), 0, !share.pasteChosen.isEmpty());
        place(row, button(text("discard"), rowWidth - width - gap, text("discard.tooltip"), () -> {
            share.discard();
            screen.commit(PreviewTarget.NONE);
        }), width + gap, true);
        list.addComponent(row);
    }

    private void addTitle(Component title, Runnable back) {
        EmptyComponent row = row();
        place(row, new IconButton(0, 0, SMALL_BUTTON, SMALL_BUTTON, text("back"), ScaleMeStyle.ICON_ARROW, ARROW_SIZE, true, back), 0, true);
        int textY = (ScaleMeStyle.ROW_HEIGHT - Minecraft.getInstance().font.lineHeight) / 2 + 1;
        row.addComponent(new TextComponent(SMALL_BUTTON + ScaleMeStyle.GAP * 2, textY, title, ScaleMeStyle.ACCENT));
        list.addComponent(row);
    }

    private void addNotice() {
        Component notice = ScaleMeState.session().notice;
        if (notice != null) list.addComponent(new NoteComponent(rowWidth, notice));
    }

    private static Component partText(SharePart part) {
        return Component.translatable(KEY + "part." + part.id + ".tooltip");
    }

    private void addRow(AbstractWidget widget, boolean active) {
        EmptyComponent row = row();
        place(row, widget, 0, active);
        list.addComponent(row);
    }

    private EmptyComponent row() {
        return new EmptyComponent(0, 0, rowWidth, ScaleMeStyle.ROW_HEIGHT);
    }

    private static ButtonWidget button(Component label, int width, Component tooltip, Runnable onPress) {
        ButtonWidget button = new ButtonWidget(0, 0, width, ScaleMeStyle.ROW_HEIGHT, label, pressed -> onPress.run());
        button.setTooltip(Tooltip.create(tooltip));
        return button;
    }

    private static void place(EmptyComponent row, AbstractWidget widget, int x, boolean active) {
        widget.setX(x);
        widget.setY(0);
        widget.active = active;
        // UI Lib's AbstractWidgetMixin makes every vanilla widget an IWidget at runtime.
        row.addWidget((IWidget) widget);
    }

    private static Component text(String key) {
        return Component.translatable(KEY + key);
    }
}
//?}
