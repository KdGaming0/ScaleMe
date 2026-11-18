package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;

import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.TestStations.*;
import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

// Floating text on invisible armor stands: label stacks above NPCs and mobs (NAME_TAGS, MOB_LABELS).
final class ArmorStandScenes {
    private ArmorStandScenes() {}

    static void add(List<Scene> s) {
        s.add(new Scene("Armor stands", "Baseline", ARMOR_STANDS,
                "Two NPC labels, three stacked labels, and a lone stand, all at normal size. The NPC's own name is hidden.", () -> {}));
        s.add(new Scene("Armor stands", "NPC label follows NPC", ARMOR_STANDS,
                "The NPC is twice as tall and both NPC labels moved up with it. The stack has not moved.",
                () -> ScaleMeConfig.npcScale = 2.0F));
        s.add(new Scene("Armor stands", "Stacked labels", ARMOR_STANDS,
                "All stand labels are twice as large, and the stacked labels stay apart without overlapping.", () -> {
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.armorStandNameTagScale = 2.0F;
                }));
        s.add(new Scene("Armor stands", "NPC label vs stands", ARMOR_STANDS,
                "Both NPC labels are three times as large and don't overlap. The stack and lone stand stay normal.", () -> {
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.npcNameTagScale = 3.0F;
                }));
        s.add(new Scene("Armor stands", "NPC tags, baseline", NPC_LABELS,
                "Left NPC: two stand labels, no own name. Right NPC: its own name with two stand labels above it.", () -> {}));
        s.add(new Scene("Armor stands", "NPC tags, split scale", NPC_LABELS,
                "Every tag on both NPCs is three times as large, and none overlap. The right NPC's own name is the bottom line.", () -> {
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.npcNameTagScale = 3.0F;
                }));
        s.add(new Scene("Armor stands", "NPC tags, one scale", NPC_LABELS,
                "Every tag on both NPCs is twice as large, and none overlap.",
                () -> ScaleMeConfig.nameTagScale = 2.0F));
        s.add(new Scene("Armor stands", "NPC tags, large NPCs", NPC_LABELS,
                "Both NPCs are twice as tall and their tags are twice as large. All tags sit above the heads without overlapping.", () -> {
                    ScaleMeConfig.npcScale = 2.0F;
                    ScaleMeConfig.nameTagScale = 2.0F;
                }));
    }
}
