package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.override.MobOverride;
import com.github.kdgaming0.scaleme.config.override.MobOverrides;
import com.github.kdgaming0.scaleme.config.override.OverrideLists;
import com.github.kdgaming0.scaleme.config.override.OverrideVisibility;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.ShareCode;

import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.TestStations.*;
import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

// Non-living entities: boats, minecarts, item frames, arrows and displays (OTHER_ENTITIES).
final class EntityScenes {
    private EntityScenes() {}

    static void add(List<Scene> s) {
        s.add(new Scene("Entities", "Baseline", OTHER_ENTITIES,
                "Left to right: a minecart named Minecart, a boat, a diamond in an item frame, an arrow and the words Display text, all normal size.",
                () -> {}));
        s.add(new Scene("Entities", "Other entities large", OTHER_ENTITIES,
                "The minecart, boat, item frame and arrow are twice as large, the minecart and boat with larger shadows. The "
                        + "frame stays flat on its wall. The minecart's tag is normal size above it. Display text is unchanged.",
                () -> ScaleMeConfig.otherEntityScale = 2.0F));
        s.add(new Scene("Entities", "Tag stays put", OTHER_ENTITIES,
                "The minecart is twice as large, but its tag is normal size at its usual height.", () -> {
                    ScaleMeConfig.otherEntityScale = 2.0F;
                    ScaleMeConfig.moveNameTagWithScale = false;
                }));
        s.add(new Scene("Entities", "Overrides", OTHER_ENTITIES,
                "Overrides: the arrow is three times as long, the boat is hidden and Display text is twice as large. The rest is normal.", () -> {
                    addMob("Arrows", 3.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "arrow"));
                    addMob("Boats", 1.0F, new MobOverride.Entry(MobOverride.Type.TYPE, StationBuilder.BOAT)).visibility = OverrideVisibility.HIDE;
                    addMob("Displays", 2.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "text_display"));
                }));
        s.add(new Scene("Entities", "Share code", OTHER_ENTITIES,
                "An arrow override (×3) was copied as a code, deleted and pasted back: the arrow is three times as long. The log "
                        + "has no SMOKE PROBLEM lines.", () -> {
                    MobOverride arrows = addMob("Arrows", 3.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "arrow"));
                    String code = ShareCode.encode(OverrideLists.MOBS, List.of(arrows));
                    MobOverrides.list().delete(arrows);
                    pasteCode(code);
                }));
        s.add(new Scene("Entities", "Share code: duplicate", OTHER_ENTITIES,
                "An arrow override (×3) was pasted while one (×0.5) already covers arrows: the pasted copy loses its arrow "
                        + "entry, so the arrow is half size. The log has no SMOKE PROBLEM lines.", () -> {
                    MobOverride arrows = new MobOverride("Arrows", 3.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "arrow"));
                    String code = ShareCode.encode(OverrideLists.MOBS, List.of(arrows));
                    addMob("Small arrows", 0.5F, new MobOverride.Entry(MobOverride.Type.TYPE, "arrow"));
                    int dropped = pasteCode(code);
                    if (dropped != 1) TestSmoke.problem("share code: {} entries dropped, expected 1", dropped);
                }));
    }
}
