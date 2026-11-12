package com.github.kdgaming0.scaleme.gui.component.settings;

//? if >=1.21.10 {
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.component.AbstractComponent;
import com.github.kdgaming0.scaleme.gui.PresetChoice;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.ScaleMeButton;
import com.github.kdgaming0.scaleme.util.HandPresets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.function.IntSupplier;

/**
 * "Preset": a field showing the ready-made hand settings that were loaded, which opens a list of them in a tray hanging
 * from it. Clicking one loads it into the settings being edited straight away, and the list stays open so several
 * can be tried. The first line, Your Settings, is what was there before the first preset was loaded, and clicking it
 * puts that back.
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
    private static final float QUARTER_TURN = (float) (Math.PI / 2);

    private final boolean open;
    // From the component's top; the line between Your Settings and the presets.
    private int dividerY;

    /**
     * @param rebuild redraws the menu without treating the change as the player's own edit
     */
    public PresetDropdownComponent(int width, boolean enabled, Runnable rebuild) {
        super(0, 0, width, ScaleMeStyle.ROW_HEIGHT);
        PresetChoice presets = ScaleMeState.session().presets;
        open = presets.open && enabled;

        Header header = new Header(width, open, this::getHeight, () -> {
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
        y += OPTION_HEIGHT;
        dividerY = y + DIVIDER_ROOM / 2;
        y += DIVIDER_ROOM - OPTION_HEIGHT;
        for (HandPresets preset : HandPresets.values()) {
            y += OPTION_HEIGHT;
            addOption(y, Component.translatable(preset.translationKey()),
                    Component.translatable(preset.translationKey() + ".tooltip"), presets.loaded() == preset, () -> {
                        presets.load(preset);
                        rebuild.run();
                    });
        }
        setHeight(y + OPTION_HEIGHT + TRAY_PADDING);
    }

    private void addOption(int y, Component label, Component tooltip, boolean selected, Runnable onPress) {
        addWidget((IWidget) new Option(TRAY_PADDING, y, getWidth() - TRAY_PADDING * 2, label, tooltip, selected, onPress));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        if (!open) return;
        int x = getTotalX();
        int top = getTotalY() + ScaleMeStyle.ROW_HEIGHT;
        int bottom = getTotalY() + getHeight();
        graphics.fill(x, top, x + getWidth(), bottom, ScaleMeStyle.TRAY_FILL);
        graphics.fill(x + TRAY_PADDING, getTotalY() + dividerY, x + getWidth() - TRAY_PADDING, getTotalY() + dividerY + 1, ScaleMeStyle.TRAY_DIVIDER);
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
        private final IntSupplier dropdownHeight;
        private final Runnable onPress;

        Header(int width, boolean open, IntSupplier dropdownHeight, Runnable onPress) {
            super(0, 0, width, ScaleMeStyle.ROW_HEIGHT, Component.translatable(KEY));
            this.open = open;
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
            // No hover outline while open: its white edge would show through the gold frame's corners.
            ScaleMeStyle.sprite(graphics, !open && isHoveredOrFocused() ? FIELD_HOVERED : FIELD, getX(), getY(), getWidth(), getHeight());
            if (open)
                frame(graphics, getX(), getY(), getWidth(), dropdownHeight.getAsInt(), getY(), getY() + getHeight());

            Font font = Minecraft.getInstance().font;
            int textY = ScaleMeStyle.textY(font, getY(), getHeight());
            int arrowX = getX() + getWidth() - SettingWidget.TEXT_INSET - ICON_SIZE;
            HandPresets loaded = ScaleMeState.session().presets.loaded();
            // Until a preset is loaded there is no choice to show, only an invitation to make one.
            Component value = Component.translatable(loaded == null ? KEY + ".choose" : loaded.translationKey());
            int valueColor = !active ? ScaleMeStyle.TEXT_DISABLED : loaded == null ? ScaleMeStyle.SECONDARY_TEXT : ScaleMeStyle.ACCENT;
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
}
//?}
