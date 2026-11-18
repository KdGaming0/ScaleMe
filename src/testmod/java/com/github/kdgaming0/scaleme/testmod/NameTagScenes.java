package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;

import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.TestStations.*;
import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

// Name tag size, distance size, style and max distance (NAME_TAGS).
final class NameTagScenes {
    private NameTagScenes() {}

    static void add(List<Scene> s) {
        s.add(new Scene("Name tags", "Distance: baseline", NAME_TAGS,
                "Left: the 14, 22 and 37 blocks labels get smaller with distance. Right: a wall, with the NPC's tag "
                        + "showing faintly through it.", () -> {}));
        s.add(new Scene("Name tags", "Distance: keep size", NAME_TAGS,
                "All four labels on the left look the same size on screen.",
                () -> ScaleMeConfig.nameTagDistanceSize = 100));
        s.add(new Scene("Name tags", "Distance: halfway", NAME_TAGS,
                "The far labels still shrink, but much less than in the baseline.",
                () -> ScaleMeConfig.nameTagDistanceSize = 50));
        s.add(new Scene("Name tags", "Max distance", NAME_TAGS,
                "Name Tag Max Distance is 18: the 7 and 14 blocks labels and the NPC's tag show, the 22 and 37 blocks labels are gone.",
                () -> ScaleMeConfig.nameTagMaxDistance = 18));
        s.add(new Scene("Name tags", "Distance: per type", NAME_TAGS,
                "Separate sizes at distance on: 100% for everything except floating text at 0%, so the labels shrink like the baseline.", () -> {
                    ScaleMeConfig.splitNameTagDistanceSize = true;
                    ScaleMeConfig.ownerTagDistanceSize = 100;
                    ScaleMeConfig.othersTagDistanceSize = 100;
                    ScaleMeConfig.npcTagDistanceSize = 100;
                    ScaleMeConfig.otherTagDistanceSize = 100;
                    ScaleMeConfig.itemTagDistanceSize = 100;
                }));
        s.add(new Scene("Name tags", "Distance: floating text per type", NAME_TAGS,
                "Separate sizes at distance on, only Floating Text at Distance at 100%: all four labels look the same size on screen.", () -> {
                    ScaleMeConfig.splitNameTagDistanceSize = true;
                    ScaleMeConfig.armorStandTagDistanceSize = 100;
                }));
        s.add(new Scene("Name tags", "Hidden through walls", NAME_TAGS,
                "No tag shows through the wall on the right. The labels on the left look like the baseline, text not darkened.",
                () -> ScaleMeConfig.nameTagsThroughWalls = false));
        s.add(new Scene("Name tags", "No background", PLAYERS,
                "Notch's and the NPC's tags have no dark box behind them.",
                () -> ScaleMeConfig.nameTagBackground = 0));
        s.add(new Scene("Name tags", "Dark background", PLAYERS,
                "The box behind both tags is much darker than vanilla.",
                () -> ScaleMeConfig.nameTagBackground = 300));
        s.add(new Scene("Name tags", "Text shadow", PLAYERS,
                "Both tags' text has a dark shadow, like chat text.",
                () -> ScaleMeConfig.nameTagShadow = true));
    }
}
