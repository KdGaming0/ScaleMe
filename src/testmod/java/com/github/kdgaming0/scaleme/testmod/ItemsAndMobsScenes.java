package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.world.item.Items;

import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.TestStations.*;
import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

// Dropped items and mobs side by side, so each keeps its own size (ITEMS_AND_MOBS).
final class ItemsAndMobsScenes {
    private ItemsAndMobsScenes() {}

    static void add(List<Scene> s) {
        s.add(new Scene("Items and mobs", "Baseline", ITEMS_AND_MOBS,
                "Three items and a pig at normal size. The iron ingot has no tag.", () -> {}));
        s.add(new Scene("Items and mobs", "Large items", ITEMS_AND_MOBS,
                "All items are three times as large, and their tags sit above them. The pig is normal.",
                () -> ScaleMeConfig.droppedItemScale = 3.0F));
        s.add(new Scene("Items and mobs", "Item tag stays put", ITEMS_AND_MOBS,
                "Items are three times as large, but their tags stay low, inside the items.", () -> {
                    ScaleMeConfig.droppedItemScale = 3.0F;
                    ScaleMeConfig.moveNameTagWithScale = false;
                }));
        s.add(new Scene("Items and mobs", "Item tags", ITEMS_AND_MOBS,
                "Item tags are twice as large. The pig's tag is normal.", () -> {
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.itemNameTagScale = 2.0F;
                }));
        s.add(new Scene("Items and mobs", "Other entity tags", ITEMS_AND_MOBS,
                "The pig's tag is twice as large. Item tags are normal.", () -> {
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.otherNameTagScale = 2.0F;
                }));
    }
}
