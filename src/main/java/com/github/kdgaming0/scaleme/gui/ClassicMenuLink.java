package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import eu.midnightdust.lib.config.MidnightConfigScreen;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.List;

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

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof MidnightConfigScreen config && ScaleMe.MOD_ID.equals(config.modid)) addButton(client, config);
        });
    }

    private static void addButton(Minecraft client, MidnightConfigScreen screen) {
        // The live menu's preview needs your player, so it can't open from the title screen.
        boolean inWorld = client.level != null && client.player != null;
        Button button = Button.builder(TEXT, pressed -> open(client)).build();
        button.active = inWorld;
        button.setTooltip(Tooltip.create(inWorld ? TOOLTIP : NEEDS_WORLD));

        //? if >=26.1 {
        List<AbstractWidget> widgets = Screens.getWidgets(screen);
        //?} else
        //List<AbstractWidget> widgets = Screens.getButtons(screen);
        int footerY = screen.height - FOOTER_OFFSET;
        List<AbstractWidget> footer = widgets.stream()
                .filter(widget -> widget.getY() == footerY)
                .sorted(Comparator.comparingInt(AbstractWidget::getX))
                .toList();
        if (footer.size() == 2) {
            int left = screen.width / 2 - (3 * WIDTH + 2 * GAP) / 2;
            place(footer.get(0), left, footerY);
            place(button, left + WIDTH + GAP, footerY);
            place(footer.get(1), left + 2 * (WIDTH + GAP), footerY);
        } else {
            place(button, screen.width - WIDTH - GAP, 2);
        }
        widgets.add(button);
    }

    private static void place(AbstractWidget widget, int x, int y) {
        widget.setX(x);
        widget.setY(y);
        widget.setWidth(WIDTH);
        widget.setHeight(HEIGHT);
    }

    private static void open(Minecraft client) {
        ScaleMeConfig.saveMenuValues();
        //? if >=26.2 {
        client.gui.setScreen(new ScaleMeScreen());
        //?} else
        //client.setScreen(new ScaleMeScreen());
    }
}
//?}
