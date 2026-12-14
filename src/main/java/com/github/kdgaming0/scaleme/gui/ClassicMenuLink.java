package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.Screens;
import com.github.kdgaming0.scaleme.util.WelcomeNotice;
import eu.midnightdust.lib.config.MidnightConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

public final class ClassicMenuLink {
    private static final Component TEXT = Component.translatable("scaleme.classic.live_menu");
    private static final Component TOOLTIP = Component.translatable("scaleme.classic.live_menu.tooltip");
    private static final Component NEEDS_WORLD = Component.translatable("scaleme.classic.live_menu.needs_world");
    private static final int FOOTER_OFFSET = 26;
    private static final int WIDTH = 100;
    private static final int HEIGHT = 20;
    private static final int GAP = 4;

    private ClassicMenuLink() {
    }

    /**
     * Called by each loader after a screen is set up, with the screen's widgets and a way to add one.
     */
    public static void afterInit(Minecraft client, Screen screen, List<? extends GuiEventListener> children,
                                 Consumer<AbstractWidget> add) {
        if (screen instanceof MidnightConfigScreen config && ScaleMe.MOD_ID.equals(config.modid)) {
            WelcomeNotice.menuOpened();
            addButton(client, config, children, add);
        }
    }

    private static void addButton(Minecraft client, MidnightConfigScreen screen, List<? extends GuiEventListener> children,
                                  Consumer<AbstractWidget> add) {
        // The live menu's preview needs your player, so it can't open from the title screen.
        boolean inWorld = client.level != null && client.player != null;
        Button button = Button.builder(TEXT, pressed -> open()).build();
        button.active = inWorld;
        button.setTooltip(Tooltip.create(inWorld ? TOOLTIP : NEEDS_WORLD));

        int footerY = screen.height - FOOTER_OFFSET;
        List<AbstractWidget> footer = children.stream()
                .filter(AbstractWidget.class::isInstance)
                .map(AbstractWidget.class::cast)
                .filter(widget -> widget.getY() == footerY)
                .sorted(Comparator.comparingInt(AbstractWidget::getX))
                .toList();
        if (footer.size() == 2) {
            place(button, screen.width - WIDTH - GAP, footerY, WIDTH);
            int footerWidth = Math.min(footer.get(0).getWidth(), screen.width / 2 - GAP - (WIDTH + 2 * GAP));
            place(footer.get(0), screen.width / 2 - GAP - footerWidth, footerY, footerWidth);
            place(footer.get(1), screen.width / 2 + GAP, footerY, footerWidth);
        } else {
            place(button, screen.width - WIDTH - GAP, 2, WIDTH);
        }
        add.accept(button);
    }

    private static void place(AbstractWidget widget, int x, int y, int width) {
        widget.setX(x);
        widget.setY(y);
        widget.setWidth(width);
        widget.setHeight(HEIGHT);
    }

    private static void open() {
        ScaleMeConfig.saveMenuValues();
        Screens.open(new ScaleMeScreen());
    }
}
//?}
