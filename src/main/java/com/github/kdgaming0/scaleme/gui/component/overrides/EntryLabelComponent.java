package com.github.kdgaming0.scaleme.gui.component.overrides;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.AbstractComponent;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * A group or item an override applies to: its icon in a slot, then its name.
 */
public class EntryLabelComponent extends AbstractComponent {
    private static final int SLOT_SIZE = 18;

    private final ItemStack icon;
    private final Component label;

    public EntryLabelComponent(int width, ItemStack icon, Component label) {
        super(0, 0, width, ScaleMeStyle.ROW_HEIGHT);
        this.icon = icon;
        this.label = label;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        graphics.nextStratum();
        Font font = Minecraft.getInstance().font;
        int x = getTotalX();
        int y = getTotalY() + (getHeight() - SLOT_SIZE) / 2;
        ScaleMeStyle.sprite(graphics, ScaleMeStyle.SLOT, x, y, SLOT_SIZE, SLOT_SIZE);
        if (!icon.isEmpty()) graphics.fakeItem(icon, x + 1, y + 1);
        int textX = x + SLOT_SIZE + ScaleMeStyle.GAP * 2;
        graphics.text(font, ScaleMeStyle.line(ScaleMeStyle.fit(font, label.getString(), getWidth() - (textX - x))), textX,
                ScaleMeStyle.textY(font, getTotalY(), getHeight()), ScaleMeStyle.TEXT, true);
    }
}
//?}
