package com.github.kdgaming0.scaleme.gui.component.settings;

//? if >=1.21.10 {
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.component.AbstractComponent;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.daqem.uilib.gui.widget.EditBoxWidget;
import com.github.kdgaming0.scaleme.gui.PresetChoice;
import com.github.kdgaming0.scaleme.gui.PresetChoice.Action;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.ScaleMeButton;
import com.github.kdgaming0.scaleme.config.UserHandPreset;
import com.github.kdgaming0.scaleme.config.UserHandPresets;
import com.github.kdgaming0.scaleme.util.HandPreset;
import com.github.kdgaming0.scaleme.util.HandPresets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

/**
 * "Preset": a field showing the ready-made hand settings that were loaded, which opens a list of them in a tray hanging
 * from it. Clicking one loads it into the settings being edited straight away, and the list stays open so several
 * can be tried. The first line, Your Settings, is what was there before the first preset was loaded, and clicking it
 * puts that back. The player's own presets follow the ready-made ones, each with a ✕ that deletes it. Under the field,
 * {@link #addActions} adds the row that saves and shares presets.
 * <p>
 * Vanilla has no dropdown. The field is drawn like a slider's dark track rather than a button, so it and the tray are
 * one surface, and while open the menu's gold active frame runs around both.
 */
public class PresetDropdownComponent extends AbstractComponent {
    private static final String KEY = "scaleme.screen.preset";
    private static final Identifier FIELD = Identifier.withDefaultNamespace("widget/slider");
    private static final Identifier FIELD_HOVERED = Identifier.withDefaultNamespace("widget/slider_highlighted");
    private static final int OPTION_HEIGHT = 16;
    private static final int DIVIDER_ROOM = 5;
    private static final int TRAY_PADDING = ScaleMeStyle.FRAME_EDGE + 1;
    private static final int ICON_SIZE = 8;
    private static final int BUTTON_PADDING = 16;
    private static final float QUARTER_TURN = (float) (Math.PI / 2);

    private final boolean open;
    // From the component's top; the lines between Your Settings, the ready-made presets and the player's own.
    private final List<Integer> dividers = new ArrayList<>();

    /**
     * @param rebuild redraws the menu without treating the change as the player's own edit
     */
    @SuppressWarnings("DataFlowIssue")
    public PresetDropdownComponent(int width, boolean enabled, Runnable rebuild) {
        super(0, 0, width, ScaleMeStyle.ROW_HEIGHT);
        PresetChoice presets = ScaleMeState.session().presets;
        open = presets.open && enabled;
        // The menu rebuilds after every change, so the match is found once here rather than every frame.
        HandPreset matching = presets.matching();

        Header header = new Header(width, open, matching, this::getHeight, () -> {
            presets.open = !presets.open;
            rebuild.run();
        });
        header.active = enabled;
        addWidget((IWidget) header);
        if (!open) return;

        int y = ScaleMeStyle.ROW_HEIGHT + 1;
        addOption(y, Component.translatable(KEY + ".yours"), Component.translatable(KEY + ".yours.tooltip"),
                presets.loaded() == null, () -> {
                    presets.restoreOwn();
                    rebuild.run();
                });
        y = divider(y + OPTION_HEIGHT);
        for (HandPresets preset : HandPresets.values()) {
            addOption(y, preset.label(), preset.tooltip(), matching == preset, () -> {
                presets.load(preset);
                rebuild.run();
            });
            y += OPTION_HEIGHT;
        }
        List<UserHandPreset> own = UserHandPresets.all();
        if (!own.isEmpty()) y = divider(y);
        int optionWidth = getWidth() - TRAY_PADDING * 2;
        for (UserHandPreset preset : own) {
            addWidget((IWidget) new Option(TRAY_PADDING, y, optionWidth - OPTION_HEIGHT, preset.label(), preset.tooltip(),
                    matching == preset, () -> {
                presets.load(preset);
                rebuild.run();
            }));
            Option delete = new Option(TRAY_PADDING + optionWidth - OPTION_HEIGHT, y, OPTION_HEIGHT, Component.literal("✕"),
                    Component.translatable(KEY + ".delete.tooltip", preset.name), false, () -> {
                presets.delete(preset);
                rebuild.run();
            });
            addWidget((IWidget) delete);
            y += OPTION_HEIGHT;
        }
        setHeight(y + TRAY_PADDING);
    }

