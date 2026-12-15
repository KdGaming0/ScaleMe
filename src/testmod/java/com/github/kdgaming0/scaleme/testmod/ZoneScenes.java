package com.github.kdgaming0.scaleme.testmod;

//? if >=1.21.9 {
import com.github.kdgaming0.scaleme.config.override.MobOverride;
import com.github.kdgaming0.scaleme.config.override.MobOverrides;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.ShareCode;
import com.github.kdgaming0.scaleme.config.override.OverrideLists;
import com.github.kdgaming0.scaleme.config.override.PlayerOverrides;
import com.github.kdgaming0.scaleme.util.HypixelLocation;
import com.github.kdgaming0.scaleme.util.HypixelParty;
import com.github.kdgaming0.scaleme.util.PlayerScales;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.Steps.*;
import static com.github.kdgaming0.scaleme.testmod.TestStations.*;
import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

// Hypixel limits per zone, faked without a server (1.21.9 and newer).
final class ZoneScenes {
    private ZoneScenes() {}

    // Fakes Hypixel's party answer with Dream in it or not, and checks the override follows.
    private static void party(Minecraft client, boolean inParty) {
        if (client.level == null) return;
        for (Player player : client.level.players()) {
            if (!player.getName().getString().equals("Dream")) continue;
            HypixelParty.onPartyInfo(inParty, inParty ? List.of(player.getUUID()) : List.of());
            if ((PlayerScales.overrideFor(player) != null) != inParty)
                TestSmoke.problem("party: Dream {} the My Party override", inParty ? "doesn't get" : "keeps");
        }
    }

