package com.github.kdgaming0.scaleme.gui.component.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.gui.settings.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * A number setting. Dragging writes the config on every step, so the preview follows the slider.
 * <p>
 * The vanilla message stays empty, so vanilla draws no text; the label and value are drawn here and the label is
 * narrated through {@link #createNarrationMessage}.
 */
public class SliderWidget extends AbstractSliderButton implements SettingWidget {
    private final Setting setting;
    private final @Nullable String shortLabel;
    private final Consumer<PreviewTarget> onCommit;
    private final Object committed;
    /**
     * The arrow keys changed the value since the last commit.
     */
    private boolean keyboardChanged;
    private final String label;
    private Object shownValue;
    private String shownText;

    /**
     * @param shortLabel set for sliders inside a group, which show only "X 0.30" centred
     */
    public SliderWidget(int width, Setting setting, @Nullable Component shortLabel, Consumer<PreviewTarget> onCommit) {
        super(0, 0, width, ScaleMeStyle.ROW_HEIGHT, Component.empty(), setting.sliderPosition());
        this.setting = setting;
        this.shortLabel = shortLabel == null ? null : shortLabel.getString() + " ";
        this.onCommit = onCommit;
        this.committed = setting.value();
        this.label = setting.label().getString();
        setTooltip(setting.tooltip());
    }

    @Override
    public PreviewTarget target() {
        return setting.target();
    }

    @Override
    protected void updateMessage() {
    }

    @Override
    protected void applyValue() {
        setting.set(setting.valueAt(value));
    }

    @Override
    public void onClick(@NonNull MouseButtonEvent event, boolean doubleClick) {
        super.onClick(event, doubleClick);
        setTooltip(null);
    }

    @Override
    public void onRelease(@NonNull MouseButtonEvent event) {
        super.onRelease(event);
        setTooltip(setting.tooltip());
        if (!setting.value().equals(committed)) onCommit.accept(setting.target());
    }

    // The arrow keys change the value like a drag. The change is finished when Enter or Space stops editing, or when
    // the focus moves on.
    @Override
    public boolean keyPressed(@NonNull KeyEvent event) {
        double before = value;
        boolean handled = super.keyPressed(event);
        if (value != before) {
            keyboardChanged = true;
            setTooltip(null);
        }
        if (event.isSelection()) commitKeyboardChange();
        return handled;
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused) commitKeyboardChange();
    }

    // Committing rebuilds the menu, which must not happen while the focus is being moved, so it waits a tick.
    private void commitKeyboardChange() {
        if (!keyboardChanged) return;
        setTooltip(setting.tooltip());
        keyboardChanged = false;
        Minecraft.getInstance().schedule(() -> onCommit.accept(setting.target()));
    }

    @Override
    protected @NonNull MutableComponent createNarrationMessage() {
        return Component.translatable("gui.narrate.slider", setting.label());
    }

    // 26.4 moved mouse coordinates and partial ticks onto GuiGraphicsExtractor.
    @Override
    //? if >=26.4 {
    public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics) {
        graphics.nextStratum();
        super.extractWidgetRenderState(graphics);
    //?} else {
    /*public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.nextStratum();
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
    *///?}

        Object current = setting.value();
        if (!current.equals(shownValue)) {
            shownValue = current;
            shownText = setting.format((Number) current);
        }
        String value = shownText;
        int valueColor = setting.isDefault(current) ? ScaleMeStyle.TEXT : ScaleMeStyle.ACCENT;
        if (shortLabel == null) {
            SettingWidget.drawLabelAndValue(graphics, this, label, value, valueColor);
            return;
        }

        Font font = Minecraft.getInstance().font;
        String label = shortLabel;
        int labelColor = active ? ScaleMeStyle.TEXT : ScaleMeStyle.TEXT_DISABLED;
        int textY = ScaleMeStyle.textY(font, getY(), getHeight());
        int width = font.width(label + value);
        if (width > getWidth() - 4) {
            String text = ScaleMeStyle.fit(font, label + value, getWidth() - 4);
            graphics.centeredText(font, ScaleMeStyle.line(text), getX() + getWidth() / 2, textY, labelColor);
            return;
        }
        int x = getX() + (getWidth() - width) / 2;
        graphics.text(font, ScaleMeStyle.line(label), x, textY, labelColor, true);
        graphics.text(font, ScaleMeStyle.line(value), x + font.width(label), textY, active ? valueColor : ScaleMeStyle.TEXT_DISABLED, true);
    }
}
//?}
