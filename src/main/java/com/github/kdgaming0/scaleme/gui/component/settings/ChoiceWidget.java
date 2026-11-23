package com.github.kdgaming0.scaleme.gui.component.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.ScaleMeButton;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.gui.settings.Setting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

/**
 * An on/off or enum setting. Each click moves to the next value.
 */
public class ChoiceWidget extends ScaleMeButton implements SettingWidget {
    private final Setting setting;
    private final Consumer<PreviewTarget> onCommit;
    private final String label;
    private Object shownValue;
    private String shownText;

    public ChoiceWidget(int width, Setting setting, Consumer<PreviewTarget> onCommit) {
        super(0, 0, width, ScaleMeStyle.ROW_HEIGHT, setting.label());
        this.setting = setting;
        this.onCommit = onCommit;
        this.label = getMessage().getString();
        setTooltip(setting.tooltip());
    }

    @Override
    public PreviewTarget target() {
        return setting.target();
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        if (setting.value() instanceof Enum<?> value) {
            Object[] values = setting.type().getEnumConstants();
            setting.set(values[(value.ordinal() + 1) % values.length]);
        } else {
            setting.set(!(boolean) setting.value());
        }
        onCommit.accept(setting.target());
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.nextStratum();
        extractDefaultSprite(graphics);
        Object current = setting.value();
        if (!current.equals(shownValue)) {
            shownValue = current;
            Component text = current instanceof Enum<?> choice ? setting.enumText(choice)
                    : (boolean) current ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
            shownText = text.getString();
        }
        int color = setting.isDefault(current) ? ScaleMeStyle.TEXT : ScaleMeStyle.ACCENT;
        SettingWidget.drawLabelAndValue(graphics, this, label, shownText, color);
    }
}
//?}