    public static void addActions(SettingsList list, int rowWidth, boolean enabled, Runnable rebuild) {
        PresetChoice presets = ScaleMeState.session().presets;
        int gap = ScaleMeStyle.GAP;
        int cancelX = rowWidth - ScaleMeStyle.ROW_HEIGHT;
        Action action = enabled ? presets.action : Action.NONE;
        boolean captioned = (action == Action.SAVE || action == Action.EXPORT) && presets.actionHint() != null;
        presets.captionBuilt(captioned);
        int rowY = captioned ? SettingsPanelComponent.GROUP_CAPTION_HEIGHT : 0;
        EmptyComponent row = new EmptyComponent(0, 0, rowWidth, rowY + ScaleMeStyle.ROW_HEIGHT);
        switch (action) {
            case NONE -> {
                int width = (rowWidth - gap) / 2;
                place(row, actionButton(Component.translatable(KEY + ".save_as"), width, "save_as.tooltip",
                        () -> start(presets, Action.SAVE, rebuild)), 0, enabled);
                place(row, actionButton(Component.translatable(KEY + ".share"), rowWidth - width - gap, "share.tooltip",
                        () -> start(presets, Action.SHARE, rebuild)), width + gap, enabled);
            }
            case SHARE -> {
                int width = (cancelX - gap * 2) / 2;
                place(row, actionButton(Component.translatable(KEY + ".export"), width, "export.tooltip",
                        () -> start(presets, Action.EXPORT, rebuild)), 0, true);
                place(row, actionButton(Component.translatable(KEY + ".import"), cancelX - gap * 2 - width, "import.tooltip", () -> {
                    presets.importCode();
                    rebuild.run();
                }), width + gap, true);
            }
            case SAVE, EXPORT -> {
                boolean saving = action == Action.SAVE;
                Font font = Minecraft.getInstance().font;
                // Wide enough for the longest label it can show.
                int confirmWidth = BUTTON_PADDING + (saving
                        ? Math.max(font.width(Component.translatable(KEY + ".save")), font.width(Component.translatable(KEY + ".replace")))
                        : font.width(Component.translatable(KEY + ".copy")));
                int confirmX = cancelX - gap - confirmWidth;
                EditBoxWidget name = new EditBoxWidget(Minecraft.getInstance().font, 0, 0, confirmX - gap, ScaleMeStyle.ROW_HEIGHT,
                        Component.translatable(KEY + ".name"));
                name.setMaxLength(UserHandPreset.MAX_NAME_LENGTH);
                name.setValue(presets.draftName);
                int cursor = presets.takeCursor();
                if (cursor >= 0) name.moveCursorTo(cursor, false);
                name.setHint(Component.translatable(KEY + (saving ? ".name" : ".export_name")));
                ButtonWidget confirm = actionButton(Component.empty(), confirmWidth, "", () -> {
                    if (saving) presets.saveCurrent();
                    else presets.exportCode();
                    rebuild.run();
                });
                Consumer<String> update = value -> {
                    presets.draftName = value;
                    boolean replaces = presets.replaced() != null;
                    String key = saving ? replaces ? ".replace" : ".save" : ".copy";
                    confirm.setMessage(Component.translatable(KEY + key));
                    confirm.setTooltip(Tooltip.create(Component.translatable(KEY + key + ".tooltip")));
                    confirm.active = !UserHandPreset.cleanName(value).isEmpty();
                    name.setTextColor(replaces ? ScaleMeStyle.WARNING : ScaleMeStyle.TEXT);
                };
                update.accept(presets.draftName);
                name.setResponder(update);
                presets.nameBox = name;
                if (captioned) row.addComponent(new ActionCaption(rowWidth, presets));
                place(row, name, 0, rowY, true);
                place(row, confirm, confirmX, rowY, confirm.active);
            }
        }
        if (action != Action.NONE) {
            place(row, actionButton(Component.literal("✕"), ScaleMeStyle.ROW_HEIGHT, "cancel.tooltip",
                    () -> start(presets, Action.NONE, rebuild)), cancelX, rowY, true);
        }
        list.addComponent(row);
    }

