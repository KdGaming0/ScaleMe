package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.ItemOverride;
import com.github.kdgaming0.scaleme.config.ItemOverrides;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.ScaleMeButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.function.BooleanSupplier;

public class OverrideToggleWidget extends ScaleMeButton {
    public static final int WIDTH = 32;

    private final BooleanSupplier isOn;
    private final Runnable toggle;

    public OverrideToggleWidget(ItemOverride override, Runnable onChange) {
        this(() -> override.enabled, () -> {
            override.enabled = !override.enabled;
            ItemOverrides.changed();
            onChange.run();
        });
    }

    public OverrideToggleWidget(BooleanSupplier isOn, Runnable toggle) {
        super(0, 0, WIDTH, ScaleMeStyle.ROW_HEIGHT, Component.translatable("scaleme.screen.override.toggle"));
        this.isOn = isOn;
        this.toggle = toggle;
        setTooltip(Tooltip.create(Component.translatable("scaleme.screen.override.toggle.tooltip")));
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        toggle.run();
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractDefaultSprite(graphics);
        Font font = Minecraft.getInstance().font;
        boolean on = isOn.getAsBoolean();
        Component value = on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
        int color = !active ? ScaleMeStyle.TEXT_DISABLED : on ? ScaleMeStyle.ACCENT : ScaleMeStyle.VALUE_OFF;
        graphics.centeredText(font, value, getX() + getWidth() / 2, ScaleMeStyle.textY(font, getY(), getHeight()), color);
    }
}
//?}
