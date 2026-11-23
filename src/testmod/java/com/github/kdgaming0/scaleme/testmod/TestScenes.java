package com.github.kdgaming0.scaleme.testmod;

import java.util.ArrayList;
import java.util.List;

/**
 * Every test scene, in the order the test world walks through them. Each group lives in its own class
 * ({@code PlayerScenes}, {@code HandScenes}, ...), and its {@code add} method appends that group's scenes.
 * <p>
 * To test a new setting, add a scene to the group it belongs to. Each scene starts from default settings, so it only
 * sets what it is about. Nothing a scene changes is saved to the config file. A scene that needs the player to do
 * something gets a script (see {@code Steps}), which acts by itself and waits for you when paused.
 * <p>
 * Each scene is numbered by its place in this full list, so a number in {@code -Pscene=12} or in results.md always
 * means the same scene, however the run was filtered.
 */
public final class TestScenes {
    private TestScenes() {}

    public static List<Scene> all() {
        List<Scene> s = new ArrayList<>();
        PlayerScenes.add(s);
        NameTagScenes.add(s);
        ArmorStandScenes.add(s);
        ItemsAndMobsScenes.add(s);
        MobScenes.add(s);
        EntityScenes.add(s);
        DroppedItemScenes.add(s);
        CullingScenes.add(s);
        HandScenes.add(s);
        OverrideScenes.add(s);
        ShareScenes.add(s);
        CommandScenes.add(s);
        ViewScenes.add(s);
        // The live settings menu exists from 1.21.10.
        //? if >=1.21.10
        MenuScenes.add(s);

        // Hypixel code only exists on 1.21.9 and newer.
        //? if >=1.21.9
        ZoneScenes.add(s);

        for (int i = 0; i < s.size(); i++) s.get(i).number = i + 1;
        return s;
    }
}