    private static void start(PresetChoice presets, Action action, Runnable rebuild) {
        presets.startAction(action);
        rebuild.run();
    }

    private static ButtonWidget actionButton(Component label, int width, String tooltipKey, Runnable onPress) {
        ButtonWidget button = new ButtonWidget(0, 0, width, ScaleMeStyle.ROW_HEIGHT, label, pressed -> onPress.run());
        if (!tooltipKey.isEmpty()) button.setTooltip(Tooltip.create(Component.translatable(KEY + "." + tooltipKey)));
        return button;
    }

    private static void place(EmptyComponent row, AbstractWidget widget, int x, boolean active) {
        place(row, widget, x, 0, active);
    }

    private static void place(EmptyComponent row, AbstractWidget widget, int x, int y, boolean active) {
        widget.setX(x);
        widget.setY(y);
        widget.active = active;
        // UI Lib's AbstractWidgetMixin makes every vanilla widget an IWidget at runtime.
        row.addWidget((IWidget) widget);
    }

    private int divider(int y) {
        dividers.add(y + DIVIDER_ROOM / 2);
        return y + DIVIDER_ROOM;
    }

    @SuppressWarnings("DataFlowIssue")
    private void addOption(int y, Component label, Component tooltip, boolean selected, Runnable onPress) {
        addWidget((IWidget) new Option(TRAY_PADDING, y, getWidth() - TRAY_PADDING * 2, label, tooltip, selected, onPress));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        graphics.nextStratum();
        if (!open) return;
        int x = getTotalX();
        int top = getTotalY() + ScaleMeStyle.ROW_HEIGHT;
        int bottom = getTotalY() + getHeight();
        graphics.fill(x, top, x + getWidth(), bottom, ScaleMeStyle.TRAY_FILL);
        for (int dividerY : dividers) {
            graphics.fill(x + TRAY_PADDING, getTotalY() + dividerY, x + getWidth() - TRAY_PADDING, getTotalY() + dividerY + 1, ScaleMeStyle.TRAY_DIVIDER);
        }
        frame(graphics, x, getTotalY(), getWidth(), getHeight(), top, bottom);
    }

    // The part of the frame around the whole dropdown that lies between two heights. The button is drawn after the
    // tray, so it draws the frame's upper part itself.
    private static void frame(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int from, int to) {
        graphics.enableScissor(x, from, x + width, to);
        ScaleMeStyle.sprite(graphics, ScaleMeStyle.FRAME_ACTIVE, x, y, width, height);
        graphics.disableScissor();
    }

    // The label, the applied choice and an arrow: down while closed, up while open.
    private static class Header extends ScaleMeButton {
        private final boolean open;
        private final @Nullable HandPreset matching;
        private final IntSupplier dropdownHeight;
        private final Runnable onPress;

        Header(int width, boolean open, @Nullable HandPreset matching, IntSupplier dropdownHeight, Runnable onPress) {
            super(0, 0, width, ScaleMeStyle.ROW_HEIGHT, Component.translatable(KEY));
            this.open = open;
            this.matching = matching;
            this.dropdownHeight = dropdownHeight;
            this.onPress = onPress;
            setTooltip(Tooltip.create(Component.translatable(KEY + ".tooltip")));
        }

        @Override
        public void onPress(@NonNull InputWithModifiers input) {
            onPress.run();
        }

