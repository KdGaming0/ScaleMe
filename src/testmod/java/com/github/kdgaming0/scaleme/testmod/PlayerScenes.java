package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.override.MobOverrides;
import com.github.kdgaming0.scaleme.config.override.OverrideLists;
import com.github.kdgaming0.scaleme.config.override.OverrideVisibility;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.github.kdgaming0.scaleme.config.override.PlayerOverrides;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.ShareCode;
//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.OverrideKind;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
//?}

import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.Steps.*;
import static com.github.kdgaming0.scaleme.testmod.TestStations.*;
import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

// Own, other player and NPC model sizes, their name tags, and player overrides (PLAYERS, PLAYER_OVERRIDES).
final class PlayerScenes {
    private PlayerScenes() {}

    static void add(List<Scene> s) {
        s.add(new Scene("Players", "Baseline", PLAYERS,
                "Notch on the left and the NPC on the right are normal size.", () -> {}));
        s.add(new Scene("Players", "Own model, large", PLAYERS,
                "You are twice as tall, your shadow is larger, and the others are normal.",
                () -> ScaleMeConfig.ownerScale = 2.0F).camera(BACK));
        s.add(new Scene("Players", "Own model, small", PLAYERS,
                "You are half size, and the others are normal.",
                () -> ScaleMeConfig.ownerScale = 0.5F).camera(BACK));
        s.add(new Scene("Players", "Inventory model, normal", PLAYERS,
                "The model in the inventory is vanilla's size. Compare the next scenes with it. Esc closes the inventory.",
                () -> {}).inventory());
        s.add(new Scene("Players", "Inventory model, large", PLAYERS,
                "Your Size is 3: the model in the inventory is a little larger than normal, centred, and head and feet stay "
                        + "inside the black box.",
                () -> ScaleMeConfig.ownerScale = 3.0F).inventory());
        s.add(new Scene("Players", "Inventory model, small", PLAYERS,
                "Your Size is 0.5: the model in the inventory is half size, in the middle of the black box "
                        + "(standing at the bottom of it on 1.20.1).",
                () -> ScaleMeConfig.ownerScale = 0.5F).inventory());
        s.add(new Scene("Players", "Inventory name tag", PLAYERS,
                "Show Your Own Name Tag is Inventory: your own name tag sits cleanly above your head inside the black preview box.",
                () -> ScaleMeConfig.showOwnNameTag = ScaleMeConfig.OwnNameTag.INVENTORY).inventory());
        s.add(new Scene("Players", "Inventory name tag, large", PLAYERS,
                "Your Size is 3 with Inventory name tag: the model fills the preview box right down to the bottom and stays capped below the name tag with no overlap.", () -> {
                    ScaleMeConfig.ownerScale = 3.0F;
                    ScaleMeConfig.showOwnNameTag = ScaleMeConfig.OwnNameTag.INVENTORY;
                }).inventory());
        s.add(new Scene("Players", "Inventory name tag, styled", PLAYERS,
                "Your Size is 0.5 with a larger, shadowed, darker-backed name tag fitted cleanly inside the black box above the smaller model's head.", () -> {
                    ScaleMeConfig.ownerScale = 0.5F;
                    ScaleMeConfig.showOwnNameTag = ScaleMeConfig.OwnNameTag.BOTH;
                    ScaleMeConfig.nameTagScale = 1.4F;
                    ScaleMeConfig.nameTagShadow = true;
                    ScaleMeConfig.nameTagBackground = 200;
                }).inventory());
        s.add(new Scene("Players", "Inventory name tag, third person only", PLAYERS,
                "Show Your Own Name Tag is Third Person: no name tag appears on the inventory model, and yours shows in third person when you close it.",
                () -> ScaleMeConfig.showOwnNameTag = ScaleMeConfig.OwnNameTag.THIRD_PERSON).camera(BACK).inventory());
        s.add(new Scene("Players", "Other players", PLAYERS,
                "Notch is twice as tall, with the name tag above the head. The NPC is normal.",
                () -> ScaleMeConfig.othersScale = 2.0F));
        // Moving players are what culling and name tag placement get wrong first, so one walks right up to you.
        s.add(new Scene("Players", "Other player walks up", PLAYERS,
                "Other Players' Size is 2: Notch walks up to you and back, twice as tall the whole way, his tag just above his head.",
                () -> ScaleMeConfig.othersScale = 2.0F)
                .script(move("Notch", 0, -4, 60, "Notch walks toward you: still twice as tall, the tag stays above his head"),
                        pause(20, "Close up: nothing clips or flickers"),
                        move("Notch", 0, 4, 60, "And back to his place")));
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
                    ScaleMeConfig.showOwnNameTag = ScaleMeConfig.OwnNameTag.THIRD_PERSON;
                }).camera(BACK));
        s.add(new Scene("Players", "Override: name", PLAYER_OVERRIDES,
                "Technoblade, on the left, is twice as tall with a twice-as-large tag above his head. The NPC and Grian are normal.",
                () -> addPlayer("Techno", 2.0F, 2.0F, new PlayerOverride.Entry("technoblade"))));
        s.add(new Scene("Players", "Override: regex", PLAYER_OVERRIDES,
                "Grian, on the right, is half size, matched by the regex ^gri. Technoblade and the NPC are normal.",
                () -> addPlayer("Gri", 0.5F, 1.0F, PlayerOverride.Entry.regex("^gri"))));
        s.add(new Scene("Players", "Override: NPC label", PLAYER_OVERRIDES,
                "The NPC in the middle, labelled Banker and CLICK, is two and a half times as tall, with both labels "
                        + "above its head. The two players are normal.",
                () -> addPlayer("Banker", 2.5F, 1.0F, new PlayerOverride.Entry("Banker"))));
        s.add(new Scene("Players", "Override: label tag size", PLAYER_OVERRIDES,
                "The NPC is normal size, but its Banker and CLICK labels are twice as large. Nothing else changes.",
                () -> addPlayer("Banker", 1.0F, 2.0F, new PlayerOverride.Entry("banker"))));
        s.add(new Scene("Players", "Override: list order", PLAYER_OVERRIDES,
                "Two overrides name Technoblade; the first (small) wins, so he is half size, not three times as tall.", () -> {
                    addPlayer("Small", 0.5F, 1.0F, new PlayerOverride.Entry("Technoblade"));
                    addPlayer("Huge", 3.0F, 1.0F, new PlayerOverride.Entry("Technoblade"));
                }));
        s.add(new Scene("Players", "Override: beats slider", PLAYER_OVERRIDES,
                "Other Players' Size is 2, but Technoblade's override keeps him normal size. Grian is twice as tall.", () -> {
                    ScaleMeConfig.othersScale = 2.0F;
                    addPlayer("Techno", 1.0F, 1.0F, new PlayerOverride.Entry("Technoblade"));
                }));
        s.add(new Scene("Players", "Override: switched off", PLAYER_OVERRIDES,
                "The Techno override is off, so everyone is normal.",
                () -> addPlayer("Techno", 2.0F, 2.0F, new PlayerOverride.Entry("Technoblade")).enabled = false));
        s.add(new Scene("Players", "Override: hide", PLAYER_OVERRIDES,
                "Technoblade is gone, and so is the NPC with its Banker and CLICK labels. Grian is normal.", () -> {
                    addPlayer("Techno", 1.0F, 1.0F, new PlayerOverride.Entry("Technoblade")).visibility = OverrideVisibility.HIDE;
                    addPlayer("Banker", 1.0F, 1.0F, new PlayerOverride.Entry("banker")).visibility = OverrideVisibility.HIDE;
                }));
        s.add(new Scene("Players", "Override: always show", PLAYER_OVERRIDES,
                "Hide Other Players is on, but Grian is set to Always Show: Technoblade is gone, Grian and the NPC are visible.", () -> {
                    ScaleMeConfig.hideOtherPlayersMode = ScaleMeConfig.HideOtherPlayers.EVERYWHERE;
                    addPlayer("Friends", 1.0F, 1.0F, new PlayerOverride.Entry("Grian")).visibility = OverrideVisibility.ALWAYS_SHOW;
                }));
        s.add(new Scene("Players", "Override: highlight", PLAYER_OVERRIDES,
                "Technoblade has a green outline (off-Hypixel). Grian and the NPC have no outline.", () -> {
                    PlayerOverride techno = addPlayer("Techno", 1.0F, 1.0F, new PlayerOverride.Entry("Technoblade"));
                    techno.highlight = true;
                    techno.highlightColor = "#55FF55";
                    PlayerOverrides.changed();
                }));
        s.add(new Scene("Players", "Override: share code", PLAYER_OVERRIDES,
                "A Techno override (×2) was copied as a code, deleted and pasted back: Technoblade is twice as tall. The log "
                        + "has no SMOKE PROBLEM lines.", () -> {
                    PlayerOverride techno = addPlayer("Techno", 2.0F, 2.0F, new PlayerOverride.Entry("Technoblade"));
                    String code = ShareCode.encode(OverrideLists.PLAYERS, PlayerOverrides.all());
                    if (!code.startsWith("ScaleMe[Players]:")) TestSmoke.problem("share code: a player code starts {}", code.substring(0, 20));
                    PlayerOverrides.list().delete(techno);
                    pasteCode(code);
                    if (!MobOverrides.all().isEmpty()) TestSmoke.problem("share code: a player code added entity overrides");
                    expectCodeError(code.substring(0, code.length() / 2), "damaged", "half a code");
                }));

        // Live settings menu scenes, which exist from 1.21.10.
        //? if >=1.21.10 {
        s.add(new Scene("Players", "Menu: player override list", PLAYER_OVERRIDES,
                "Size tab with Player Overrides open: a back arrow and the title Player Overrides, a one-line note, a Techno row "
                        + "with a player head and ON, a Banker row with ON, and New Player Override. The Size tab has no dot. "
                        + "The preview shows Steve and the NPC. Press the back arrow: the Size tab's settings again.", () -> {
                    addPlayer("Techno", 2.0F, 1.5F, new PlayerOverride.Entry("Technoblade"));
                    addPlayer("Banker", 2.5F, 1.0F, new PlayerOverride.Entry("Banker"));
                    ScaleMeState.session().openList = OverrideKind.PLAYERS;
                }).menu(0));
        s.add(new Scene("Players", "Menu: player override page", PLAYER_OVERRIDES,
                "The Techno override is open: back arrow, name box and ON; Applies To has a box reading Technoblade and a box "
                        + "reading ^gri with a yellow .*; + Looked At / + Name; Size with Player Size 2.00× and Name Tag Size 1.50×; "
                        + "Delete Override. The preview shows one player named Technoblade, ×2.00, with a large tag.", () -> {
                    ScaleMeState.session().openList = OverrideKind.PLAYERS;
                    ScaleMeState.session().openPlayerOverride = addPlayer("Techno", 2.0F, 1.5F,
                            new PlayerOverride.Entry("Technoblade"), PlayerOverride.Entry.regex("^gri"));
                }).menu(0));
        s.add(new Scene("Players", "Menu: player override held items", PLAYER_OVERRIDES,
                "The Techno override is open with Held Item Size 2.00: the Technoblade preview holds an iron sword and a "
                        + "shield, both twice their normal size.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeState.session().openList = OverrideKind.PLAYERS;
                    PlayerOverride techno = addPlayer("Techno", 1.0F, 1.0F, new PlayerOverride.Entry("Technoblade"));
                    techno.heldItemScale = 2.0F;
                    ScaleMeState.session().openPlayerOverride = techno;
                }).menu(0));
        s.add(new Scene("Players", "Menu: hidden player override", PLAYER_OVERRIDES,
                "The Techno override is open with Visibility: Hide. Under the Technoblade preview the label reads Hidden in game "
                        + "in gold, in place of its size.", () -> {
                    ScaleMeState.session().openList = OverrideKind.PLAYERS;
                    PlayerOverride techno = addPlayer("Techno", 2.0F, 1.0F, new PlayerOverride.Entry("Technoblade"));
                    techno.visibility = OverrideVisibility.HIDE;
                    ScaleMeState.session().openPlayerOverride = techno;
                }).menu(0));
        s.add(new Scene("Players", "Menu: looked at remembered", PLAYER_OVERRIDES,
                "The Techno override is open and nobody needs to be in view: + Looked At is clickable and its tooltip says it "
                        + "adds Grian, the last player you looked at. Clicking it adds a Grian box.", () -> {
                    ScaleMeState.session().openList = OverrideKind.PLAYERS;
                    ScaleMeState.session().openPlayerOverride = addPlayer("Techno", 2.0F, 1.0F, new PlayerOverride.Entry("Technoblade"));
                }).menu(0).menuOpened(() -> {
                    TestMenu.setLookedAt("Grian", null);
                    TestMenu.rebuild();
                }));
        //?}
    }
}
