package com.github.kdgaming0.scaleme.util;

//? if >=1.21.9 {
import com.github.kdgaming0.scaleme.ScaleMe;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;

import java.util.ArrayList;
import java.util.List;

// Hide Other Players limited to chosen SkyBlock islands. The islands offered are the ones visited so far, remembered as
// they are entered. Only SkyBlock is filtered: anywhere else hiding works as set.
public final class SkyblockAreas {
    private static boolean unsaved;

    private SkyblockAreas() {
    }

    public static boolean hidesPlayersHere() {
        if (!ScaleMeConfig.hideOnlyInChosenAreas || !HypixelLocation.onSkyblock()) return true;
        String area = HypixelLocation.skyblockArea();
        return area != null && ScaleMeConfig.hideInSkyblockAreas.contains(area);
    }

    // Visited islands, plus chosen ones not visited yet (such as from a share code), in the order first seen. A share
    // code or edited file can hold null or blank names, which are left out.
    public static List<String> offered() {
        List<String> areas = new ArrayList<>();
        addNamed(areas, ScaleMeConfig.seenSkyblockAreas);
        addNamed(areas, ScaleMeConfig.hideInSkyblockAreas);
        return areas;
    }

    private static void addNamed(List<String> areas, List<String> from) {
        for (String area : from) {
            if (area != null && !area.isBlank() && !areas.contains(area)) areas.add(area);
        }
    }

    public static boolean chosen(String area) {
        return ScaleMeConfig.hideInSkyblockAreas.contains(area);
    }

    // A new list each time, so a copy kept to undo the change (the menu's Cancel) never changes with it.
    public static List<String> toggled(String area) {
        List<String> areas = new ArrayList<>(ScaleMeConfig.hideInSkyblockAreas);
        if (!areas.remove(area)) areas.add(area);
        return areas;
    }

    // Saved once no screen is open, where it could also save the menu's unconfirmed changes.
    static void visited(String area) {
        if (ScaleMeConfig.seenSkyblockAreas.contains(area)) return;
        List<String> seen = new ArrayList<>(ScaleMeConfig.seenSkyblockAreas);
        seen.add(area);
        ScaleMeConfig.seenSkyblockAreas = seen;
        unsaved = true;
        tick();
    }

    public static void tick() {
        if (!unsaved || Screens.anyOpen()) return;
        unsaved = false;
        ScaleMeConfig.write(ScaleMe.MOD_ID);
    }
}
//?}
