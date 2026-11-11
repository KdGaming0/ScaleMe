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

/**
 * Turns one override on or off.
 */
public class OverrideToggleWidget extends ScaleMeButton {
    public static final int WIDTH = 32;

    private final ItemOverride override;
    private final Runnable onChange;

    public OverrideToggleWidget(ItemOverride override, Runnable onChange) {
        super(0, 0, WIDTH, ScaleMeStyle.ROW_HEIGHT, Component.translatable("scaleme.screen.override.toggle"));
        this.override = override;
        this.onChange = onChange;
        setTooltip(Tooltip.create(Component.translatable("scaleme.screen.override.toggle.tooltip")));
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        override.enabled = !override.enabled;
        ItemOverrides.changed();
        onChange.run();
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractDefaultSprite(graphics);
        Font font = Minecraft.getInstance().font;
        Component value = override.enabled ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
        int color = !active ? ScaleMeStyle.TEXT_DISABLED : override.enabled ? ScaleMeStyle.ACCENT : ScaleMeStyle.VALUE_OFF;
        graphics.centeredText(font, value, getX() + getWidth() / 2, ScaleMeStyle.textY(font, getY(), getHeight()), color);
    }
}
//?}
