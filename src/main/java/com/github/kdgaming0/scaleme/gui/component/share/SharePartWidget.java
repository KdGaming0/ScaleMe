package com.github.kdgaming0.scaleme.gui.component.share;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.SharePart;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.ScaleMeButton;
import com.github.kdgaming0.scaleme.gui.component.settings.SettingWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

/**
 * One part of a code: its name, what it holds and a gold check mark while it is ticked. Hovering it shows its tab in the
 * preview.
 */
class SharePartWidget extends ScaleMeButton {
    private static final int ICON_SIZE = 8;

    private final SharePart part;
    private final Component status;
    private final boolean ticked;
    private final Runnable onPress;

    SharePartWidget(int width, SharePart part, Component status, Component tooltip, boolean ticked, Runnable onPress) {
        super(0, 0, width, ScaleMeStyle.ROW_HEIGHT, part.title());
        this.part = part;
        this.status = status;
        this.ticked = ticked;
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
        extractDefaultSprite(graphics);
        if (isHovered()) ScaleMeState.session().share.hovered = part;
        Font font = Minecraft.getInstance().font;
        int textY = ScaleMeStyle.textY(font, getY(), getHeight());
        int iconX = getX() + getWidth() - SettingWidget.TEXT_INSET - ICON_SIZE;
        graphics.text(font, getMessage(), getX() + SettingWidget.TEXT_INSET, textY, active ? ScaleMeStyle.TEXT : ScaleMeStyle.TEXT_DISABLED, true);
        graphics.text(font, status, iconX - SettingWidget.VALUE_GAP - font.width(status), textY,
                active ? ScaleMeStyle.SECONDARY_TEXT : ScaleMeStyle.TEXT_DISABLED, true);
        if (ticked && active) {
            ScaleMeStyle.icon(graphics, ScaleMeStyle.ICON_CHECKMARK, iconX, getY() + (getHeight() - ICON_SIZE) / 2, ICON_SIZE, ICON_SIZE,
                    ScaleMeStyle.ACCENT, false);
        }
    }
}
//?}