    static void add(List<Scene> s) {
        Runnable everythingChanged = () -> {
            ScaleMeConfig.othersScale = 2.0F;
            ScaleMeConfig.npcScale = 2.0F;
            ScaleMeConfig.droppedItemScale = 3.0F;
            ScaleMeConfig.nameTagScale = 2.0F;
        };

        s.add(new Scene("Hypixel zones", "My Party override", ZONES,
                "A My Party override (×2), passed through a share code, and a party faked with Dream in it: Dream is "
                        + "twice as tall, the NPC normal. Then Dream leaves the party: normal size again.", () -> {
                    PlayerOverride party = addPlayer("Party", 2.0F, 1.0F, PlayerOverride.Entry.party());
                    String code = ShareCode.encode(OverrideLists.PLAYERS, PlayerOverrides.all());
                    PlayerOverrides.list().delete(party);
                    pasteCode(code);
                    if (PlayerOverrides.all().size() != 1 || !PlayerOverrides.list().has(PlayerOverrides.all().get(0), PlayerOverride.Entry.party()))
                        TestSmoke.problem("party: My Party didn't come back from a share code");
                })
                .zone(HypixelLocation.Zone.OPEN)
                .script(run(40, "Dream is in your party: twice as tall", client -> party(client, true)),
                        run(40, "Dream left the party: normal size", client -> party(client, false))));
        s.add(new Scene("Hypixel zones", "Hide on chosen island", ZONES,
                "On SkyBlock's Dungeon Hub, where hiding is switched on: Dream is gone, the NPC is visible.", () -> {
                    ScaleMeConfig.hideOtherPlayersMode = ScaleMeConfig.HideOtherPlayers.EVERYWHERE;
                    ScaleMeConfig.hideOnlyInChosenAreas = true;
                    ScaleMeConfig.hideInSkyblockAreas = List.of("Dungeon Hub");
                }).skyblockArea("Dungeon Hub"));
        s.add(new Scene("Hypixel zones", "Hide on other island", ZONES,
                "On SkyBlock's Hub, while hiding is only switched on for the Dungeon Hub: Dream and the NPC are visible.", () -> {
                    ScaleMeConfig.hideOtherPlayersMode = ScaleMeConfig.HideOtherPlayers.EVERYWHERE;
                    ScaleMeConfig.hideOnlyInChosenAreas = true;
                    ScaleMeConfig.hideInSkyblockAreas = List.of("Dungeon Hub");
                }).skyblockArea("Hub"));
        s.add(new Scene("Hypixel zones", "Lobby / SkyBlock", ZONES,
                "No limits: Dream and the NPC are twice as tall, the item is three times as large, tags are large. No chat notice.",
                everythingChanged).zone(HypixelLocation.Zone.OPEN));
        s.add(new Scene("Hypixel zones", "Minigame", ZONES,
                "Dream, the NPC, the item and all tags are normal. A chat notice with a hide link appears.",
                everythingChanged).zone(HypixelLocation.Zone.MINIGAME));
        s.add(new Scene("Hypixel zones", "Other entities in a minigame", OTHER_ENTITIES,
                "In a minigame, Other Entities Size (×2) and the arrow override (×3) are ignored: everything is normal size.", () -> {
                    ScaleMeConfig.otherEntityScale = 2.0F;
                    addMob("Arrows", 3.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "arrow"));
                }).zone(HypixelLocation.Zone.MINIGAME));
        s.add(new Scene("Hypixel zones", "Highlight in a dungeon", MOB_LABELS,
                "In a Dungeon, entity highlighting stays active with line-of-sight: the creeper has a green outline.", () -> {
                    MobOverride creeper = addMob("Labelled", 1.0F, new MobOverride.Entry(MobOverride.Type.NAME, "test creeper"));
                    creeper.highlight = true;
                    creeper.highlightColor = "#55FF55";
                    MobOverrides.changed();
                }).zone(HypixelLocation.Zone.DUNGEON));
        s.add(new Scene("Hypixel zones", "Highlight in a minigame", MOB_LABELS,
                "In a minigame, entity highlighting is disabled: no outline on the creeper.", () -> {
                    MobOverride creeper = addMob("Labelled", 1.0F, new MobOverride.Entry(MobOverride.Type.NAME, "test creeper"));
                    creeper.highlight = true;
                    creeper.highlightColor = "#55FF55";
                    MobOverrides.changed();
                }).zone(HypixelLocation.Zone.MINIGAME));
        s.add(new Scene("Hypixel zones", "Player highlight in a lobby", ZONES,
                "In a lobby or SkyBlock, player highlighting stays active with line-of-sight: Dream has a green outline.", () -> {
                    PlayerOverride dream = addPlayer("Dream", 1.0F, 1.0F, new PlayerOverride.Entry("Dream"));
                    dream.highlight = true;
                    dream.highlightColor = "#55FF55";
                    PlayerOverrides.changed();
                }).zone(HypixelLocation.Zone.OPEN));
        s.add(new Scene("Hypixel zones", "Player highlight in a minigame", ZONES,
                "In a minigame, player highlighting is disabled: Dream has no outline.", () -> {
                    PlayerOverride dream = addPlayer("Dream", 1.0F, 1.0F, new PlayerOverride.Entry("Dream"));
                    dream.highlight = true;
                    dream.highlightColor = "#55FF55";
                    PlayerOverrides.changed();
                }).zone(HypixelLocation.Zone.MINIGAME));
        s.add(new Scene("Hypixel zones", "Dungeon, large players", ZONES,
                "Dream is capped to normal size but keeps a large tag. The NPC, its label and the item are normal.",
                everythingChanged).zone(HypixelLocation.Zone.DUNGEON));
        s.add(new Scene("Hypixel zones", "Dungeon, small players", ZONES,
                "Dream stays small, because shrinking is allowed in Dungeons.",
                () -> ScaleMeConfig.othersScale = 0.5F).zone(HypixelLocation.Zone.DUNGEON));
        s.add(new Scene("Hypixel zones", "Camera in a lobby", ZONES,
                "The camera is at the vanilla 4 blocks, as everywhere on Hypixel. A chat notice appears.",
                () -> ScaleMeConfig.thirdPersonDistance = 10.0F).camera(BACK).zone(HypixelLocation.Zone.OPEN));
        s.add(new Scene("Hypixel zones", "Camera in a minigame", ZONES,
                "The camera is at the vanilla 4 blocks. A chat notice appears.",
                () -> ScaleMeConfig.thirdPersonDistance = 10.0F).camera(BACK).zone(HypixelLocation.Zone.MINIGAME));
        s.add(new Scene("Hypixel zones", "Scroll zoom in a minigame", ZONES,
                "The camera is at the vanilla 4 blocks, although it was zoomed out to 10. Alt + scroll still moves it closer. No chat notice.",
                () -> zoom(-12)).camera(BACK).zone(HypixelLocation.Zone.MINIGAME)
                .script(pause(30, "The camera is at the vanilla 4 blocks, although zoomed out to 10"), zoom(-3, "Alt + scroll in: it still moves closer"), run(10, "Zoomed out to 10 again", client -> zoom(-12))));
        s.add(new Scene("Hypixel zones", "Close camera in a dungeon", ZONES,
                "The camera stays 2 blocks back, because a closer camera is allowed.",
                () -> ScaleMeConfig.thirdPersonDistance = 2.0F).camera(BACK).zone(HypixelLocation.Zone.DUNGEON));
        s.add(new Scene("Hypixel zones", "Held items in a minigame", HELD_ITEMS,
                "Held Item Size is 2: only your own sword and shield are bigger. A chat notice appears.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.heldItemSize = 2.0F;
                }).hands("iron_sword", "shield").camera(BACK).zone(HypixelLocation.Zone.MINIGAME));
        s.add(new Scene("Hypixel zones", "Held items in a dungeon", HELD_ITEMS,
                "Held Item Size is 2: yours are bigger, MumboJumbo's are capped to normal, and the NPC's and the husk's are normal.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.heldItemSize = 2.0F;
                }).hands("iron_sword", "shield").camera(BACK).zone(HypixelLocation.Zone.DUNGEON));
        s.add(new Scene("Hypixel zones", "Tag distance in a minigame", NAME_TAGS,
                "Keep Name Tags Readable at Distance is 100% but limited: the far labels shrink like vanilla. A chat notice appears.",
                () -> ScaleMeConfig.nameTagDistanceSize = 100).zone(HypixelLocation.Zone.MINIGAME));
        Runnable overlaysChanged = () -> {
            ScaleMeConfig.fireOverlayLower = 50;
            ScaleMeConfig.fireOverlayOpacity = 30;
            ScaleMeConfig.pumpkinOverlayOpacity = 30;
            ScaleMeConfig.powderSnowOverlayOpacity = 30;
        };
        s.add(new Scene("Hypixel zones", "Overlays in a minigame", ZONES,
                "The pumpkin view and the frost are at full vanilla strength. The fire is still low and faint. A chat notice appears.",
                overlaysChanged).onFire().frozen().head("carved_pumpkin").zone(HypixelLocation.Zone.MINIGAME));
        s.add(new Scene("Hypixel zones", "Overlays in a dungeon", ZONES,
                "No overlay limits: the pumpkin view and the frost are faint, the fire low and faint. No chat notice.",
                overlaysChanged).onFire().frozen().head("carved_pumpkin").zone(HypixelLocation.Zone.DUNGEON));
        s.add(new Scene("Hypixel zones", "Mobs in a lobby", MOBS,
                "No limits: every mob is twice as large.", () -> allMobs(2.0F)).zone(HypixelLocation.Zone.OPEN));
        s.add(new Scene("Hypixel zones", "Mobs in a minigame", MOBS,
                "Every mob is normal size, even with a creeper override. A chat notice with a hide link appears.", () -> {
                    allMobs(2.0F);
                    addMob("Creepers", 3.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "creeper"));
                }).zone(HypixelLocation.Zone.MINIGAME));
        s.add(new Scene("Hypixel zones", "Mobs in a dungeon", MOBS,
                "Every mob is normal size.", () -> allMobs(0.5F)).zone(HypixelLocation.Zone.DUNGEON));
        s.add(new Scene("Hypixel zones", "Own size in a minigame", ZONES,
                "You stay twice as tall, because your own size is never limited.",
                () -> ScaleMeConfig.ownerScale = 2.0F).camera(BACK).zone(HypixelLocation.Zone.MINIGAME));
        Runnable playerOverrides = () -> {
            addPlayer("Techno", 2.0F, 2.0F, new PlayerOverride.Entry("Technoblade"));
            addPlayer("Gri", 0.5F, 1.0F, new PlayerOverride.Entry("Grian"));
            addPlayer("Banker", 2.0F, 2.0F, new PlayerOverride.Entry("Banker"));
        };
        s.add(new Scene("Hypixel zones", "Player overrides in a minigame", PLAYER_OVERRIDES,
                "Everyone is normal size with normal tags and labels, despite three overrides. A chat notice appears.",
                playerOverrides).zone(HypixelLocation.Zone.MINIGAME));
        s.add(new Scene("Hypixel zones", "Player overrides in a dungeon", PLAYER_OVERRIDES,
                "Technoblade is capped to normal size but keeps a large tag. Grian stays half size. The NPC and its labels are normal.",
                playerOverrides).zone(HypixelLocation.Zone.DUNGEON));
    }
}
//?}
