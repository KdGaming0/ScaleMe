package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.world.item.Items;

import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.Steps.*;
import static com.github.kdgaming0.scaleme.testmod.TestStations.*;
import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

// Dropped item size, spin, bobbing and lying flat (ITEMS).
final class DroppedItemScenes {
    private DroppedItemScenes() {}

    static void add(List<Scene> s) {
        s.add(new Scene("Dropped items", "Baseline", DROPPED_ITEMS,
                "Every item floats, bobs and slowly turns, as in vanilla.", () -> {}));
        s.add(new Scene("Dropped items", "No spin", DROPPED_ITEMS,
                "Items bob but don't turn, each facing its own random direction.",
                () -> ScaleMeConfig.droppedItemSpin = false));
        s.add(new Scene("Dropped items", "Fast spin", DROPPED_ITEMS,
                "Items turn three times as fast as vanilla.",
                () -> ScaleMeConfig.droppedItemSpinSpeed = 300));
        s.add(new Scene("Dropped items", "No bobbing", DROPPED_ITEMS,
                "Items turn but stay at their lowest height without moving up and down.",
                () -> ScaleMeConfig.droppedItemBobbing = false));
        s.add(new Scene("Dropped items", "Lie flat", DROPPED_ITEMS,
                "Flat items lie face up on the ground, and the iron ingots form a low pile. Blocks, the slab and the head sit on the ground "
                        + "without sinking in, and the stone stack's extra blocks sit on or above it. Nothing bobs or turns.",
                () -> ScaleMeConfig.droppedItemsLieFlat = true));
        s.add(new Scene("Dropped items", "Lie flat, large", DROPPED_ITEMS,
                "As Lie flat, with items twice as large and still on the ground. The Flat item and Block tags sit just above their items.", () -> {
                    ScaleMeConfig.droppedItemsLieFlat = true;
                    ScaleMeConfig.droppedItemScale = 2.0F;
                }));
        s.add(new Scene("Dropped items", "Lie flat, falling", DROPPED_ITEMS,
                "Press Home to rebuild: items keep turning while they drop and lie flat once they land.",
                () -> ScaleMeConfig.droppedItemsLieFlat = true)
                .script(rebuild(100, "Rebuilding: the items drop, keep turning while they fall and lie flat once they land")));
    }
}