        @Override
        protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            graphics.nextStratum();
            // No hover outline while open: its white edge would show through the gold frame's corners.
            ScaleMeStyle.sprite(graphics, !open && isHoveredOrFocused() ? FIELD_HOVERED : FIELD, getX(), getY(), getWidth(), getHeight());
            if (open)
                frame(graphics, getX(), getY(), getWidth(), dropdownHeight.getAsInt(), getY(), getY() + getHeight());

            Font font = Minecraft.getInstance().font;
            int textY = ScaleMeStyle.textY(font, getY(), getHeight());
            int arrowX = getX() + getWidth() - SettingWidget.TEXT_INSET - ICON_SIZE;
            // Settings that match no preset have no choice to show, only an invitation to make one.
            Component value = matching == null ? Component.translatable(KEY + ".choose") : matching.label();
            int valueColor = !active ? ScaleMeStyle.TEXT_DISABLED : matching == null ? ScaleMeStyle.SECONDARY_TEXT : ScaleMeStyle.ACCENT;
            graphics.text(font, getMessage(), getX() + SettingWidget.TEXT_INSET, textY, active ? ScaleMeStyle.TEXT : ScaleMeStyle.TEXT_DISABLED, true);
            graphics.text(font, value, arrowX - SettingWidget.VALUE_GAP - font.width(value), textY, valueColor, true);
            ScaleMeStyle.icon(graphics, ScaleMeStyle.ICON_ARROW, arrowX, getY() + (getHeight() - ICON_SIZE) / 2, ICON_SIZE, ICON_SIZE,
                    active ? ScaleMeStyle.TEXT : ScaleMeStyle.VANILLA_INACTIVE_TEXT, open ? -QUARTER_TURN : QUARTER_TURN);
        }
    }

    // A line of the tray: flat, lit up under the mouse, and marked when it is the one applied.
    private static class Option extends ScaleMeButton {
        private final boolean selected;
        private final Runnable onPress;

        Option(int x, int y, int width, Component label, Component tooltip, boolean selected, Runnable onPress) {
            super(x, y, width, OPTION_HEIGHT, label);
            this.selected = selected;
            this.onPress = onPress;
            setTooltip(Tooltip.create(tooltip));
        }

        @Override
        public void onPress(@NonNull InputWithModifiers input) {
            onPress.run();
        }

        @Override
        protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            graphics.nextStratum();
            if (isHoveredOrFocused())
                graphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), ScaleMeStyle.TRAY_HOVER);
            Font font = Minecraft.getInstance().font;
            // Text and check mark line up with the button's label and arrow above.
            int inset = SettingWidget.TEXT_INSET - TRAY_PADDING;
            graphics.text(font, getMessage(), getX() + inset, ScaleMeStyle.textY(font, getY(), getHeight()), ScaleMeStyle.TEXT, true);
            if (selected) {
                ScaleMeStyle.icon(graphics, ScaleMeStyle.ICON_CHECKMARK, getX() + getWidth() - inset - ICON_SIZE,
                        getY() + (getHeight() - ICON_SIZE) / 2, ICON_SIZE, ICON_SIZE, ScaleMeStyle.ACCENT, false);
            }
        }
    }

    private static class ActionCaption extends AbstractComponent {
        private final PresetChoice presets;

        ActionCaption(int width, PresetChoice presets) {
            super(0, 0, width, SettingsPanelComponent.GROUP_CAPTION_HEIGHT);
            this.presets = presets;
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
            graphics.nextStratum();
            Component hint = presets.actionHint();
            if (hint == null) return;
            Font font = Minecraft.getInstance().font;
            int color = presets.replaced() != null ? ScaleMeStyle.WARNING : ScaleMeStyle.SECONDARY_TEXT;
            graphics.text(font, ScaleMeStyle.line(ScaleMeStyle.fit(font, hint.getString(), getWidth() - 2)), getTotalX() + 2, getTotalY() + 1, color, true);
        }
    }
}
//?}
