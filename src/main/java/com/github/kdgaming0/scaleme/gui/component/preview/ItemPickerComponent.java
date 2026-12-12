package com.github.kdgaming0.scaleme.gui.component.preview;

//? if >=1.21.10 {
import com.daqem.uilib.api.widget.IWidget;
import com.github.kdgaming0.scaleme.config.override.ItemOverride;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.gui.OverrideKind;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.component.IconButton;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.preview.PreviewHeldItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.function.IntConsumer;
import java.util.function.Supplier;

public class ItemPickerComponent extends ToolbarComponent {
    private static final Component PREVIOUS = Component.translatable("scaleme.screen.item.previous");
    private static final Component NEXT = Component.translatable("scaleme.screen.item.next");
    private static final Component EMPTY = Component.translatable("scaleme.screen.item.empty");
    private static final Component MAIN = Component.translatable("scaleme.screen.item.main");
    private static final Component OFF = Component.translatable("scaleme.screen.item.off");
    private static final int ARROW_SIZE = 8;
    private static final int SLOT_SIZE = 18;
    private static final int MAX_NAME_WIDTH = 120;
    private static final int BUTTON = ScaleMeStyle.ROW_HEIGHT;
    private static final int GAP = ScaleMeStyle.GAP;

    private final int labelWidth;
    private final int nameWidth;

    public ItemPickerComponent(int previewX, int previewWidth, int top) {
        super(previewX, previewWidth, top, false);
        Font font = Minecraft.getInstance().font;
        labelWidth = Math.max(font.width(MAIN), font.width(OFF));
        int spare = previewWidth - ROOM - labelWidth - BUTTON * 2 - SLOT_SIZE - GAP * 5;
        nameWidth = Math.clamp(spare, 0, MAX_NAME_WIDTH);
        setRowWidth(labelWidth + BUTTON * 2 + SLOT_SIZE + nameWidth + GAP * 5);
        setHeight(BUTTON * 2 + GAP);
        addLine(0, PreviewHeldItem::showNextItem);
        addLine(BUTTON + GAP, PreviewHeldItem::showNextOffHandItem);
    }

    private void addLine(int y, IntConsumer step) {
        int arrowsX = labelWidth + GAP;
        addWidget((IWidget) new IconButton(arrowsX, y, BUTTON, BUTTON, PREVIOUS, ScaleMeStyle.ICON_ARROW, ARROW_SIZE, true,
                () -> step.accept(-1)));
        addWidget((IWidget) new IconButton(getWidth() - BUTTON, y, BUTTON, BUTTON, NEXT, ScaleMeStyle.ICON_ARROW, ARROW_SIZE,
                false, () -> step.accept(1)));
    }

    public boolean isOverOffHandLine(double mouseX, double mouseY) {
        double top = getTotalY() + BUTTON + GAP;
        return mouseX >= getTotalX() && mouseX < getTotalX() + getWidth() && mouseY >= top && mouseY < top + BUTTON;
    }

    @Override
    protected void extractRow(GuiGraphicsExtractor graphics) {
        extractLine(graphics, 0, MAIN, HandPreview::shownItem);
        extractLine(graphics, BUTTON + GAP, OFF, HandPreview::shownOffHandItem);
    }

    private void extractLine(GuiGraphicsExtractor graphics, int lineY, Component label, Supplier<ItemStack> item) {
        Font font = Minecraft.getInstance().font;
        int x = getTotalX();
        int y = getTotalY() + lineY;
        int textY = ScaleMeStyle.textY(font, y, BUTTON);
        graphics.text(font, label, x, textY, ScaleMeStyle.SECONDARY_TEXT, true);

        int slotX = x + labelWidth + GAP + BUTTON + GAP;
        int slotY = y + (BUTTON - SLOT_SIZE) / 2;
        ScaleMeStyle.sprite(graphics, ScaleMeStyle.SLOT, slotX, slotY, SLOT_SIZE, SLOT_SIZE);
        ItemStack stack = item.get();
        if (!stack.isEmpty()) graphics.fakeItem(stack, slotX + 1, slotY + 1);

        Component name = stack.isEmpty() ? EMPTY : stack.getHoverName();
        int nameX = slotX + SLOT_SIZE + GAP;
        if (!ScaleMeConfig.customHandEnabled || stack.isEmpty()) {
            graphics.text(font, ScaleMeStyle.line(ScaleMeStyle.fit(font, name.getString(), nameWidth)), nameX, textY, ScaleMeStyle.TEXT, true);
            return;
        }
        ItemOverride override = HandOverrides.overrideFor(stack);
        Component uses = Component.translatable("scaleme.screen.item.uses",
                override == null ? Component.translatable("scaleme.screen.item.uses.main") : OverrideKind.ITEMS.displayName(override));
        int top = y + (BUTTON - font.lineHeight * 2 - 1) / 2;
        graphics.text(font, ScaleMeStyle.line(ScaleMeStyle.fit(font, name.getString(), nameWidth)), nameX, top, ScaleMeStyle.TEXT, true);
        graphics.text(font, ScaleMeStyle.line(ScaleMeStyle.fit(font, uses.getString(), nameWidth)), nameX, top + font.lineHeight + 1,
                override == null ? ScaleMeStyle.SECONDARY_TEXT : ScaleMeStyle.ACCENT, true);
    }
}
//?}
