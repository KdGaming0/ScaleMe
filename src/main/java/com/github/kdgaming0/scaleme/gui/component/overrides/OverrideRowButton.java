package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.ItemOverride;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.OverrideActions;
import com.github.kdgaming0.scaleme.gui.component.ScaleMeButton;
import com.github.kdgaming0.scaleme.gui.component.settings.SettingWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

/**
 * An override's row in the Overrides list: its name, and icons for the items or mobs it applies to. Clicking opens its page.
 */
public class OverrideRowButton extends ScaleMeButton {
    private static final int ICON_SIZE = 16;
    private static final int MAX_ICONS = 4;

    private final List<ItemStack> icons;
    private final BooleanSupplier enabled;
    private final Runnable onPress;

    public OverrideRowButton(int width, ItemOverride override, Runnable onPress) {
        this(width, OverrideActions.displayName(override), OverrideActions.summary(override), override.entries,
                OverrideActions::icon, () -> override.enabled, onPress);
    }

    // Only the shown entries are turned into icons.
    public <E> OverrideRowButton(int width, Component name, Component summary, List<E> entries, Function<E, ItemStack> icon,
                                 BooleanSupplier enabled, Runnable onPress) {
        super(0, 0, width, ScaleMeStyle.ROW_HEIGHT, name);
        this.icons = entries.stream().limit(MAX_ICONS).map(icon).toList();
        this.enabled = enabled;
        this.onPress = onPress;
        setTooltip(Tooltip.create(summary));
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        onPress.run();
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        extractDefaultSprite(graphics);
        Font font = Minecraft.getInstance().font;
        int iconsLeft = getX() + getWidth() - SettingWidget.TEXT_INSET - icons.size() * ICON_SIZE;
        for (int i = 0; i < icons.size(); i++) {
            graphics.fakeItem(icons.get(i), iconsLeft + i * ICON_SIZE, getY() + (getHeight() - ICON_SIZE) / 2);
        }

        int nameWidth = iconsLeft - SettingWidget.VALUE_GAP - getX() - SettingWidget.TEXT_INSET;
        int color = !active ? ScaleMeStyle.TEXT_DISABLED : enabled.getAsBoolean() ? ScaleMeStyle.TEXT : ScaleMeStyle.VALUE_OFF;
        graphics.text(font, ScaleMeStyle.fit(font, getMessage().getString(), nameWidth), getX() + SettingWidget.TEXT_INSET,
                ScaleMeStyle.textY(font, getY(), getHeight()), color, true);
    }
}
//?}
