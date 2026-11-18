package com.github.kdgaming0.scaleme.testmod;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.gui.ScaleMeScreen;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.component.preview.LineupGroup;
import com.github.kdgaming0.scaleme.gui.component.settings.SettingsList;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.util.LookedAt;
import net.minecraft.world.entity.EntityType;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import eu.midnightdust.lib.config.MidnightConfig;
import eu.midnightdust.lib.config.MidnightConfigScreen;

import java.lang.reflect.Field;
import java.util.ArrayList;

// Opens the menu for "Menu" scenes. The menu hides the HUD, so the scene label is drawn over it instead, at the
// bottom edge, keeping screenshots identifiable.
final class TestMenu {
    private static final int LABEL_COLOR = 0xFFFFFF55;
    private static int pendingClassicTab = -1;

    private TestMenu() {}

    static void open(Minecraft client, int page) {
        setScreen(client, new ScaleMeScreen(page));
    }

    // MidnightLib builds its tabs in init, so the tab is switched from onInit once they exist.
    static void openClassic(Minecraft client, int tab) {
        pendingClassicTab = tab;
        setScreen(client, MidnightConfig.getScreen(null, ScaleMe.MOD_ID));
    }

    // From AFTER_INIT, because Fabric drops a screen's render hooks whenever the window re-initialises it.
    static void onInit(Minecraft client, Screen screen) {
        if (screen instanceof MidnightConfigScreen classic && pendingClassicTab >= 0) {
            classic.tabManager.setCurrentTab(new ArrayList<>(classic.tabs.values()).get(pendingClassicTab), false);
            pendingClassicTab = -1;
        }
        if (!(screen instanceof ScaleMeScreen) && !(screen instanceof MidnightConfigScreen)) return;
        //? if >=26.1 {
        ScreenEvents.afterExtract(screen).register((current, graphics, mouseX, mouseY, partialTick) -> {
        //?} else
        //ScreenEvents.afterRender(screen).register((current, graphics, mouseX, mouseY, partialTick) -> {
            Font font = client.font;
            String label = TestRunner.label();
            graphics.text(font, label, current.width - font.width(label) - 6, current.height - font.lineHeight - 2, LABEL_COLOR, true);
        });
    }

    // Closes without saving, so a scene never writes the config file. The menu remembers its panel side and lineup
    // group for the session, so those go back to their defaults for the next scene.
    static void close(Minecraft client) {
        Screen screen = screen(client);
        if (screen instanceof ScaleMeScreen || screen instanceof MidnightConfigScreen) setScreen(client, null);
        ScaleMeState.session().panelOnRight = false;
        ScaleMeState.session().lineupGroup = LineupGroup.PLAYERS;
        ScaleMeState.session().viewCamera = CameraType.THIRD_PERSON_BACK;
        ScaleMeState.session().presetItems = true;
        ScaleMeState.session().heldItemView = false;
        ScaleMeState.session().closeOverride();
        ScaleMeState.session().openList = null;
        ScaleMeState.session().presetTip = false;
        ScaleMeState.session().share.finish(false);
        ScaleMeState.session().leavePage();
    }

    static ScaleMeScreen menu() {
        if (screen(Minecraft.getInstance()) instanceof ScaleMeScreen menu) return menu;
        throw new IllegalStateException("The menu isn't open");
    }

    // Rebuilds the open menu, as a change made in it does, for scenes that change settings after the menu opened.
    static void rebuild() {
        if (screen(Minecraft.getInstance()) instanceof ScaleMeScreen menu) menu.commit(PreviewTarget.NONE);
    }

    // The menu keeps its settings list private, so it is reached by reflection.
    static void scrollToBottom() {
        if (!(screen(Minecraft.getInstance()) instanceof ScaleMeScreen menu)) return;
        try {
            Field field = ScaleMeScreen.class.getDeclaredField("list");
            field.setAccessible(true);
            if (field.get(menu) instanceof SettingsList list) list.setScrollAmount(Double.MAX_VALUE);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    // The remembered + Looked At targets are private, so scenes set them by reflection. Null forgets one.
    static void setLookedAt(String playerName, EntityType<?> entityType) {
        try {
            for (String name : new String[]{"playerName", "entityType"}) {
                Field field = LookedAt.class.getDeclaredField(name);
                field.setAccessible(true);
                field.set(null, name.equals("playerName") ? playerName : entityType);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    // Screens moved to Gui in 26.2.
    private static void setScreen(Minecraft client, Screen screen) {
        //? if >=26.2 {
        client.gui.setScreen(screen);
        //?} else
        //client.setScreen(screen);
    }

    private static Screen screen(Minecraft client) {
        //? if >=26.2 {
        return client.gui.screen();
        //?} else
        //return client.screen;
    }
}
//?}
