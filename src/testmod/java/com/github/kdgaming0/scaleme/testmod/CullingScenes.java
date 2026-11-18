package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;

import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.Steps.*;
import static com.github.kdgaming0.scaleme.testmod.TestStations.*;
import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

// Enlarged players, held items and labels must not vanish at the screen edge (CULLING).
final class CullingScenes {
    private CullingScenes() {}

    static void add(List<Scene> s) {
        s.add(new Scene("Culling", "Giant at screen edge", CULLING,
                "Look up and turn slowly sideways until jeb_'s feet leave the screen. The giant and all tags must not pop out while any part is visible.", () -> {
                    ScaleMeConfig.othersScale = 5.0F;
                    ScaleMeConfig.nameTagScale = 3.0F;
                })
                .script(look(0, -30, 20, "Look up"), turn(70, 70, "Turn slowly right until the giant leaves the screen: nothing pops out early"), turn(-140, 140, "Turn slowly left past the station: nothing pops out"), turn(70, 70, "Back to the middle"), look(0, 0, 20, "Look ahead")));
        s.add(new Scene("Culling", "Large held items at screen edge", HELD_ITEMS,
                "Held Item Size is 3. Turn slowly left until MumboJumbo leaves the screen: his sword must not pop out while any part is visible.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.heldItemSize = 3.0F;
                })
                .script(turn(-70, 70, "Turn slowly left until the holder leaves the screen: the sword doesn't pop out early"), turn(140, 140, "Turn slowly right: still nothing pops out"), turn(-70, 70, "Back to the middle")));
        s.add(new Scene("Culling", "Raised labels at screen edge", CULLING,
                "Look up, then turn slowly sideways until the stands leave the screen. Their wide tags must not pop out while any part is visible.",
                () -> ScaleMeConfig.nameTagScale = 5.0F)
                .script(look(0, -30, 20, "Look up"), turn(70, 70, "Turn slowly right until the stands leave the screen: nothing pops out early"), turn(-140, 140, "Turn slowly left past the station: nothing pops out"), turn(70, 70, "Back to the middle"), look(0, 0, 20, "Look ahead")));
    }
}
