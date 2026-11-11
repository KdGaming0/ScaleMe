package com.github.kdgaming0.scaleme.gui.component.preview;

//? if >=1.21.10 {
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * A row of buttons over the preview: the Scale page's groups, the Hand page's swing controls and the View page's
 * cameras.
 */
public class PreviewButtonsComponent extends ToolbarComponent {
    private static final int MAX_BUTTON_WIDTH = 100;

    private final int maxButtonWidth;
    private final List<Entry> entries = new ArrayList<>();

    public PreviewButtonsComponent(int previewX, int previewWidth, int top, boolean hanging) {
        this(previewX, previewWidth, top, hanging, MAX_BUTTON_WIDTH);
    }

    public PreviewButtonsComponent(int previewX, int previewWidth, int top, boolean hanging, int maxButtonWidth) {
        super(previewX, previewWidth, top, hanging);
        this.maxButtonWidth = maxButtonWidth;
    }

    public PreviewButtonsComponent add(Supplier<Component> label, BooleanSupplier selected, Runnable onPress) {
        ButtonWidget button = new ButtonWidget(0, 0, maxButtonWidth, ScaleMeStyle.ROW_HEIGHT, label.get(), pressed -> onPress.run());
        entries.add(new Entry(button, label, selected));
        addWidget(button);
        layout();
        return this;
    }

    public PreviewButtonsComponent add(Component label, BooleanSupplier selected, Runnable onPress) {
        return add(() -> label, selected, onPress);
    }

    private void layout() {
        int gap = ScaleMeStyle.GAP;
        int count = entries.size();
        int buttonWidth = Math.min(maxButtonWidth, (previewWidth - ROOM - gap * (count - 1)) / count);
        setRowWidth(count * buttonWidth + (count - 1) * gap);
        for (int i = 0; i < count; i++) {
            ButtonWidget button = entries.get(i).button();
            button.setWidth(buttonWidth);
            button.setX(i * (buttonWidth + gap));
        }
    }

    @Override
    protected void extractRow(GuiGraphicsExtractor graphics) {
        for (Entry entry : entries) {
            entry.button().active = !entry.selected().getAsBoolean();
            entry.button().setMessage(entry.label().get());
        }
    }

    private record Entry(ButtonWidget button, Supplier<Component> label, BooleanSupplier selected) {
    }
}
//?}
