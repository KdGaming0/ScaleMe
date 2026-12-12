package com.github.kdgaming0.scaleme.gui.component;

//? if >=1.21.10 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;
//? if <1.21.11 {
/*import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
*///?}

// Before 1.21.11, AbstractButton draws its sprite and message in one renderWidget, so this draws only the contents.
public abstract class ScaleMeButton extends AbstractButton {
    //? if <1.21.11 {
    /*private static final WidgetSprites SPRITES = new WidgetSprites(Identifier.withDefaultNamespace("widget/button"),
            Identifier.withDefaultNamespace("widget/button_disabled"), Identifier.withDefaultNamespace("widget/button_highlighted"));
    *///?}

    protected ScaleMeButton(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    // 26.4 dropped mouse/tick args from AbstractButton.extractContents; before 1.21.11 AbstractButton had no extractContents.
    //? if >=26.4 {
    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics) {
        drawContents(graphics);
    }
    //?} elif >=1.21.11 {
    /*@Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        drawContents(graphics);
    }
    *///?} else {
    /*@Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        drawContents(graphics);
        if (isHovered()) graphics.requestCursor(isActive() ? CursorTypes.POINTING_HAND : CursorTypes.NOT_ALLOWED);
    }

    protected void extractDefaultSprite(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITES.get(active, isHoveredOrFocused()), getX(), getY(),
                getWidth(), getHeight(), ARGB.white(alpha));
    }
    *///?}

    protected abstract void drawContents(@NonNull GuiGraphicsExtractor graphics);
}
//?}
