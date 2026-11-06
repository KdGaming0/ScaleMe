package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.HypixelLocation;
import net.minecraft.client.CameraType;

import java.util.ArrayList;
import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.TestStations.*;

// The steps of the test, in order. To test a new setting, add a line here. Each scene starts from default
// settings, so it only sets what it is about. Nothing here is saved to the config file.
public final class TestScenes {
    private static final CameraType BACK = CameraType.THIRD_PERSON_BACK;
    private static final CameraType FRONT = CameraType.THIRD_PERSON_FRONT;

    private TestScenes() {}

    public static List<Scene> all() {
        List<Scene> s = new ArrayList<>();

        s.add(new Scene("Players", "Baseline", PLAYERS,
                "Notch on the left and the NPC on the right are normal size.", () -> {}));
        s.add(new Scene("Players", "Own model, large", PLAYERS,
                "You are twice as tall, your shadow is larger, and the others are normal.",
                () -> ScaleMeConfig.ownerScale = 2.0F).camera(BACK));
        s.add(new Scene("Players", "Own model, small", PLAYERS,
                "You are half size, and the others are normal.",
                () -> ScaleMeConfig.ownerScale = 0.5F).camera(BACK));
        s.add(new Scene("Players", "Other players", PLAYERS,
                "Notch is twice as tall, with the name tag above the head. The NPC is normal.",
                () -> ScaleMeConfig.othersScale = 2.0F));
        s.add(new Scene("Players", "NPCs", PLAYERS,
                "The NPC is twice as tall, with the name tag above the head. Notch is normal.",
                () -> ScaleMeConfig.npcScale = 2.0F));
        s.add(new Scene("Players", "Tag stays put", PLAYERS,
                "Both are twice as tall, but their name tags stay at normal height, inside the models.", () -> {
                    ScaleMeConfig.othersScale = 2.0F;
                    ScaleMeConfig.npcScale = 2.0F;
                    ScaleMeConfig.moveNameTagWithScale = false;
                }));
        s.add(new Scene("Players", "One tag scale", PLAYERS,
                "Both name tags are twice as large.",
                () -> ScaleMeConfig.nameTagScale = 2.0F));
        s.add(new Scene("Players", "Split tag scales", PLAYERS,
                "Your tag is small, Notch's is twice as large, and the NPC's is three times as large.", () -> {
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.ownerNameTagScale = 0.5F;
                    ScaleMeConfig.othersNameTagScale = 2.0F;
                    ScaleMeConfig.npcNameTagScale = 3.0F;
                    ScaleMeConfig.showOwnNameTag = true;
                }).camera(BACK));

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

        s.add(new Scene("Culling", "Giant at screen edge", CULLING,
                "Look up and turn slowly sideways until jeb_'s feet leave the screen. The giant and all tags must not pop out while any part is visible.", () -> {
                    ScaleMeConfig.othersScale = 5.0F;
                    ScaleMeConfig.nameTagScale = 3.0F;
                }));
        s.add(new Scene("Culling", "Raised labels at screen edge", CULLING,
                "Look up, then turn slowly sideways until the stands leave the screen. Their wide tags must not pop out while any part is visible.",
                () -> ScaleMeConfig.nameTagScale = 5.0F));

        s.add(new Scene("View", "Skip front view", PLAYERS,
                "Press F5 a few times: first person, then back view, with no front view.",
                () -> ScaleMeConfig.perspectiveCycle = ScaleMeConfig.PerspectiveCycle.SKIP_FRONT));
        s.add(new Scene("View", "Skip back view", PLAYERS,
                "Press F5 a few times: first person, then front view, with no back view.",
                () -> ScaleMeConfig.perspectiveCycle = ScaleMeConfig.PerspectiveCycle.SKIP_BACK));
        s.add(new Scene("View", "Crosshair: off", PLAYERS,
                "No crosshair in either third-person view.", () -> {}).camera(BACK));
        s.add(new Scene("View", "Crosshair: back view", PLAYERS,
                "Press F5: crosshair in back view, none in front view.",
                () -> ScaleMeConfig.thirdPersonCrosshair = ScaleMeConfig.ThirdPersonCrosshair.BACK).camera(BACK));
        s.add(new Scene("View", "Crosshair: front view", PLAYERS,
                "Press F5: crosshair in front view, none in back view.",
                () -> ScaleMeConfig.thirdPersonCrosshair = ScaleMeConfig.ThirdPersonCrosshair.FRONT).camera(FRONT));
        s.add(new Scene("View", "Crosshair: both", PLAYERS,
                "Press F5: crosshair in both third-person views.",
                () -> ScaleMeConfig.thirdPersonCrosshair = ScaleMeConfig.ThirdPersonCrosshair.BOTH).camera(BACK));
        s.add(new Scene("View", "Own name tag", PLAYERS,
                "Your name tag shows above you in third person, and is gone in first person.",
                () -> ScaleMeConfig.showOwnNameTag = true).camera(BACK));
        s.add(new Scene("View", "Hide other players", PLAYERS,
                "Notch is gone, while the NPC and you are still visible.",
                () -> ScaleMeConfig.hideOtherPlayers = true).camera(BACK));
        s.add(new Scene("View", "Config menu", PLAYERS,
                "Type /scaleme: the config menu opens with its Scale and View tabs. Also check the Mod Menu config button.", () -> {}));

        // Hypixel code only exists on 1.21.9 and newer.
        //? if >=1.21.9 {
        addZoneScenes(s);
        //?}

        return s;
    }

    //? if >=1.21.9 {
    private static void addZoneScenes(List<Scene> s) {
        Runnable everythingChanged = () -> {
            ScaleMeConfig.othersScale = 2.0F;
            ScaleMeConfig.npcScale = 2.0F;
            ScaleMeConfig.droppedItemScale = 3.0F;
            ScaleMeConfig.nameTagScale = 2.0F;
        };

        s.add(new Scene("Hypixel zones", "Lobby / SkyBlock", ZONES,
                "No limits: Dream and the NPC are twice as tall, the item is three times as large, tags are large. No chat notice.",
                everythingChanged).zone(HypixelLocation.Zone.OPEN));
        s.add(new Scene("Hypixel zones", "Minigame", ZONES,
                "Dream, the NPC, the item and all tags are normal. A chat notice with a hide link appears.",
                everythingChanged).zone(HypixelLocation.Zone.MINIGAME));
        s.add(new Scene("Hypixel zones", "Dungeon, large players", ZONES,
                "Dream is capped to normal size but keeps a large tag. The NPC, its label and the item are normal.",
                everythingChanged).zone(HypixelLocation.Zone.DUNGEON));
        s.add(new Scene("Hypixel zones", "Dungeon, small players", ZONES,
                "Dream stays small, because shrinking is allowed in Dungeons.",
                () -> ScaleMeConfig.othersScale = 0.5F).zone(HypixelLocation.Zone.DUNGEON));
        s.add(new Scene("Hypixel zones", "Own size in a minigame", ZONES,
                "You stay twice as tall, because your own size is never limited.",
                () -> ScaleMeConfig.ownerScale = 2.0F).camera(BACK).zone(HypixelLocation.Zone.MINIGAME));
    }
    //?}
}
