package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.config.ConfigFiles;
import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ItemOverride;
import com.github.kdgaming0.scaleme.config.ItemOverride.Entry;
import com.github.kdgaming0.scaleme.config.ItemOverride.Type;
import com.github.kdgaming0.scaleme.config.ItemOverrides;
import com.github.kdgaming0.scaleme.config.MobOverride;
import com.github.kdgaming0.scaleme.config.MobOverrides;
import com.github.kdgaming0.scaleme.config.OverrideEntry;
import com.github.kdgaming0.scaleme.config.OverrideList;
import com.github.kdgaming0.scaleme.config.OverrideLists;
import com.github.kdgaming0.scaleme.config.OverrideVisibility;
import com.github.kdgaming0.scaleme.config.PlayerOverride;
import com.github.kdgaming0.scaleme.config.PasteBackup;
import com.github.kdgaming0.scaleme.config.PlayerOverrides;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.ShareCode;
import com.github.kdgaming0.scaleme.config.SharePart;
import com.github.kdgaming0.scaleme.preset.UserHandPreset;
import com.github.kdgaming0.scaleme.preset.UserHandPresets;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.preset.HandPresets;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.OverrideKind;
import com.github.kdgaming0.scaleme.gui.PresetChoice;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ShareChoice;
import com.github.kdgaming0.scaleme.gui.settings.Page;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.gui.settings.SettingsPages;
import com.github.kdgaming0.scaleme.gui.settings.SettingsSnapshot;
import com.github.kdgaming0.scaleme.gui.component.preview.LineupGroup;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import com.github.kdgaming0.scaleme.preview.PreviewHeldItem;
//?}
import com.github.kdgaming0.scaleme.util.HypixelLocation;
import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import static com.github.kdgaming0.scaleme.testmod.TestStations.*;

// The steps of the test, in order. To test a new setting, add a line here. Each scene starts from default
// settings, so it only sets what it is about. Nothing here is saved to the config file.
public final class TestScenes {
    private static final CameraType BACK = CameraType.THIRD_PERSON_BACK;
    private static final CameraType FRONT = CameraType.THIRD_PERSON_FRONT;

    private static final Logger LOGGER = LoggerFactory.getLogger("ScaleMe Test");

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

        s.add(new Scene("Mobs", "Baseline", MOBS,
                "Creeper (Hostile), wolf (Neutral), pig (Passive) and Elder Guardian (Boss) at normal size, each with its tag.", () -> {}));
        s.add(new Scene("Mobs", "Hostile", MOBS,
                "The creeper is twice as tall with its tag above its head and a larger shadow. The others are normal.",
                () -> ScaleMeConfig.hostileMobScale = 2.0F));
        s.add(new Scene("Mobs", "Neutral", MOBS,
                "The wolf is twice as large. The others are normal.",
                () -> ScaleMeConfig.neutralMobScale = 2.0F));
        s.add(new Scene("Mobs", "Passive", MOBS,
                "The pig is twice as large. The others are normal.",
                () -> ScaleMeConfig.passiveMobScale = 2.0F));
        s.add(new Scene("Mobs", "Boss", MOBS,
                "The Elder Guardian is half size, with its tag just above it. The others are normal.",
                () -> ScaleMeConfig.bossMobScale = 0.5F));
        s.add(new Scene("Mobs", "Tags stay put", MOBS,
                "Every mob is twice as large, but the tags stay at normal height, inside the models.", () -> {
                    allMobs(2.0F);
                    ScaleMeConfig.moveNameTagWithScale = false;
                }));
        s.add(new Scene("Mobs", "Type override", MOBS,
                "Hostile Mob Size is 2, but a creeper override makes the creeper three times as tall. The others are normal.", () -> {
                    ScaleMeConfig.hostileMobScale = 2.0F;
                    addMob("Creepers", 3.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "creeper"));
                }));
        s.add(new Scene("Mobs", "Name beats type", MOBS,
                "A pig override (×2) and a name override for \"passive\" (×0.5): the pig is half size.", () -> {
                    addMob("Pigs", 2.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "minecraft:pig"));
                    addMob("Passive name", 0.5F, new MobOverride.Entry(MobOverride.Type.NAME, "passive"));
                }));
        s.add(new Scene("Mobs", "Disabled override", MOBS,
                "A creeper override (×3) is off, so every mob is normal.",
                () -> addMob("Creepers", 3.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "creeper")).enabled = false));
        s.add(new Scene("Mobs", "Mob labels, baseline", MOB_LABELS,
                "Left: a creeper with two floating labels above it. Right: a pig named Zealot Pig. All normal size.", () -> {}));
        s.add(new Scene("Mobs", "Labels follow mob", MOB_LABELS,
                "The creeper is twice as tall and both labels moved up with it, above its head.",
                () -> ScaleMeConfig.hostileMobScale = 2.0F));
        s.add(new Scene("Mobs", "Labels follow small mob", MOB_LABELS,
                "The creeper is half size and both labels moved down, just above its head.",
                () -> ScaleMeConfig.hostileMobScale = 0.5F));
        s.add(new Scene("Mobs", "Override by label", MOB_LABELS,
                "A name override for \"test creeper\" (×2) matches the creeper's floating label: the creeper is twice as tall "
                        + "with its labels above it. The pig is normal.",
                () -> addMob("Labelled", 2.0F, new MobOverride.Entry(MobOverride.Type.NAME, "test creeper"))));
        s.add(new Scene("Mobs", "Override by custom name", MOB_LABELS,
                "A regex name override for ^zealot (×0.5) makes the pig half size. The creeper is normal.", () -> {
                    MobOverride.Entry entry = new MobOverride.Entry(MobOverride.Type.NAME, "^zealot");
                    entry.regex = true;
                    addMob("Zealots", 0.5F, entry);
                }));
        s.add(new Scene("Mobs", "Override: slow regex", MOB_LABELS,
                "A regex override (.*){20}x, which takes too long to match the creeper's label, is turned off without "
                        + "freezing the game. A second override for ^zealot (×0.5) still makes the pig half size.", () -> {
                    MobOverride.Entry slow = new MobOverride.Entry(MobOverride.Type.NAME, "(.*){20}x");
                    slow.regex = true;
                    addMob("Slow", 3.0F, slow);
                    MobOverride.Entry zealot = new MobOverride.Entry(MobOverride.Type.NAME, "^zealot");
                    zealot.regex = true;
                    addMob("Zealots", 0.5F, zealot);
                    if (slow.find("[Lv5] Test Creeper") || !slow.isBroken()) {
                        TestSmoke.problem("slow regex: the match wasn't stopped and marked broken");
                    }
                    MobOverride.Entry tooLong = new MobOverride.Entry(MobOverride.Type.NAME, "a".repeat(OverrideEntry.MAX_LENGTH + 1));
                    tooLong.regex = true;
                    if (!tooLong.isBroken()) TestSmoke.problem("slow regex: a regex over the length limit isn't broken");
                }));
        s.add(new Scene("Mobs", "Override: hide", MOB_LABELS,
                "A hiding override for \"test creeper\" hides the creeper and both of its labels. The pig is visible.",
                () -> addMob("Hidden", 1.0F, new MobOverride.Entry(MobOverride.Type.NAME, "test creeper")).visibility = OverrideVisibility.HIDE));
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
        s.add(new Scene("Mobs", "Dragon, baseline", DRAGON,
                "The Ender Dragon hangs still, ten blocks back, at normal size. In front: a husk on a horse, a pig tied to a fence, "
                        + "and a creeper under four floating labels.", () -> {}));
        s.add(new Scene("Mobs", "Dragon, small", DRAGON,
                "Boss Size 0.5: the Ender Dragon is half size, still in one piece, wings and tail attached.",
                () -> ScaleMeConfig.bossMobScale = 0.5F));
        s.add(new Scene("Mobs", "Rider and lead", DRAGON,
                "Passive Mob Size 3: the horse and pig are three times as large. The husk sits on the horse's back, not inside "
                        + "its body, the lead runs from the fence to the pig's neck, and the pig's riding label sits just above its head.",
                () -> ScaleMeConfig.passiveMobScale = 3.0F));
        s.add(new Scene("Mobs", "Tall label stack", DRAGON,
                "Hostile Mob Size 2: the creeper and husk are twice as tall, and all four labels above the creeper moved up "
                        + "together, evenly spaced.",
                () -> ScaleMeConfig.hostileMobScale = 2.0F));
        s.add(new Scene("Mobs", "Culling", MOBS,
                "Every mob is five times as large and the camera is close: none of them vanish at the screen edges while you look around.",
                () -> allMobs(5.0F)));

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
                () -> ScaleMeConfig.droppedItemsLieFlat = true));

        s.add(new Scene("Culling", "Giant at screen edge", CULLING,
                "Look up and turn slowly sideways until jeb_'s feet leave the screen. The giant and all tags must not pop out while any part is visible.", () -> {
                    ScaleMeConfig.othersScale = 5.0F;
                    ScaleMeConfig.nameTagScale = 3.0F;
                }));
        s.add(new Scene("Culling", "Large held items at screen edge", HELD_ITEMS,
                "Held Item Size is 3. Turn slowly left until MumboJumbo leaves the screen: his sword must not pop out while any part is visible.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.heldItemSize = 3.0F;
                }));
        s.add(new Scene("Culling", "Raised labels at screen edge", CULLING,
                "Look up, then turn slowly sideways until the stands leave the screen. Their wide tags must not pop out while any part is visible.",
                () -> ScaleMeConfig.nameTagScale = 5.0F));

        addHandScenes(s);
        addOverrideScenes(s);
        addShareScenes(s);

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
        s.add(new Scene("View", "Camera far", PLAYERS,
                "The back-view camera is 10 blocks behind you.",
                () -> ScaleMeConfig.thirdPersonDistance = 10.0F).camera(BACK));
        s.add(new Scene("View", "Camera close", PLAYERS,
                "The back-view camera is 2 blocks behind you, closer than vanilla.",
                () -> ScaleMeConfig.thirdPersonDistance = 2.0F).camera(BACK));
        s.add(new Scene("View", "Camera far, wall behind", CAMERA_WALLS,
                "The camera is set to 10 blocks back but stops in front of the wall behind you. No inside of blocks shows.",
                () -> ScaleMeConfig.thirdPersonDistance = 10.0F).camera(BACK));
        s.add(new Scene("View", "Scroll zoom", PLAYERS,
                "The camera starts 10 blocks back: a zoom of 12 steps out from the vanilla 4. Hold Alt and scroll: the "
                        + "camera moves closer or further and the hotbar slot stays. Press F5 twice to come back: 4 blocks again.",
                () -> zoom(-12)).camera(BACK));
        s.add(new Scene("View", "Scroll zoom limits", PLAYERS,
                "The camera is 1 block behind you, the closest Third-Person Camera Distance allows, after scrolling in far past it.",
                () -> zoom(20)).camera(BACK));
        s.add(new Scene("View", "Scroll zoom off", PLAYERS,
                "Alt + Scroll Camera Distance is off: holding Alt and scrolling changes the hotbar slot, and the camera stays 4 blocks back.",
                () -> ScaleMeConfig.scrollZoom = false).camera(BACK));
        s.add(new Scene("View", "Own name tag", PLAYERS,
                "Your name tag shows above you in third person, and is gone in first person.",
                () -> ScaleMeConfig.showOwnNameTag = true).camera(BACK));
        s.add(new Scene("View", "Hide other players", PLAYERS,
                "Notch is gone, while the NPC and you are still visible.",
                () -> ScaleMeConfig.hideOtherPlayersMode = ScaleMeConfig.HideOtherPlayers.EVERYWHERE).camera(BACK));
        s.add(new Scene("View", "Hide players close by", PLAYERS,
                "Hide Other Players is Only Close By, within 10 blocks: Notch, about 7 blocks away, is gone. The NPC is visible.", () -> {
                    ScaleMeConfig.hideOtherPlayersMode = ScaleMeConfig.HideOtherPlayers.WITHIN;
                    ScaleMeConfig.hideOtherPlayersDistance = 10;
                }).camera(BACK));
        s.add(new Scene("View", "Hide players close by, far", PLAYERS,
                "Hide Other Players is Only Close By, within 5 blocks: Notch, about 7 blocks away, is visible.", () -> {
                    ScaleMeConfig.hideOtherPlayersMode = ScaleMeConfig.HideOtherPlayers.WITHIN;
                    ScaleMeConfig.hideOtherPlayersDistance = 5;
                }).camera(BACK));
        s.add(new Scene("View", "Overlays: baseline", PLAYERS,
                "You are burning, frozen and wearing a pumpkin: vanilla fire, frost and pumpkin view.",
                () -> {}).onFire().frozen().head("carved_pumpkin"));
        s.add(new Scene("View", "Fire lowered", PLAYERS,
                "You are burning: the fire is much lower, only its tips show along the bottom of the screen.",
                () -> ScaleMeConfig.fireOverlayLower = 50).onFire());
        s.add(new Scene("View", "Fire out of view", PLAYERS,
                "You are burning but no fire shows on screen.",
                () -> ScaleMeConfig.fireOverlayLower = 100).onFire());
        s.add(new Scene("View", "Fire faded", PLAYERS,
                "You are burning: the fire is at its vanilla height but faint.",
                () -> ScaleMeConfig.fireOverlayOpacity = 30).onFire());
        s.add(new Scene("View", "Pumpkin faded", PLAYERS,
                "You wear a pumpkin: its view is faint, so the stations are easy to see.",
                () -> ScaleMeConfig.pumpkinOverlayOpacity = 30).head("carved_pumpkin"));
        s.add(new Scene("View", "Powder snow faded", PLAYERS,
                "You are frozen: the frost around the screen is faint.",
                () -> ScaleMeConfig.powderSnowOverlayOpacity = 30).frozen());
        s.add(new Scene("View", "Portal: baseline", PLAYERS,
                "The purple nether portal swirl covers the screen at vanilla strength.",
                () -> {}).everyTick(TestOverlays::portal));
        s.add(new Scene("View", "Portal faded", PLAYERS,
                "The purple nether portal swirl is faint.",
                () -> ScaleMeConfig.portalOverlayOpacity = 30).everyTick(TestOverlays::portal));
        // The underwater overlay is faked through the menu preview, which exists from 26.1.
        //? if >=26.1 {
        s.add(new Scene("View", "Underwater: baseline", PLAYERS,
                "The underwater texture (faked, you stay dry) faintly darkens the screen, as in vanilla.",
                () -> {}).everyTick(TestOverlays::underwater));
        s.add(new Scene("View", "Underwater hidden", PLAYERS,
                "No underwater texture: the view looks the same as with no overlay at all.",
                () -> ScaleMeConfig.underwaterOverlayOpacity = 0).everyTick(TestOverlays::underwater));
        //?}
        s.add(new Scene("View", "Spyglass: baseline", PLAYERS,
                "You look through a spyglass: the vanilla black scope ring with solid black edges.",
                () -> {}).hands("spyglass", "air").everyTick(TestOverlays::spyglass));
        s.add(new Scene("View", "Spyglass faded", PLAYERS,
                "You look through a spyglass: the scope ring and the edges around it are faint, the stations show through.",
                () -> ScaleMeConfig.spyglassOverlayOpacity = 30).hands("spyglass", "air").everyTick(TestOverlays::spyglass));
        s.add(new Scene("View", "Totem: baseline", PLAYERS,
                "Every 5 seconds a Totem of Undying pops up and flies around the middle of the screen for 2 seconds, as in vanilla.",
                () -> {}).everyTick(TestOverlays::totem));
        s.add(new Scene("View", "Totem small and lowered", PLAYERS,
                "Every 5 seconds the totem pops up at about half its vanilla size, in the lower half of the screen.",
                () -> {
                    ScaleMeConfig.totemAnimationSize = 50;
                    ScaleMeConfig.totemAnimationHeight = -50;
                }).everyTick(TestOverlays::totem));
        s.add(new Scene("View", "Totem short", PLAYERS,
                "Every 5 seconds the totem pops up at its vanilla size and path but plays faster, gone after about half a second.",
                () -> ScaleMeConfig.totemAnimationDuration = 30).everyTick(TestOverlays::totem));
        s.add(new Scene("View", "Totem big and slow", PLAYERS,
                "Every 5 seconds the totem pops up at twice its vanilla size and plays at half speed, for about 4 seconds.",
                () -> {
                    ScaleMeConfig.totemAnimationSize = 200;
                    ScaleMeConfig.totemAnimationDuration = 200;
                }).everyTick(TestOverlays::totem));
        s.add(new Scene("View", "Totem raised", PLAYERS,
                "Every 5 seconds the totem pops up in the upper half of the screen, at its vanilla size.",
                () -> ScaleMeConfig.totemAnimationHeight = 50).everyTick(TestOverlays::totem));
        s.add(new Scene("View", "Totem pushed off screen", PLAYERS,
                "No totem shows: it plays below the bottom edge of the screen.",
                () -> ScaleMeConfig.totemAnimationHeight = -100).everyTick(TestOverlays::totem));
        s.add(new Scene("View", "Totem hidden", PLAYERS,
                "No totem pops up.",
                () -> ScaleMeConfig.totemAnimationSize = 0).everyTick(TestOverlays::totem));
        s.add(new Scene("View", "Config menu", PLAYERS,
                "Type /scaleme config: the config menu opens with its Size & Name Tags, Hand, View and Hypixel tabs (Hypixel only from 1.21.9). Also check the Mod Menu config button.", () -> {}));

        //? if >=1.21.10 {
        addMenuScenes(s);
        //?}

        // Hypixel code only exists on 1.21.9 and newer.
        //? if >=1.21.9 {
        addZoneScenes(s);
        //?}

        return s;
    }

    // The live settings menu (/scaleme), opened on one page. Settings changed in the menu are not saved by these scenes.
    //? if >=1.21.10 {
    private static void addMenuScenes(List<Scene> s) {
        s.add(new Scene("Menu", "Size: players", PLAYERS,
                "Settings on the left under the tabs Size / Name Tags / Hand / View, no tab marked with a dot. Reset Page and "
                        + "Cancel fit their text and Done takes the rest of the footer. Click Name Tags: the Floating Text group "
                        + "shows; click Size: Players again. Group buttons Players / Floating Text / Mobs / Items on top, Players selected. "
                        + "You, Player and NPC stand on one floor line with their name tags and reach the dashed Normal size line. "
                        + "Every ↺ button is greyed out.",
                () -> {}).menu(0));
        s.add(new Scene("Menu", "Preview hook warning", PLAYERS,
                "As Size: players, plus a red ⚠ in the preview's top right corner. Hovering it shows a tooltip saying another "
                        + "mod changes how parts of this preview are drawn and that your settings still work.",
                () -> TestConfig.forceHookOff(MenuPreview.VIEW_HOOK, true)).menu(0));
        s.add(new Scene("Menu", "Size: players changed", PLAYERS,
                "You are twice as tall, Player is half size, the NPC three times as tall. The lineup zooms out so the NPC "
                        + "and its tag fit, ×2.00, ×0.50 and ×3.00 show under the labels, and the three scale ↺ buttons are active.", () -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    ScaleMeConfig.othersScale = 0.5F;
                    ScaleMeConfig.npcScale = 3.0F;
                }).menu(0));
        s.add(new Scene("Menu", "Name Tags: labels and mobs", PLAYERS,
                "Name Tags tab, Floating Text selected: NPC, Floating Text and Pig. The pig's tag is twice as large, the floating text three times. "
                        + "Passive Mob Size is 3, but the pig itself stays normal size here.", () -> {
                    ScaleMeConfig.passiveMobScale = 3.0F;
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.otherNameTagScale = 2.0F;
                    ScaleMeConfig.armorStandNameTagScale = 3.0F;
                    ScaleMeState.session().lineupGroup = LineupGroup.LABELS;
                }).menu(1));
        s.add(new Scene("Menu", "Size: items", PLAYERS,
                "Items selected: an apple, an iron sword and a grass block, twice as large and resting still on the floor, "
                        + "with ×2.00 under each and a dashed Normal size line at half their height.", () -> {
                    ScaleMeConfig.droppedItemScale = 2.0F;
                    ScaleMeState.session().lineupGroup = LineupGroup.ITEMS;
                }).menu(0));
        s.add(new Scene("Menu", "Size: override links", PLAYERS,
                "Size tab scrolled to the bottom: an Overrides section with Player Overrides (1) › and Entity Overrides (0) ›, "
                        + "neither with a dot. Hovering one shows a one-line tooltip. Click Player Overrides: its list opens in "
                        + "the Size tab. Press the back arrow: the Size tab again, still scrolled to the bottom.",
                () -> addPlayer("Techno", 2.0F, 1.5F, new PlayerOverride.Entry("Technoblade")))
                .menu(0).menuOpened(TestMenu::scrollToBottom));
        s.add(new Scene("Menu", "Size: changes marked", PLAYERS,
                "Your Size was set to 2 and a player override added after the menu opened: the Size tab has a small gold "
                        + "dot after its title and the other tabs none, Done is the widest footer button and reads "
                        + "Done (2 changed), or Done (2) when it is narrow, with a tooltip saying it saves 2 changes, and at the bottom Player Overrides (1) has a gold dot.",
                () -> {}).menu(0).menuOpened(() -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    addPlayer("Techno", 2.0F, 1.5F, new PlayerOverride.Entry("Technoblade"));
                    TestMenu.rebuild();
                    TestMenu.scrollToBottom();
                }));
        s.add(new Scene("Menu", "Size: other entities", PLAYERS,
                "Group buttons Players / Floating Text / Mobs / Items / Other, Other selected: an oak boat, a minecart and an arrow, "
                        + "turned side-on, each twice as large with ×2.00 under it. Hover Other Entities Size: the Other frames "
                        + "light up. The Name Tags tab has no Other button.", () -> {
                    ScaleMeConfig.otherEntityScale = 2.0F;
                    ScaleMeState.session().lineupGroup = LineupGroup.OTHER;
                }).menu(0));
        s.add(new Scene("Menu", "Size: bobbing on hover", PLAYERS,
                "Items selected: the apple, iron sword and grass block rest still on the floor line, spinning in place. Hover "
                        + "Bob Dropped Items: they bob up from the floor and back; move off it and they rest again. Turn it off "
                        + "and hover it: they stay still.",
                () -> ScaleMeState.session().lineupGroup = LineupGroup.ITEMS).menu(0));
        s.add(new Scene("Menu", "Cancel asks first", PLAYERS,
                "Your Size was changed after the menu opened, so Done counts 1. Click Cancel: a prompt asks to discard the "
                        + "changes, with Discard Changes and Keep Editing. Keep Editing returns to the menu with the change kept.",
                () -> {}).menu(0).menuOpened(() -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    TestMenu.rebuild();
                }));
        s.add(new Scene("Mobs", "Menu: size tab", MOBS,
                "Group buttons Players / Floating Text / Mobs / Items, Mobs selected: Hostile, Neutral, Passive and Boss. The zombie is "
                        + "twice as tall with ×2.00 under it, the Wither half size with ×0.50. The Mobs and Entities section has five sliders.", () -> {
                    ScaleMeConfig.hostileMobScale = 2.0F;
                    ScaleMeConfig.bossMobScale = 0.5F;
                    ScaleMeState.session().lineupGroup = LineupGroup.MOBS;
                }).menu(0));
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
        s.add(new Scene("Mobs", "Menu: mob override list", MOBS,
                "Size tab with Entity Overrides open, Custom Hand off: a back arrow and the title Entity Overrides, a "
                        + "Zombies row with a zombie egg and ON, and New Entity Override. Nothing is greyed out. "
                        + "The preview shows the four lineup mobs, the zombie three times as tall.", () -> {
                    addMob("Zombies", 3.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "minecraft:zombie"));
                    ScaleMeState.session().openList = OverrideKind.MOBS;
                }).menu(0));
        s.add(new Scene("Mobs", "Menu: mob override page", MOBS,
                "The Big override is open: back arrow, name box and ON; Applies To lists Zombie and Pig with egg icons and a "
                        + "name box reading zealot; + Looked At / + Type / + Name; Size with Entity Size 2.50×; Delete Override. "
                        + "The preview shows a zombie and a pig, both ×2.50.", () -> {
                    ScaleMeState.session().openList = OverrideKind.MOBS;
                    ScaleMeState.session().openMobOverride = addMob("Big", 2.5F, new MobOverride.Entry(MobOverride.Type.TYPE, "minecraft:zombie"),
                            new MobOverride.Entry(MobOverride.Type.TYPE, "minecraft:pig"), new MobOverride.Entry(MobOverride.Type.NAME, "zealot"));
                }).menu(0));
        s.add(new Scene("Mobs", "Menu: mob override off", MOBS,
                "The Big override is open and OFF, and a Zombies override (×0.5) is on. The preview still shows the zombie "
                        + "×2.50, the open override's size.", () -> {
                    addMob("Zombies", 0.5F, new MobOverride.Entry(MobOverride.Type.TYPE, "minecraft:zombie"));
                    ScaleMeState.session().openList = OverrideKind.MOBS;
                    MobOverride big = addMob("Big", 2.5F, new MobOverride.Entry(MobOverride.Type.TYPE, "minecraft:zombie"));
                    big.enabled = false;
                    ScaleMeState.session().openMobOverride = big;
                }).menu(0));
        s.add(new Scene("Mobs", "Menu: name-only override", MOBS,
                "The Named override is open with only a name entry. The preview shows the four lineup mobs, all ×2.50.", () -> {
                    ScaleMeState.session().openList = OverrideKind.MOBS;
                    ScaleMeState.session().openMobOverride = addMob("Named", 2.5F, new MobOverride.Entry(MobOverride.Type.NAME, "zealot"));
                }).menu(0));
        s.add(new Scene("Mobs", "Menu: mob override held items", MOBS,
                "Custom Hand is off and the Big override has Held Item Size 2.00: the zombie holds an iron sword and a shield at "
                        + "their normal size, the pig holds nothing, and the hint says Held Item Size needs Custom Hand.", () -> {
                    ScaleMeState.session().openList = OverrideKind.MOBS;
                    MobOverride big = addMob("Big", 1.5F, new MobOverride.Entry(MobOverride.Type.TYPE, "minecraft:zombie"),
                            new MobOverride.Entry(MobOverride.Type.TYPE, "minecraft:pig"));
                    big.heldItemScale = 2.0F;
                    ScaleMeState.session().openMobOverride = big;
                }).menu(0));
        s.add(new Scene("Mobs", "Menu: boat override", MOBS,
                "The Boats override is open: the preview shows an oak boat and a minecart, side-on, both ×2.50.", () -> {
                    ScaleMeState.session().openList = OverrideKind.MOBS;
                    ScaleMeState.session().openMobOverride = addMob("Boats", 2.5F,
                            new MobOverride.Entry(MobOverride.Type.TYPE, "minecraft:oak_boat"),
                            new MobOverride.Entry(MobOverride.Type.TYPE, "minecraft:minecart"));
                }).menu(0));
        s.add(new Scene("Mobs", "Menu: nothing looked at", MOBS,
                "The Big override is open and nothing has been looked at: + Looked At is greyed out and its tooltip says to look "
                        + "at a mob or entity in the world first.", () -> {
                    ScaleMeState.session().openList = OverrideKind.MOBS;
                    ScaleMeState.session().openMobOverride = addMob("Big", 2.5F, new MobOverride.Entry(MobOverride.Type.TYPE, "minecraft:zombie"));
                }).menu(0).menuOpened(() -> {
                    TestMenu.setLookedAt(null, null);
                    TestMenu.rebuild();
                }));
        s.add(new Scene("Mobs", "Menu: type picker", MOBS,
                "The Big override is open with the type picker showing: a tray of spawn eggs in rows of six. The zombie egg has "
                        + "a gold check mark.", () -> {
                    ScaleMeState.session().openList = OverrideKind.MOBS;
                    ScaleMeState.session().openMobOverride = addMob("Big", 2.5F, new MobOverride.Entry(MobOverride.Type.TYPE, "minecraft:zombie"));
                    ScaleMeState.session().groupPickerOpen = true;
                }).menu(0));
        s.add(new Scene("Menu", "Hand: custom hand off", PLAYERS,
                "Auto Swing / Swing Main / Swing Off on top, none cut short. The hint below asks to turn on Custom Hand, wrapped "
                        + "onto a second line if it doesn't fit; the panel starts at General with no note above it. "
                        + "The view is centred on the area right of the panel: sword and shield both fully visible, crosshair in its middle.",
                () -> {}).hands("iron_sword", "shield").menu(2));
        s.add(new Scene("Menu", "Hand: changed", PLAYERS,
                "The sword is larger and moved outward, the shield smaller and lower; both are fully visible beside the panel.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemSize = 1.5F;
                    ScaleMeConfig.mainItemX = 0.3F;
                    ScaleMeConfig.offHandSamePosition = false;
                    ScaleMeConfig.offItemSize = 0.7F;
                    ScaleMeConfig.offItemY = -0.2F;
                }).hands("iron_sword", "shield").menu(2));
        s.add(new Scene("Menu", "Hand: third-person items", PLAYERS,
                "Third Person is selected above the item rows, with no Create Override button. Below them, You, Player, NPC and Mob each hold the preset "
                        + "Diamond Pickaxe and Shield: yours half size, the player's twice, the NPC's three times, the "
                        + "zombie's one and a half times. The Mob frame is highlighted.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.splitHeldItemSize = true;
                    ScaleMeConfig.ownerHeldItemSize = 0.5F;
                    ScaleMeConfig.othersHeldItemSize = 2.0F;
                    ScaleMeConfig.npcHeldItemSize = 3.0F;
                    ScaleMeConfig.mobHeldItemSize = 1.5F;
                    ScaleMeState.session().heldItemView = true;
                    PreviewHeldItem.setSlot(1);
                }).hands("iron_sword", "shield").menu(2).menuOpened(() -> ScaleMeState.session().setTarget(PreviewTarget.HOSTILE_MOB)));
        s.add(new Scene("Menu", "Hand: next item", PLAYERS,
                "Items: Your Hotbar. The Main row shows Empty Hand, your hand is empty, and the hotbar highlight is on "
                        + "slot 2, while the real slot 1 still holds the sword. The HUD is centred beside the panel.",
                () -> {
                    ScaleMeState.session().presetItems = false;
                    PreviewHeldItem.setSlot(1);
                }).hands("iron_sword", "shield").menu(2));
        s.add(new Scene("Menu", "Hand: preset items", PLAYERS,
                "Items: Preset. The hotbar shows sword, pickaxe, bow, crossbow, trident, spear, grass block, apple and "
                        + "an empty slot, with slot 2 highlighted. Main row and hand: Diamond Pickaxe; Off row and off-hand: "
                        + "Shield. No vignette in the preview.",
                () -> PreviewHeldItem.setSlot(1)).hands("iron_sword", "shield").menu(2));
        s.add(new Scene("Menu", "Hand: off-hand picked", PLAYERS,
                "Items: Preset. The Off row, the off-hand and the hotbar's off-hand slot show a Grass Block; the main "
                        + "hand shows the Iron Sword from preset slot 1.",
                () -> {
                    PreviewHeldItem.setSlot(0);
                    PreviewHeldItem.setOffHandSlot(6);
                }).hands("iron_sword", "shield").menu(2));
        s.add(new Scene("Menu", "Hand: panel on the right", PLAYERS,
                "Same as the baseline hands, but the panel is on the right and the view is centred in the area left of it.",
                () -> ScaleMeState.session().panelOnRight = true).hands("iron_sword", "shield").menu(2));
        // MidnightLib reloads the config file when its menu opens, so these scenes only show the defaults.
        s.add(new Scene("Menu", "Classic menu: hand tab", PLAYERS,
                "/scaleme config on the Hand tab with defaults: every row below Custom Hand is greyed out, and the "
                        + "Off-Hand size, position and rotation rows are hidden because Mirror is on.",
                () -> {}).classicMenu(1));
        s.add(new Scene("Menu", "View page", PLAYERS,
                "Back view centred beside the panel, crosshair in the middle of that area, your name tag above you. "
                        + "First Person / Back View / Front View buttons on top, Back View pressed in.",
                () -> {
                    ScaleMeConfig.thirdPersonCrosshair = ScaleMeConfig.ThirdPersonCrosshair.BOTH;
                    ScaleMeConfig.showOwnNameTag = true;
                }).menu(3));
        s.add(new Scene("Menu", "View page: hovered row", PLAYERS,
                "Opens in First Person. Hover Third-Person Camera Distance: Back View, 8 blocks back. Press First Person and hover "
                        + "it again: Back View again. Press Front View and hover it: stays in Front View. "
                        + "Hover Crosshair in Third Person: Back View.",
                () -> {
                    ScaleMeConfig.thirdPersonDistance = 8.0F;
                    ScaleMeState.session().viewCamera = CameraType.FIRST_PERSON;
                }).menu(3));
        s.add(new Scene("Menu", "View page: setting turned off", PLAYERS,
                "Fire Overlay Opacity is treated as turned off by another mod. Hover it: its tooltip ends with an orange ⚠ note "
                        + "saying another mod changes that part of the game. It can still be changed. Lower Fire Overlay's "
                        + "tooltip has no note.",
                () -> {}).menu(3).hookOff(HookFeatures.FIRE_OVERLAY_OPACITY));
        // The overlays can only be shown in the preview from 26.1.
        //? if >=26.1 {
        s.add(new Scene("Menu", "View page: overlay preview", PLAYERS,
                "As if the Powder Snow row were hovered: faint frost shows in the preview, although you are not frozen. "
                        + "Hover the fire rows: the view switches to First Person and low, faint fire shows. Hover the "
                        + "pumpkin row: a faint pumpkin view. Hover any other row: the overlay goes away.",
                () -> {
                    ScaleMeConfig.fireOverlayLower = 50;
                    ScaleMeConfig.fireOverlayOpacity = 50;
                    ScaleMeConfig.pumpkinOverlayOpacity = 50;
                    ScaleMeConfig.powderSnowOverlayOpacity = 50;
                }).menu(3).menuOpened(() -> ScaleMeState.session().setTarget(PreviewTarget.POWDER_SNOW_OVERLAY)));
        s.add(new Scene("Menu", "View page: totem and overlay preview", PLAYERS,
                "As if a totem row were hovered: a small, lowered totem pops up again and again inside the preview. "
                        + "Hover the portal row: a faint purple swirl. Underwater: a faint dark texture in First Person. "
                        + "Spyglass: a faint scope ring in First Person. Hover any other row: the totem and overlay go away.",
                () -> {
                    ScaleMeConfig.portalOverlayOpacity = 50;
                    ScaleMeConfig.underwaterOverlayOpacity = 50;
                    ScaleMeConfig.spyglassOverlayOpacity = 50;
                    ScaleMeConfig.totemAnimationSize = 50;
                    ScaleMeConfig.totemAnimationHeight = -50;
                }).menu(3).menuOpened(() -> ScaleMeState.session().setTarget(PreviewTarget.TOTEM_ANIMATION))
                .everyTick(TestOverlays::totem));
        //?}
    }
    //?}

    // First-person hand scenes. Each one turns on the custom hand settings, apart from the vanilla comparisons.
    // Spear and swing style scenes only exist where the game has them (1.21.11 and newer).
    private static void addHandScenes(List<Scene> s) {
        String sword = "iron_sword";
        //? if >=1.21.11
        String spear = "iron_spear";
        String shield = "shield";
        String stone = "stone";
        String pickaxe = "iron_pickaxe";

        // Position
        s.add(new Scene("Hand", "Baseline", PLAYERS,
                "Sword in the right hand, shield in the left, both in the vanilla spot. Click: a normal vanilla swing.",
                () -> {}).hands(sword, shield));
        s.add(new Scene("Hand", "Custom hand off", PLAYERS,
                "Every hand setting is changed but Custom Hand is off: everything looks and swings exactly like the baseline.", () -> {
                    ScaleMeConfig.handFov = 40;
                    ScaleMeConfig.mainItemSize = 2.0F;
                    ScaleMeConfig.mainItemX = 0.5F;
                    ScaleMeConfig.mainItemRoll = 90.0F;
                    ScaleMeConfig.mainSwingSpeed = 0;
                    ScaleMeConfig.handSway = 0;
                    ScaleMeConfig.handBobbing = false;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Hide off-hand item", PLAYERS,
                "Only the sword shows. Hold right click: the shield appears while you block and goes away when you let go.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.hideOffHandItem = true;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Hide off-hand item, Custom Hand off", PLAYERS,
                "Hide Off-Hand Item is on but Custom Hand is off: the sword and the shield both show.",
                () -> ScaleMeConfig.hideOffHandItem = true).hands(sword, shield));
        s.add(new Scene("Hand", "Hide off-hand food", PLAYERS,
                "The sword shows and the bread doesn't. Hold right click to eat: the bread shows while you eat.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.hideOffHandItem = true;
                }).hands(sword, "bread"));
        s.add(new Scene("Hand", "Item size and sideways", PLAYERS,
                "The sword and the shield are both larger and moved outward, mirrored.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemSize = 1.5F;
                    ScaleMeConfig.mainItemX = 0.3F;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Item height and depth", PLAYERS,
                "The sword and the shield both sit higher and further from you than in the baseline.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemY = 0.3F;
                    ScaleMeConfig.mainItemZ = 0.4F;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Item rotation", PLAYERS,
                "The sword is tilted forward, turned and rolled. The shield is turned the mirrored way.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemPitch = 30.0F;
                    ScaleMeConfig.mainItemYaw = 45.0F;
                    ScaleMeConfig.mainItemRoll = 45.0F;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Separate off-hand position", PLAYERS,
                "The sword is in the vanilla spot. The shield is half size, lower and rolled.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.offHandSamePosition = false;
                    ScaleMeConfig.offItemSize = 0.5F;
                    ScaleMeConfig.offItemY = -0.2F;
                    ScaleMeConfig.offItemRoll = 45.0F;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Vanilla position while using", PLAYERS,
                "The shield is moved up. Hold right-click: the shield blocks from its vanilla spot, and goes back up when you let go.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemY = 0.3F;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Keep position while using", PLAYERS,
                "The shield is moved up. Hold right-click: the shield blocks from the moved-up spot.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemY = 0.3F;
                    ScaleMeConfig.keepItemTransformWhileUsing = true;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Empty hand", PLAYERS,
                "Your bare right arm is larger than vanilla, higher and closer to the middle of the screen.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.emptyHandSize = 1.5F;
                    ScaleMeConfig.emptyHandX = -0.2F;
                    ScaleMeConfig.emptyHandY = 0.2F;
                }));
        s.add(new Scene("Hand", "Empty hand hidden", PLAYERS,
                "Your main hand is empty and no arm shows in first person.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.hideEmptyHand = true;
                }));
        s.add(new Scene("Hand", "Empty hand hidden, map", PLAYERS,
                "Hide Empty Hand is on, but you hold a map: both arms holding it still show.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.hideEmptyHand = true;
                }).hands("filled_map", "air"));
        s.add(new Scene("Hand", "Hand field of view", PLAYERS,
                "The sword and shield look zoomed in compared with the baseline. The world view is unchanged.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.handFov = 40;
                }).hands(sword, shield));

        // Dips
        s.add(new Scene("Hand", "No equip dip", PLAYERS,
                "Scroll the hotbar: the sword appears and disappears with no dip.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainEquipAnimation = 0;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "No dip on attack cooldown", PLAYERS,
                "Click: the sword swings but doesn't dip down afterwards while the attack recharges.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.lowerOnAttackCooldown = false;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "No dip after use", PLAYERS,
                "Right-click the floor with the stone in your right hand: it is placed and the hand doesn't dip.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainLowerAfterUse = false;
                }).hands(stone, shield));

        // Swing style. Swing types and spears were added in 1.21.11.
        //? if >=1.21.11 {
        s.add(new Scene("Hand", "Spear, vanilla", PLAYERS,
                "Click with the spear: a vanilla stab.",
                () -> {}).hands(spear, shield));
        s.add(new Scene("Hand", "Whack style", PLAYERS,
                "Click with the spear: it swings like a sword instead of stabbing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStyle = ScaleMeConfig.SwingStyle.WHACK;
                }).hands(spear, shield));
        s.add(new Scene("Hand", "Stab style", PLAYERS,
                "Click with the sword: it stabs forward like a spear instead of swinging.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStyle = ScaleMeConfig.SwingStyle.STAB;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "No swing style", PLAYERS,
                "Click with the sword: it doesn't swing at all, and hits still land.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStyle = ScaleMeConfig.SwingStyle.NONE;
                }).hands(sword, shield));
        //?}

        // Swing timing
        s.add(new Scene("Hand", "Slow swing", PLAYERS,
                "Click: the swing takes about twice as long and plays smoothly, without jumps.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingSpeed = 50;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Swing off", PLAYERS,
                "Click: the sword doesn't move at all. Hitting still works.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingSpeed = 0;
                }).hands(sword, shield));
        // Before 26.3 both hands share one swing, so the off hand can only take over in the second half of a swing.
        s.add(new Scene("Hand", "Finish swing, other hand", PLAYERS,
                //? if >=26.3 {
                "Click fast: each slow sword swing finishes before the next starts. Right-click the floor mid-swing: the left hand still swings.",
                //?} else
                //"Click fast: each slow sword swing finishes before the next starts. Right-click the floor late in a swing: the left hand takes over and swings.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.repeatedSwings = ScaleMeConfig.RepeatedSwings.FINISH_FIRST;
                    ScaleMeConfig.mainSwingSpeed = 25;
                }).hands(sword, stone));
        s.add(new Scene("Hand", "Hold at bottom", PLAYERS,
                "Hold left click on the floor: the pickaxe swings down once and stays down while it keeps breaking blocks, until you let go (Home rebuilds them). Click fast in the air instead: every click swings as normal.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.repeatedSwings = ScaleMeConfig.RepeatedSwings.HOLD_AT_BOTTOM;
                }).hands(pickaxe, shield));
        s.add(new Scene("Hand", "Haste and Fatigue, vanilla", PLAYERS,
                "With Haste and Mining Fatigue, click: the swing is faster than normal, because Haste wins.",
                () -> {}).hands(sword, shield).effects("haste", "mining_fatigue"));
        s.add(new Scene("Hand", "Ignore Haste with Fatigue", PLAYERS,
                "With Haste and Mining Fatigue, click: the swing is normal speed, neither faster nor slowed by Fatigue.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainIgnoreHaste = true;
                }).hands(sword, shield).effects("haste", "mining_fatigue"));
        s.add(new Scene("Hand", "Mining Fatigue, vanilla", PLAYERS,
                "With Mining Fatigue, click: the swing is clearly slower than normal.",
                () -> {}).hands(sword, shield).effects("mining_fatigue"));
        s.add(new Scene("Hand", "Ignore Mining Fatigue", PLAYERS,
                "With Mining Fatigue, click: the swing is normal speed.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainIgnoreMiningFatigue = true;
                }).hands(sword, shield).effects("mining_fatigue"));

        // Swing shape
        s.add(new Scene("Hand", "No swing turn", PLAYERS,
                "Click: the sword moves forward and back without turning.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStrength = 0;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "No swing movement", PLAYERS,
                "Click: the sword turns in place without moving.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingMovement = 0;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Swing follows size", PLAYERS,
                "The sword is half size. Click: it moves only half as far across the screen; the turn is unchanged.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemSize = 0.5F;
                    ScaleMeConfig.mainSwingFollowsSize = true;
                    ScaleMeConfig.mainSwingMovement = 200;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Strong swing", PLAYERS,
                "Click: the sword turns about twice as far as vanilla, with the same timing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStrength = 200;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Advanced swing, vanilla values", PLAYERS,
                "Advanced Swing is on with every value at its default, and Swing Strength is 0 but hidden. Click: a normal vanilla swing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainAdvancedSwing = true;
                    ScaleMeConfig.mainSwingStrength = 0;
                    ScaleMeConfig.mainSwingMovement = 0;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Advanced swing, pitch only", PLAYERS,
                "Click: the sword only tilts forward, with no sideways turn or twist, and doesn't move across the screen.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainAdvancedSwing = true;
                    ScaleMeConfig.mainSwingTurnY = 0;
                    ScaleMeConfig.mainSwingTurnZ = 0;
                    ScaleMeConfig.mainSwingMoveX = 0;
                    ScaleMeConfig.mainSwingMoveY = 0;
                    ScaleMeConfig.mainSwingMoveZ = 0;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Advanced swing, flipped sideways", PLAYERS,
                "Click: the sword swings toward the outside of the screen instead of the middle, and moves outward.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainAdvancedSwing = true;
                    ScaleMeConfig.mainSwingTurnY = -100;
                    ScaleMeConfig.mainSwingTurnZ = -100;
                    ScaleMeConfig.mainSwingMoveX = -100;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Advanced swing, 1.8 angle", PLAYERS,
                "The sword is turned 45° toward the middle at rest. Click: it swings from there and stays turned after the swing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainAdvancedSwing = true;
                    ScaleMeConfig.mainSwingTurnBack = false;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Advanced swing, straight down", PLAYERS,
                "Swing Angle is 0°. Click: the sword chops straight down instead of diagonally.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainAdvancedSwing = true;
                    ScaleMeConfig.mainSwingAngle = 0;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Advanced swing follows size", PLAYERS,
                "The sword is half size and Up / Down is 0%. Click: it moves half as far sideways and forward and not up at all; the turn is unchanged.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemSize = 0.5F;
                    ScaleMeConfig.mainSwingFollowsSize = true;
                    ScaleMeConfig.mainAdvancedSwing = true;
                    ScaleMeConfig.mainSwingMoveY = 0;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Off-hand advanced swing", PLAYERS,
                "Click: a normal sword swing. Right-click the floor with the stone: the left hand chops straight down, mirrored like the right hand would.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.offHandSameAnimation = false;
                    ScaleMeConfig.offAdvancedSwing = true;
                    ScaleMeConfig.offSwingAngle = 0;
                }).hands(sword, stone));
        //? if >=1.21.11 {
        s.add(new Scene("Hand", "Stab without turn", PLAYERS,
                "Click with the spear: it stabs straight forward, with no tilt during the stab.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStrength = 0;
                }).hands(spear, shield));
        //?}

        // Off-hand animation, kept apart from the main hand
        s.add(new Scene("Hand", "Off-hand swing off", PLAYERS,
                "Click: the sword swings. Right-click the floor with the stone: it is placed, and the left hand doesn't swing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.offHandSameAnimation = false;
                    ScaleMeConfig.offSwingSpeed = 0;
                }).hands(sword, stone));
        s.add(new Scene("Hand", "Off-hand animation apart", PLAYERS,
                //? if >=1.21.11 {
                "Click: a normal sword swing. Right-click the floor with the stone: the left hand stabs with no turn and doesn't dip after placing.",
                //?} else
                //"Click: a normal sword swing. Right-click the floor with the stone: the left hand swings with no turn and doesn't dip after placing.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.offHandSameAnimation = false;
                    //? if >=1.21.11
                    ScaleMeConfig.offSwingStyle = ScaleMeConfig.SwingStyle.STAB;
                    ScaleMeConfig.offSwingStrength = 0;
                    ScaleMeConfig.offLowerAfterUse = false;
                }).hands(sword, stone));
        s.add(new Scene("Hand", "Main-hand animation only", PLAYERS,
                "The main hand has a slow, strong swing, but the off hand is kept apart. Right-click the floor with the stone: a normal left-hand swing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.offHandSameAnimation = false;
                    ScaleMeConfig.mainSwingSpeed = 50;
                    ScaleMeConfig.mainSwingStrength = 200;
                }).hands(sword, stone));

        // Movement
        s.add(new Scene("Hand", "No sway", PLAYERS,
                "Turn quickly: the hand stays fixed on screen instead of lagging behind.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.handSway = 0;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "No bobbing", PLAYERS,
                "Walk: the hand doesn't bob, but the view still does.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.handBobbing = false;
                }).hands(sword, shield));

        // Third-person held items, at the station where MumboJumbo, an NPC and a husk hold a sword and a shield.
        s.add(new Scene("Hand", "Held items, Custom Hand off", HELD_ITEMS,
                "Held Item Size is 2 but Custom Hand is off: every sword and shield, yours included, is normal size.",
                () -> ScaleMeConfig.heldItemSize = 2.0F).hands(sword, shield).camera(BACK));
        s.add(new Scene("Hand", "Held item size", HELD_ITEMS,
                "Every sword and shield, yours included, is twice as big and still held at the grip. Press F5 to first "
                        + "person: your sword and shield are normal.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.heldItemSize = 2.0F;
                }).hands(sword, shield).camera(BACK));
        s.add(new Scene("Hand", "Separate held item sizes", HELD_ITEMS,
                "Yours are half size, MumboJumbo's twice, the NPC's three times and the husk's one and a half times.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.splitHeldItemSize = true;
                    ScaleMeConfig.ownerHeldItemSize = 0.5F;
                    ScaleMeConfig.othersHeldItemSize = 2.0F;
                    ScaleMeConfig.npcHeldItemSize = 3.0F;
                    ScaleMeConfig.mobHeldItemSize = 1.5F;
                }).hands(sword, shield).camera(BACK));
        s.add(new Scene("Hand", "Held item override", HELD_ITEMS,
                "A Swords override sets Held Item Size 3: every sword is three times as big, every shield normal. "
                        + "Hold right click to block: your shield is still normal.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 1.0F, new Entry(Type.GROUP, "swords")).settings.heldItemSize = 3.0F;
                }).hands(sword, shield).camera(BACK));
        s.add(new Scene("Hand", "Held item player override", HELD_ITEMS,
                "As before, swords are three times as big, but a player override gives MumboJumbo Held Item Size 0.5: "
                        + "his sword and shield are half size.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 1.0F, new Entry(Type.GROUP, "swords")).settings.heldItemSize = 3.0F;
                    addPlayer("Mumbo", 1.0F, 1.0F, new PlayerOverride.Entry("MumboJumbo")).heldItemScale = 0.5F;
                }).hands(sword, shield).camera(BACK));
        s.add(new Scene("Hand", "Held item mob override", HELD_ITEMS,
                "A mob override gives husks Held Item Size 2.5: only the husk's sword and shield are bigger.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    addMob("Husks", 1.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "husk")).heldItemScale = 2.5F;
                }).hands(sword, shield).camera(BACK));
        s.add(new Scene("Hand", "Held spyglass", HELD_ITEMS,
                "Held Item Size is 2. Hold right click with the spyglass, then press F5 twice to see your face: the spyglass "
                        + "at your eye is twice as big.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.heldItemSize = 2.0F;
                }).hands("spyglass", shield).camera(BACK));

        addBlockingScenes(s, sword);
    }

    // The block pose is shown as if right-click were held, through the flag the menu's preview uses. A real
    // right-click still works in each scene.
    private static void addBlockingScenes(List<Scene> s, String sword) {
        Runnable blocking = () -> {
            ScaleMeConfig.customHandEnabled = true;
            ScaleMeConfig.swordBlocking = true;
            TestConfig.showBlockPose(true);
        };

        s.add(new Scene("Hand", "Sword blocking", PLAYERS,
                "The sword is in 1.8's block pose: tilted across the screen towards the middle, blade pointing up and left, "
                        + "lower than usual. Compare with 1.8.9 at FOV 70: it should match. Click: no swing.",
                blocking).hands(sword, "air").blocking(true));
        s.add(new Scene("Hand", "Sword blocking, right-click", PLAYERS,
                "Sword Blocking is on. Hold right-click in the air or on the floor: the 1.8 block pose, gone as soon as you let go.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.swordBlocking = true;
                }).hands(sword, "air").blocking(false));
        s.add(new Scene("Hand", "Sword blocking, swing", PLAYERS,
                "Block pose with Swing While Blocking: click and the sword swings from the block pose and comes back to it.", () -> {
                    blocking.run();
                    ScaleMeConfig.swingWhileBlocking = true;
                }).hands(sword, "air").blocking(true));
        s.add(new Scene("Hand", "Sword blocking, small item", PLAYERS,
                "Item Size is 0.5 and moved up: the sword is in the block pose at half size, and the move up is ignored. "
                        + "Let go of right-click: the half-size sword goes back to its moved-up spot.", () -> {
                    blocking.run();
                    ScaleMeConfig.mainItemSize = 0.5F;
                    ScaleMeConfig.mainItemY = 0.3F;
                }).hands(sword, "air").blocking(true));
        s.add(new Scene("Hand", "Sword blocking, third person", PLAYERS,
                "Front view. Your right arm is raised forward and turned in, the sword held across your body as in 1.8. "
                        + "The arm doesn't follow your head when you look up or down.",
                blocking).hands(sword, "air").camera(FRONT).blocking(true));
        s.add(new Scene("Hand", "Sword blocking, stick", PLAYERS,
                "Right-click held with a stick: nothing changes, because only swords block.",
                blocking).hands("stick", "air").blocking(false));
        s.add(new Scene("Hand", "Sword blocking, override Always", PLAYERS,
                "An item override sets the stick to Always: the stick is in the block pose.", () -> {
                    blocking.run();
                    add("Sticks", 1.0F, new Entry(Type.ITEM, "minecraft:stick")).settings.blockPose = ScaleMeConfig.BlockPose.ALWAYS;
                }).hands("stick", "air").blocking(true));
        s.add(new Scene("Hand", "Sword blocking, override Never", PLAYERS,
                "An item override sets swords to Never: the sword stays in its normal spot.", () -> {
                    blocking.run();
                    add("Swords", 1.0F, new Entry(Type.GROUP, "swords")).settings.blockPose = ScaleMeConfig.BlockPose.NEVER;
                }).hands(sword, "air").blocking(false));
        s.add(new Scene("Hand", "Sword blocking off", PLAYERS,
                "Right-click held but Sword Blocking is off: the sword stays in its normal spot.", () -> {
                    blocking.run();
                    ScaleMeConfig.swordBlocking = false;
                }).hands(sword, "air").blocking(false));
        // Hypixel can only be joined from 1.21.9 here, and lore became a text list in 1.21.5.
        //? if >=1.21.9 {
        String skyBlockSword = "diamond_shovel[lore=[\"Ability: Instant Transmission\",\"LEGENDARY DUNGEON SWORD\"]]";
        s.add(new Scene("Hand", "Sword blocking, SkyBlock sword", PLAYERS,
                "On SkyBlock, a shovel whose tooltip ends with LEGENDARY DUNGEON SWORD is in the block pose.",
                blocking).hands(skyBlockSword, "air").zone(HypixelLocation.Zone.OPEN).blocking(true));
        s.add(new Scene("Hand", "Sword blocking, SkyBlock shovel", PLAYERS,
                "On SkyBlock, a shovel whose tooltip ends with EPIC SHOVEL stays in its normal spot.",
                blocking).hands("diamond_shovel[lore=[\"EPIC SHOVEL\"]]", "air").zone(HypixelLocation.Zone.OPEN).blocking(false));
        s.add(new Scene("Hand", "Sword blocking, sword lore off Hypixel", PLAYERS,
                "Off Hypixel, the same SWORD tooltip on a shovel is ignored: the shovel stays in its normal spot.",
                blocking).hands(skyBlockSword, "air").blocking(false));
        //?}
    }

    // Share codes: parts, round trips, repair, errors and undo. Codes are read straight from text, never the clipboard.
    private static void addShareScenes(List<Scene> s) {
        s.add(new Scene("Share", "Parts match the tabs", PLAYERS,
                "Nothing changes in the world. The log has no SMOKE PROBLEM lines: every shared setting is in exactly one part, "
                        + "the notices in none, and each menu tab's settings are in that tab's part.", TestScenes::checkShareParts));
        s.add(new Scene("Share", "Round trip", PLAYERS,
                "Every part was copied as one code, everything reset and the code pasted: you are twice as tall, name tags "
                        + "are one and a half times as large, and Technoblade is three times as tall. The log has no SMOKE PROBLEM lines.", () -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    ScaleMeConfig.nameTagScale = 1.5F;
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemSize = 1.4F;
                    ScaleMeConfig.fireOverlayOpacity = 40;
                    add("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                    addMob("Arrows", 3.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "arrow"));
                    addPlayer("Techno", 3.0F, 1.0F, new PlayerOverride.Entry("Technoblade"));
                    UserHandPresets.put(UserHandPreset.of("Mine", HandPresets.TINY.build()));
                    String code = ShareCode.encode("Round trip", List.of(SharePart.values()));
                    String label = "ScaleMe[Size,NameTags,Hand,View,Items,Entities,Players,Presets]:";
                    if (!code.startsWith(label)) TestSmoke.problem("share code: the label reads {}", code.substring(0, code.indexOf(':') + 1));
                    TestConfig.reset();
                    pasteAll(code);
                    boolean settings = ScaleMeConfig.ownerScale == 2.0F && ScaleMeConfig.nameTagScale == 1.5F && ScaleMeConfig.customHandEnabled
                            && ScaleMeConfig.mainItemSize == 1.4F && ScaleMeConfig.fireOverlayOpacity == 40;
                    if (!settings) TestSmoke.problem("share code: the pasted settings didn't come back");
                    if (ItemOverrides.all().size() != 1 || MobOverrides.all().size() != 1 || PlayerOverrides.all().size() != 1)
                        TestSmoke.problem("share code: the pasted lists hold {}, {} and {} overrides, expected 1 each",
                                ItemOverrides.all().size(), MobOverrides.all().size(), PlayerOverrides.all().size());
                    // The Hand part also adds the code's name as a preset.
                    if (UserHandPresets.find("Mine") == null || UserHandPresets.find("Round trip") == null)
                        TestSmoke.problem("share code: the pasted presets are {}", UserHandPresets.all().stream().map(preset -> preset.name).toList());
                }));
        s.add(new Scene("Share", "Only changed values", PLAYERS,
                "A Size code with only Your Size 2 was pasted over Other Players' Size 3 and Name Tag Size 2: you are twice "
                        + "as tall, the others normal size, and name tags still twice as large. The log has no SMOKE PROBLEM lines.", () -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    String code = ShareCode.encode("", List.of(SharePart.SIZE));
                    ScaleMeConfig.ownerScale = 1.0F;
                    ScaleMeConfig.othersScale = 3.0F;
                    ScaleMeConfig.nameTagScale = 2.0F;
                    try {
                        if (ShareCode.read(code).count(SharePart.SIZE) != 1) TestSmoke.problem("share code: Size holds more than the changed value");
                    } catch (ShareCode.InvalidCodeException e) {
                        TestSmoke.problem("share code: {}", e.message().getString());
                    }
                    pasteAll(code);
                    if (ScaleMeConfig.ownerScale != 2.0F || ScaleMeConfig.othersScale != 1.0F || ScaleMeConfig.nameTagScale != 2.0F)
                        TestSmoke.problem("share code: Size pasted as owner {}, others {}, name tags {}",
                                ScaleMeConfig.ownerScale, ScaleMeConfig.othersScale, ScaleMeConfig.nameTagScale);
                }));
        s.add(new Scene("Share", "Chosen parts", PLAYERS,
                "A Size and View code was pasted with only Size chosen: you are twice as tall and the fire overlay is unchanged. "
                        + "Unticking Size put Your Size back. The log has no SMOKE PROBLEM lines.", () -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    ScaleMeConfig.fireOverlayOpacity = 40;
                    String code = ShareCode.encode("", List.of(SharePart.SIZE, SharePart.VIEW));
                    TestConfig.reset();
                    try {
                        ShareCode.Contents contents = ShareCode.read(code);
                        PasteBackup backup = new PasteBackup();
                        ShareCode.apply(contents, SharePart.SIZE, backup);
                        if (ScaleMeConfig.fireOverlayOpacity != 100) TestSmoke.problem("share code: View was pasted without being chosen");
                        backup.restore(SharePart.SIZE);
                        if (ScaleMeConfig.ownerScale != 1.0F) TestSmoke.problem("share code: unticking Size left Your Size at {}", ScaleMeConfig.ownerScale);
                        ShareCode.apply(contents, SharePart.SIZE, backup);
                    } catch (ShareCode.InvalidCodeException e) {
                        TestSmoke.problem("share code: {}", e.message().getString());
                    }
                }));
        s.add(new Scene("Share", "Hand-edited code", PLAYERS,
                "A code with Your Size 99, an unknown setting, a word for a number and an unknown choice was pasted: you are "
                        + "five times as tall, the largest the slider allows, and nothing else changed. The log has no SMOKE PROBLEM lines.", () -> {
                    pasteAll(code("{\"version\":1,\"parts\":{\"size\":{\"ownerScale\":99,\"futureScale\":2,\"othersScale\":\"big\"},"
                            + "\"view\":{\"hideOtherPlayersMode\":\"FUTURE_MODE\"}}}"));
                    if (ScaleMeConfig.ownerScale != 5.0F || ScaleMeConfig.othersScale != 1.0F
                            || ScaleMeConfig.hideOtherPlayersMode != ScaleMeConfig.HideOtherPlayers.OFF)
                        TestSmoke.problem("share code: the hand-edited code gave owner {}, others {}, hide {}",
                                ScaleMeConfig.ownerScale, ScaleMeConfig.othersScale, ScaleMeConfig.hideOtherPlayersMode);
                }));
        s.add(new Scene("Share", "Refused codes", PLAYERS,
                "Nothing changes. The log lists five codes rejected as expected and has no SMOKE PROBLEM lines.", () -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    String code = ShareCode.encode("", List.of(SharePart.SIZE));
                    expectCodeError("hello", "not_a_code", "plain text");
                    expectCodeError(code.substring(0, code.length() / 2), "damaged", "half a code");
                    expectCodeError(code("{\"version\":2,\"parts\":{\"size\":{}}}"), "newer", "a newer version");
                    expectCodeError(code("{\"version\":1,\"parts\":{\"future\":{}}}"), "newer", "only an unknown part");
                    expectCodeError(code("{\"version\":1,\"parts\":{\"items\":[]}}"), "empty", "an empty list");
                    ScaleMeConfig.ownerScale = 1.0F;
                }));
        s.add(new Scene("Share", "Undo last paste", PLAYERS,
                "A code was pasted, its backup saved, read back and restored: you are one and a half times as tall, the Swords "
                        + "override is the only one and the pasted preset is gone. The log has no SMOKE PROBLEM lines.", () -> {
                    ScaleMeConfig.ownerScale = 3.0F;
                    ScaleMeConfig.customHandEnabled = true;
                    add("Staffs", 0.6F, new Entry(Type.NAME, "staff"));
                    String code = ShareCode.encode("Theirs", List.of(SharePart.SIZE, SharePart.HAND, SharePart.ITEMS));
                    TestConfig.reset();
                    ScaleMeConfig.ownerScale = 1.5F;
                    add("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                    withoutPasteBackup(() -> {
                        PasteBackup backup = pasteAll(code);
                        if (backup == null) return;
                        backup.save();
                        PasteBackup saved = PasteBackup.load();
                        if (saved == null) {
                            TestSmoke.problem("share code: the saved backup couldn't be read");
                            return;
                        }
                        saved.restoreAll();
                    });
                    if (ScaleMeConfig.ownerScale != 1.5F || ScaleMeConfig.customHandEnabled || ItemOverrides.all().size() != 1
                            || UserHandPresets.find("Theirs") != null)
                        TestSmoke.problem("share code: after undo owner {}, custom hand {}, {} item overrides, presets {}",
                                ScaleMeConfig.ownerScale, ScaleMeConfig.customHandEnabled, ItemOverrides.all().size(),
                                UserHandPresets.all().stream().map(preset -> preset.name).toList());
                }));
        //? if >=1.21.10 {
        addShareMenuScenes(s);
        //?}
    }

    //? if >=1.21.10 {
    private static void addShareMenuScenes(List<Scene> s) {
        s.add(new Scene("Share", "Menu: copy", PLAYERS,
                "The footer reads Reset Page, Share, Cancel and Done. Share is open in place of the Size tab's rows: a back "
                        + "arrow and Share, a Copy a Code section with a name box, then Size (1 changed, ticked), Name Tags "
                        + "(default), Hand, View, Item, Entity and Player Overrides (none, greyed out, the players one shows 1 "
                        + "and is ticked) and My Presets (none), then Copy Code, a Paste a Code section and Paste Code. Hover "
                        + "Hand: the preview shows the hands; hover Size: the lineup again.", () -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    addPlayer("Techno", 2.0F, 1.0F, new PlayerOverride.Entry("Technoblade"));
                }).menu(0).menuOpened(() -> TestMenu.menu().openShare()));
        s.add(new Scene("Share", "Menu: paste", PLAYERS,
                "A Size and Players code named Friends was pasted: you are twice as tall and Technoblade three times. The rows "
                        + "read \"Friends\" holds:, Size (sets 1, ticked), Player Overrides (adds 1, ticked), then Keep and Discard. "
                        + "Untick Size: you are normal size again. Discard: Technoblade is normal too and the copy view comes back.", () -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    addPlayer("Techno", 3.0F, 1.0F, new PlayerOverride.Entry("Technoblade"));
                    String code = ShareCode.encode("Friends", List.of(SharePart.SIZE, SharePart.PLAYERS));
                    TestConfig.reset();
                    pasteInMenu(code);
                }).menu(0).menuOpened(() -> {
                    TestMenu.menu().openShare();
                    ScaleMeState.session().share.paste();
                    restoreClipboard();
                    TestMenu.rebuild();
                }));
        s.add(new Scene("Share", "Menu: discard and cancel", PLAYERS,
                "Nothing changes in the world. A code was pasted in the menu, a part unticked and the rest discarded, then pasted "
                        + "again, kept and the menu cancelled: the settings and the pasted preset are gone. The log has no SMOKE PROBLEM lines.", () -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    ScaleMeConfig.customHandEnabled = true;
                    String code = ShareCode.encode("Pasted", List.of(SharePart.SIZE, SharePart.HAND));
                    TestConfig.reset();
                    pasteInMenu(code);
                }).menu(0).menuOpened(() -> {
                    ShareChoice share = ScaleMeState.session().share;
                    TestMenu.menu().openShare();
                    share.paste();
                    share.togglePasted(SharePart.SIZE);
                    if (ScaleMeConfig.ownerScale != 1.0F) TestSmoke.problem("share menu: unticking Size left Your Size at {}", ScaleMeConfig.ownerScale);
                    share.discard();
                    if (ScaleMeConfig.customHandEnabled || UserHandPresets.find("Pasted") != null)
                        TestSmoke.problem("share menu: Discard left Custom Hand {} and presets {}", ScaleMeConfig.customHandEnabled,
                                UserHandPresets.all().stream().map(preset -> preset.name).toList());
                    share.paste();
                    share.keep();
                    restoreClipboard();
                    TestMenu.menu().cancel();
                    if (ScaleMeConfig.ownerScale != 1.0F || UserHandPresets.find("Pasted") != null)
                        TestSmoke.problem("share menu: Cancel left Your Size at {} and presets {}", ScaleMeConfig.ownerScale,
                                UserHandPresets.all().stream().map(preset -> preset.name).toList());
                }));
    }

    // Menu scenes paste from the clipboard like a player, so the player's own clipboard is put back afterwards.
    private static String savedClipboard;

    private static void pasteInMenu(String code) {
        if (savedClipboard == null) savedClipboard = Minecraft.getInstance().keyboardHandler.getClipboard();
        Minecraft.getInstance().keyboardHandler.setClipboard(code);
    }

    private static void restoreClipboard() {
        if (savedClipboard == null) return;
        Minecraft.getInstance().keyboardHandler.setClipboard(savedClipboard);
        savedClipboard = null;
    }
    //?}

    private static void checkShareParts() {
        for (Field field : ScaleMeConfig.class.getFields()) {
            MidnightConfig.Entry entry = field.getAnnotation(MidnightConfig.Entry.class);
            if (entry == null) continue;
            SharePart part = SharePart.of(field);
            boolean other = entry.category().equals(ScaleMeConfig.OTHER);
            if (other != (part == null)) TestSmoke.problem("share parts: {} is in {}", field.getName(), part);
            int holders = 0;
            for (SharePart each : SharePart.values()) {
                if (each.fields().contains(field)) holders++;
            }
            if (holders != (other ? 0 : 1)) TestSmoke.problem("share parts: {} is in {} parts", field.getName(), holders);
        }
        //? if >=1.21.10 {
        List<SharePart> tabs = List.of(SharePart.SIZE, SharePart.NAME_TAGS, SharePart.HAND, SharePart.VIEW);
        List<Page> pages = SettingsPages.all();
        for (int i = 0; i < pages.size(); i++) {
            SharePart tab = tabs.get(i);
            pages.get(i).settings().forEach(setting -> {
                SharePart part = SharePart.of(setting.field());
                // The Hypixel notice sits on the View tab but is the player's own, so it isn't shared.
                if (part != tab && !setting.field().getName().equals("showHypixelNotice"))
                    TestSmoke.problem("share parts: {} is on the {} tab but in {}", setting.field().getName(), tab, part);
            });
        }
        //?}
    }

    // A code holding this JSON, for codes the mod itself would never write.
    private static String code(String json) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (GZIPOutputStream out = new GZIPOutputStream(bytes)) {
            out.write(json.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return "ScaleMe[Test]:" + Base64.getEncoder().encodeToString(bytes.toByteArray());
    }

    // Runs with no saved paste backup, then puts the player's own back, so a scene never leaves one behind.
    private static void withoutPasteBackup(Runnable run) {
        Path file = configFile("before-paste");
        try {
            byte[] before = Files.exists(file) ? Files.readAllBytes(file) : null;
            Files.deleteIfExists(file);
            try {
                run.run();
            } finally {
                Files.deleteIfExists(file);
                if (before != null) Files.write(file, before);
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    // The preset after a trip through a share code's My Presets part. Scenes start from the default hand view, which is Small's.
    private static UserHandPreset sharedCopy(HandPresets preset) {
        UserHandPreset own = UserHandPreset.of("Shared", preset.build());
        UserHandPresets.put(own);
        String code = ShareCode.encode("", List.of(SharePart.PRESETS));
        UserHandPresets.delete(own);
        pasteAll(code);
        UserHandPreset pasted = UserHandPresets.find("Shared");
        if (pasted == null) throw new IllegalStateException("The shared preset wasn't added");
        return pasted;
    }

    // Item overrides and presets. A fresh config has no overrides, so each scene adds what it is about.
    private static void addOverrideScenes(List<Scene> s) {
        String sword = "iron_sword";
        String shield = "shield";
        // Item components replaced NBT in 1.20.5, and text components became SNBT in 1.21.5.
        //? if >=1.21.10 {
        String staff = "iron_sword[custom_name=\"Mage Staff\"]";
        //?} elif >=1.21 {
        /*String staff = "iron_sword[custom_name='\"Mage Staff\"']";
        *///?} else {
        /*String staff = "iron_sword{display:{Name:'\"Mage Staff\"'}}";
        *///?}

        s.add(new Scene("Overrides", "Group", PLAYERS,
                "The sword is much larger. The shield is unchanged.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "Off-hand item", PLAYERS,
                "The shield is about half size. The sword is unchanged.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Shields", 0.5F, new Entry(Type.GROUP, "shields"));
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "Switched off", PLAYERS,
                "The Swords override is off: the sword sits in the vanilla spot at normal size.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 1.6F, new Entry(Type.GROUP, "swords")).enabled = false;
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "Name contains", PLAYERS,
                "The sword named Mage Staff is small, matched by the word \"staff\" in its name.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Staffs", 0.6F, new Entry(Type.NAME, "staff"));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Name regex", PLAYERS,
                "The sword named Mage Staff is small, matched by the regex ^mage (staff|wand)$.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Staffs", 0.6F, Entry.regex("^mage (staff|wand)$"));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Broken regex", PLAYERS,
                "The regex staff( has a mistake, so it matches nothing: the sword is normal size and nothing crashes.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Staffs", 0.6F, Entry.regex("staff("));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Unknown entry type", PLAYERS,
                "A pasted code holds an entry of a type this version doesn't know. It is dropped and nothing crashes: "
                        + "the sword is much larger, from the code's other entry.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ItemOverride swords = add("Swords", 1.6F, new Entry(Type.GROUP, "swords"), new Entry(Type.ITEM, "minecraft:stick"));
                    String code = withUnknownEntryType(ShareCode.encode(OverrideLists.ITEMS, List.of(swords)), "ITEM");
                    ItemOverrides.all().clear();
                    pasteCode(code);
                    expectNoUnknownEntries();
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "Hand-edited file", PLAYERS,
                "The item overrides file was edited by hand: an empty slot, no name, an entry of an unknown type and one with "
                        + "no text. It is read anyway: the sword is much larger.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    readFromFile(ItemOverrides.list(), HAND_EDITED_ITEM_OVERRIDES, () -> {});
                    List<ItemOverride> read = ItemOverrides.all();
                    if (read.size() != 1) {
                        TestSmoke.problem("the hand-edited file gave {} item overrides, expected 1", read.size());
                        return;
                    }
                    ItemOverride override = read.get(0);
                    boolean repaired = "".equals(override.name) && override.entries.size() == 2
                            && override.entries.get(0).type == Type.GROUP && "swords".equals(override.entries.get(0).value)
                            && override.entries.get(1).type == Type.NAME && "".equals(override.entries.get(1).value)
                            && override.settings.mainItemSize == 1.6F && override.settings.offItemSize == 1.0F;
                    if (!repaired) TestSmoke.problem("the hand-edited item override was read as {}", ItemOverrides.list().snapshot());
                    expectNoUnknownEntries();
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "Unreadable files", PLAYERS,
                "Every overrides file and the presets file held broken JSON. Each was kept as .broken and its list starts "
                        + "empty: the sword is normal size and nothing crashes.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                    for (OverrideLists.Kind<?, ?> kind : OverrideLists.ALL) expectKeptAsBroken(kind.list());
                    Path presets = configFile("hand-presets");
                    withFile(presets, BROKEN_JSON, () -> {
                        forget(UserHandPresets.class, null, "presets");
                        if (!UserHandPresets.all().isEmpty()) TestSmoke.problem("an unreadable presets file gave presets");
                        expectBrokenCopy(presets);
                    });
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "Hand-edited presets", PLAYERS,
                "The presets file was edited by hand: an empty slot, a size far too large, a second preset with the same name "
                        + "and one with no name. Only Mine is kept, with its size at the slider's maximum, and it is loaded: "
                        + "the sword is very large.", () -> {
                    withFile(configFile("hand-presets"), HAND_EDITED_PRESETS, () -> {
                        forget(UserHandPresets.class, null, "presets");
                        UserHandPresets.all();
                    });
                    List<UserHandPreset> read = UserHandPresets.all();
                    float max = sliderMax("mainItemSize");
                    if (read.size() != 1 || !"Mine".equals(read.get(0).name) || read.get(0).settings.mainItemSize != max) {
                        TestSmoke.problem("the hand-edited presets file gave {} presets, expected only Mine at size {}", read.size(), max);
                        return;
                    }
                    read.get(0).applyToMain();
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "Most specific wins", PLAYERS,
                "Three overrides match the Mage Staff: Swords (huge), Iron sword (large) and Staffs (small). The name match "
                        + "wins although it is last in the list, so the sword is small.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 2.5F, new Entry(Type.GROUP, "swords"));
                    add("Iron sword", 1.8F, new Entry(Type.ITEM, "minecraft:iron_sword"));
                    add("Staffs", 0.5F, new Entry(Type.NAME, "staff"));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Item beats group", PLAYERS,
                "Swords (huge) and Iron sword (small) both match; the exact item wins, so the sword is small.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 2.5F, new Entry(Type.GROUP, "swords"));
                    add("Iron sword", 0.5F, new Entry(Type.ITEM, "minecraft:iron_sword"));
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "List order breaks ties", PLAYERS,
                "Two overrides match the Mage Staff by name; the one higher in the list (small) wins, so the sword is small, not huge.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Mage", 0.5F, new Entry(Type.NAME, "mage"));
                    add("Staffs", 2.5F, new Entry(Type.NAME, "staff"));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Preset: Small", PLAYERS,
                "Like Tiny, but larger: the sword sits in the same spot. Click: a slow swing that moves only a little.",
                HandPresets.SMALL::applyToMain).hands(sword, shield));
        s.add(new Scene("Overrides", "Preset: Tiny", PLAYERS,
                "The sword and shield are about half size and fully on screen. Click: a slow swing that moves only a little.",
                HandPresets.TINY::applyToMain).hands(sword, shield));
        s.add(new Scene("Overrides", "Preset: Legacy", PLAYERS,
                "The sword is a little smaller, higher, closer and nearer the middle, turned slightly. Attack: no cooldown dip.",
                HandPresets.LEGACY::applyToMain).hands(sword, shield));
        s.add(new Scene("Overrides", "Preset: Steady", PLAYERS,
                "Vanilla size. Switch items: no dip. Turn and walk: the hand neither lags nor bobs. Click: a normal swing.",
                HandPresets.STEADY::applyToMain).hands(sword, shield));
        s.add(new Scene("Overrides", "Preset: Still", PLAYERS,
                "Like Steady, but clicking doesn't swing either.",
                HandPresets.STILL::applyToMain).hands(sword, shield));
        s.add(new Scene("Overrides", "Preset: share code", PLAYERS,
                "Looks exactly like Preset: Small. Small was saved as a code and read back, hand view included.",
                () -> sharedCopy(HandPresets.SMALL).applyToMain()).hands(sword, shield));
        //? if >=1.21.10 {
        s.add(new Scene("Overrides", "Menu: preset closed", PLAYERS,
                "Hand tab. Under Custom Hand, Hide Off-Hand Item and Item Overrides (0) › is a dark Presets field reading Vanilla in gold, "
                        + "since the settings are the defaults, with a down arrow.",
                () -> ScaleMeConfig.customHandEnabled = true).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: preset tip", PLAYERS,
                "Hand tab, as just after turning on Custom Hand: above the Presets field a grey line reads Start from a "
                        + "preset, or adjust the settings below. Load a preset from the field: the line goes away. Turn Custom "
                        + "Hand off and on again: it comes back.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeState.session().presetTip = true;
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: preset matched", PLAYERS,
                "Hand tab. The settings were set to the Tiny preset's without loading it: the Presets field reads Tiny in "
                        + "gold. Move any hand slider: it reads Choose… in grey.", () -> {
                    HandPresets.TINY.applyToMain();
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: preset open", PLAYERS,
                "Hand tab. The Presets field reads Small with an up arrow, and a gold frame runs around it and the dark "
                        + "tray below: Your Settings, a thin line, then the six presets. Small has a gold check mark at "
                        + "its right end. The hands in the preview are smaller and lower.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeState.session().presets.load(HandPresets.SMALL);
                    ScaleMeState.session().presets.open = true;
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: own presets", PLAYERS,
                "Hand tab. The open tray lists Your Settings, a line, the six presets, another line, then Big Sword "
                        + "and Small Hands, each with a ✕ at its right end. Under the field: a full-width Save as Preset.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    HandSettings big = new HandSettings();
                    big.mainItemSize = 1.8F;
                    UserHandPresets.put(UserHandPreset.of("Big Sword", big));
                    UserHandPresets.put(UserHandPreset.of("Small Hands", HandPresets.SMALL.build()));
                    ScaleMeState.session().presets.open = true;
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: naming a preset", PLAYERS,
                "Hand tab. Right under the Presets field, with no line above it, a focused name box reads Big Swor, "
                        + "then Save and a ✕. Type a d without clicking the box: a warning line appears above it, the "
                        + "box moves down and keeps the focus. Delete the d: the line goes and the box moves back up.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    UserHandPresets.put(UserHandPreset.of("Big Sword", new HandSettings()));
                    ScaleMeState.session().presets.startAction(PresetChoice.Action.SAVE);
                    ScaleMeState.session().presets.draftName = "Big Swor";
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: name taken", PLAYERS,
                "Hand tab. The name box reads Big Sword in orange-red, the button reads Replace, and a line in the "
                        + "same colour above the box reads Replaces your preset Big Sword. The preview shows no such hint.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    UserHandPresets.put(UserHandPreset.of("Big Sword", new HandSettings()));
                    ScaleMeState.session().presets.startAction(PresetChoice.Action.SAVE);
                    ScaleMeState.session().presets.draftName = "Big Sword";
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: create button", PLAYERS,
                "Hand tab. Under the item picker a button reads Create Override for Held Item; the picker says Uses: Main Settings.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    PreviewHeldItem.setSlot(0);
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: empty list", PLAYERS,
                "Hand tab with Item Overrides open: a back arrow and the title Item Overrides, a one-line note and a New Override button. Reset Page is greyed out.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeState.session().openList = OverrideKind.ITEMS;
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: list", PLAYERS,
                "Hand tab with Item Overrides open: Swords (sword icon, ON), Iron sword (sword icon, OFF, greyed name) and Staffs (name tag icon, ON), "
                        + "each with up and down arrows and a ✕; the first up and last down are greyed out. The preview's button "
                        + "reads Open Override: Swords and the sword in the preview is large.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                    add("Iron sword", 0.5F, new Entry(Type.ITEM, "minecraft:iron_sword")).enabled = false;
                    add("Staffs", 0.6F, new Entry(Type.NAME, "staff"));
                    ScaleMeState.session().openList = OverrideKind.ITEMS;
                    PreviewHeldItem.setSlot(0);
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: Custom Hand off", PLAYERS,
                "Item Overrides with Custom Hand off: the back arrow stays clickable, the Swords row and New Override are greyed out, and hovering one says to "
                        + "turn on Custom Hand. The preview has no override button under the item picker.",
                () -> {
                    add("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                    ScaleMeState.session().openList = OverrideKind.ITEMS;
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: override page", PLAYERS,
                "Hand tab with the Swords override open: a small back arrow, the name box and an ON button in one row, Applies To "
                        + "with a Swords row and a name box reading staff, + Held / + Group / + Name, then Hand Settings "
                        + "with the Presets field and Copy From Hand Tab, then the Main Hand sliders with Size 1.60. The preview "
                        + "holds a large Iron Sword and has no override button.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeState.session().openList = OverrideKind.ITEMS;
                    ScaleMeState.session().openOverride = add("Swords", 1.6F, new Entry(Type.GROUP, "swords"), new Entry(Type.NAME, "staff"));
                    PreviewHeldItem.setSlot(0);
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: group picker", PLAYERS,
                "The Tools override is open with the group picker showing: a dark tray in a gold frame under the + buttons, "
                        + "with two rows of item icons. The pickaxe has a gold check mark (already added); hovering the "
                        + "sword says it is used by Swords.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                    ScaleMeState.session().openList = OverrideKind.ITEMS;
                    ScaleMeState.session().openOverride = add("Tools", 0.8F, new Entry(Type.GROUP, "pickaxes"));
                    ScaleMeState.session().groupPickerOpen = true;
                    PreviewHeldItem.setSlot(1);
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: regex entries", PLAYERS,
                "The Staffs override is open with two name boxes, both with a yellow .* button: ^mage (staff|wand)$ in white "
                        + "and staff( in red. The hint under the preview says the item doesn't use this override in game.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeState.session().openList = OverrideKind.ITEMS;
                    ScaleMeState.session().openOverride = add("Staffs", 0.6F, Entry.regex("^mage (staff|wand)$"), Entry.regex("staff("));
                    PreviewHeldItem.setSlot(0);
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: off-hand override", PLAYERS,
                "The Shields override is open. The preview's shield is about half size and there is no hint saying the "
                        + "item doesn't use this override.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    HandSettings settings = new HandSettings();
                    settings.offHandSamePosition = false;
                    settings.offItemSize = 0.5F;
                    ItemOverride shields = new ItemOverride("Shields", true, settings, new Entry(Type.GROUP, "shields"));
                    ItemOverrides.all().add(shields);
                    ItemOverrides.changed();
                    ScaleMeState.session().openList = OverrideKind.ITEMS;
                    ScaleMeState.session().openOverride = shields;
                    PreviewHeldItem.setSlot(0);
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Save, read back, Cancel", PLAYERS,
                "An override of each kind was saved as the menu's Save does, read back from its file, then deleted and "
                        + "brought back as Cancel does: the sword is much larger. The log has no SMOKE PROBLEM lines.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                    addMob("Arrows", 3.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "arrow"));
                    addPlayer("Techno", 2.0F, 2.0F, new PlayerOverride.Entry("technoblade"));
                    saveReadBackCancel(0);
                }).hands(sword, shield));
        //?}
    }

    private static void allMobs(float scale) {
        ScaleMeConfig.hostileMobScale = scale;
        ScaleMeConfig.neutralMobScale = scale;
        ScaleMeConfig.passiveMobScale = scale;
        ScaleMeConfig.bossMobScale = scale;
    }

    // Added below the mob overrides already there.
    private static MobOverride addMob(String name, float scale, MobOverride.Entry... entries) {
        MobOverride override = new MobOverride(name, scale, entries);
        MobOverrides.all().add(override);
        MobOverrides.changed();
        return override;
    }

    // Scrolls with Alt held, positive towards you, as a player would.
    private static void zoom(int notches) {
        for (int i = 0; i < Math.abs(notches); i++) ThirdPersonCamera.scroll(Math.signum(notches));
    }

    // Applies every part of a code, as /scaleme import does but without saving. Null if the code was refused.
    private static PasteBackup pasteAll(String code) {
        try {
            ShareCode.Contents contents = ShareCode.read(code);
            PasteBackup backup = new PasteBackup();
            for (SharePart part : contents.parts()) ShareCode.apply(contents, part, backup);
            return backup;
        } catch (ShareCode.InvalidCodeException e) {
            TestSmoke.problem("share code: {}", e.message().getString());
            return null;
        }
    }

    // Returns how many entries were dropped as already covered, or -1 if the code was refused.
    private static int pasteCode(String code) {
        try {
            ShareCode.Contents contents = ShareCode.read(code);
            PasteBackup backup = new PasteBackup();
            int dropped = 0;
            for (SharePart part : contents.parts()) dropped += ShareCode.apply(contents, part, backup);
            return dropped;
        } catch (ShareCode.InvalidCodeException e) {
            TestSmoke.problem("share code: {}", e.message().getString());
            return -1;
        }
    }

    private static void expectCodeError(String code, String reason, String what) {
        try {
            ShareCode.read(code);
            TestSmoke.problem("share code: {} was accepted", what);
        } catch (ShareCode.InvalidCodeException e) {
            String expected = Component.translatable("scaleme.share.code." + reason).getString();
            if (!e.message().getString().equals(expected)) {
                TestSmoke.problem("share code: {} was refused with \"{}\", expected \"{}\"", what, e.message().getString(), expected);
            } else {
                LOGGER.info("Share code rejected as expected ({}): {}", what, expected);
            }
        }
    }

    private static final String BROKEN_JSON = "[{\"name\": ";
    private static final String HAND_EDITED_ITEM_OVERRIDES = """
            [
              null,
              {
                "name": null,
                "enabled": true,
                "entries": [
                  null,
                  {"type": "GROUP", "value": "swords"},
                  {"type": "FUTURE", "value": "anything"},
                  {"type": "NAME", "value": null}
                ],
                "settings": {"mainItemSize": 1.6}
              }
            ]
            """;
    private static final String HAND_EDITED_PRESETS = """
            [
              null,
              {"name": "Mine", "settings": {"mainItemSize": 99.0}},
              {"name": "mine", "settings": {"mainItemSize": 0.5}},
              {"name": "", "settings": {}}
            ]
            """;

    private static Path configFile(String name) {
        return ConfigFiles.file(name);
    }

    // Puts the text in the file while it is read, then puts the file back as it was, so nothing is left for a later run.
    private static void withFile(Path file, String text, Runnable read) {
        Path broken = file.resolveSibling(file.getFileName() + ".broken");
        try {
            byte[] before = Files.exists(file) ? Files.readAllBytes(file) : null;
            Files.createDirectories(file.getParent());
            Files.writeString(file, text);
            try {
                read.run();
            } finally {
                Files.deleteIfExists(broken);
                if (before != null) Files.write(file, before);
                else Files.deleteIfExists(file);
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    // Sets every override file aside first, one kind per call, so nothing is left for a later run.
    //? if >=1.21.10 {
    private static void saveReadBackCancel(int kind) {
        List<OverrideLists.Kind<?, ?>> kinds = OverrideLists.ALL;
        if (kind < kinds.size()) {
            withFile(configFile(kinds.get(kind).list().kind() + "-overrides"), "[]", () -> saveReadBackCancel(kind + 1));
            return;
        }
        List<String> saved = new ArrayList<>();
        for (OverrideLists.Kind<?, ?> each : kinds) saved.add(each.list().snapshot());
        new SettingsSnapshot(SettingsPages.all()).save();
        for (int i = 0; i < kinds.size(); i++) {
            OverrideList<?, ?> list = kinds.get(i).list();
            forget(OverrideList.class, list, "overrides");
            if (list.all().isEmpty() || !list.snapshot().equals(saved.get(i))) {
                TestSmoke.problem("saved {} overrides were read back as {}, expected {}", list.kind(), list.snapshot(), saved.get(i));
            }
        }

        SettingsSnapshot opened = new SettingsSnapshot(SettingsPages.all());
        if (opened.hasChanges()) TestSmoke.problem("a menu that was just opened has changes to cancel");
        List<Object> deleted = new ArrayList<>();
        List<Integer> revisions = new ArrayList<>();
        for (OverrideLists.Kind<?, ?> each : kinds) {
            deleted.add(each.list().all());
            each.list().all().clear();
            each.list().changed();
            revisions.add(each.list().revision());
        }
        if (!opened.hasChanges()) TestSmoke.problem("deleting every override left nothing to cancel");
        opened.discard();
        for (int i = 0; i < kinds.size(); i++) {
            OverrideList<?, ?> list = kinds.get(i).list();
            if (!list.snapshot().equals(saved.get(i))) TestSmoke.problem("Cancel brought the {} overrides back as {}", list.kind(), list.snapshot());
            if (list.all() == deleted.get(i)) TestSmoke.problem("Cancel kept the edited {} override list", list.kind());
            if (list.revision() == revisions.get(i)) TestSmoke.problem("Cancel didn't mark the {} overrides as changed", list.kind());
        }
    }
    //?}

    // Makes the list read its file again, as it does the first time it is asked for at startup.
    private static void readFromFile(OverrideList<?, ?> list, String text, Runnable check) {
        withFile(configFile(list.kind() + "-overrides"), text, () -> {
            forget(OverrideList.class, list, "overrides");
            list.all();
            check.run();
        });
    }

    private static void expectKeptAsBroken(OverrideList<?, ?> list) {
        Path file = configFile(list.kind() + "-overrides");
        readFromFile(list, BROKEN_JSON, () -> {
            if (!list.all().isEmpty()) TestSmoke.problem("an unreadable {} overrides file gave overrides", list.kind());
            expectBrokenCopy(file);
        });
    }

    private static void expectBrokenCopy(Path file) {
        Path broken = file.resolveSibling(file.getFileName() + ".broken");
        try {
            if (Files.exists(file) || !Files.exists(broken) || !Files.readString(broken).equals(BROKEN_JSON)) {
                TestSmoke.problem("{} wasn't kept as {}", file.getFileName(), broken.getFileName());
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    // Clears a private field that holds what was read from a file, so it is read again.
    private static void forget(Class<?> owner, Object instance, String field) {
        try {
            Field loaded = owner.getDeclaredField(field);
            loaded.setAccessible(true);
            loaded.set(instance, null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static float sliderMax(String setting) {
        try {
            return (float) ScaleMeConfig.class.getField(setting).getAnnotation(MidnightConfig.Entry.class).max();
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(e);
        }
    }

    // Swaps one entry type in a share code for one this version doesn't know, as a code from a newer version could hold.
    private static String withUnknownEntryType(String code, String type) {
        try {
            int start = code.indexOf("]:") + 2;
            byte[] packed = Base64.getDecoder().decode(code.substring(start));
            String json;
            try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(packed))) {
                json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (GZIPOutputStream out = new GZIPOutputStream(bytes)) {
                out.write(json.replace("\"type\":\"" + type + "\"", "\"type\":\"FUTURE\"").getBytes(StandardCharsets.UTF_8));
            }
            return code.substring(0, start) + Base64.getEncoder().encodeToString(bytes.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void expectNoUnknownEntries() {
        for (ItemOverride override : ItemOverrides.all()) {
            try {
                if (!HandOverrides.matches(override, new ItemStack(Items.IRON_SWORD))) {
                    TestSmoke.problem("{} no longer matches a sword", override.name);
                }
            } catch (RuntimeException e) {
                TestSmoke.problem("{} broke item matching", override.name, e);
            }
            // Taken out here so a failed check doesn't stop the rest of the run.
            if (override.entries.removeIf(entry -> entry.kind() == null)) {
                TestSmoke.problem("{} kept an entry of an unknown type", override.name);
            }
        }
        ItemOverrides.changed();
    }

    private static PlayerOverride addPlayer(String name, float scale, float tagScale, PlayerOverride.Entry... entries) {
        PlayerOverride override = new PlayerOverride(name, scale, tagScale, entries);
        PlayerOverrides.all().add(override);
        PlayerOverrides.changed();
        return override;
    }

    // Added below the overrides already there, with only the main-hand item size changed.
    private static ItemOverride add(String name, float size, Entry... entries) {
        HandSettings settings = new HandSettings();
        settings.mainItemSize = size;
        ItemOverride override = new ItemOverride(name, true, settings, entries);
        ItemOverrides.all().add(override);
        ItemOverrides.changed();
        return override;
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
        s.add(new Scene("Hypixel zones", "Other entities in a minigame", OTHER_ENTITIES,
                "In a minigame, Other Entities Size (×2) and the arrow override (×3) are ignored: everything is normal size.", () -> {
                    ScaleMeConfig.otherEntityScale = 2.0F;
                    addMob("Arrows", 3.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "arrow"));
                }).zone(HypixelLocation.Zone.MINIGAME));
        s.add(new Scene("Hypixel zones", "Dungeon, large players", ZONES,
                "Dream is capped to normal size but keeps a large tag. The NPC, its label and the item are normal.",
                everythingChanged).zone(HypixelLocation.Zone.DUNGEON));
        s.add(new Scene("Hypixel zones", "Dungeon, small players", ZONES,
                "Dream stays small, because shrinking is allowed in Dungeons.",
                () -> ScaleMeConfig.othersScale = 0.5F).zone(HypixelLocation.Zone.DUNGEON));
        s.add(new Scene("Hypixel zones", "Camera in a lobby", ZONES,
                "No limits: the camera is 10 blocks back.",
                () -> ScaleMeConfig.thirdPersonDistance = 10.0F).camera(BACK).zone(HypixelLocation.Zone.OPEN));
        s.add(new Scene("Hypixel zones", "Camera in a minigame", ZONES,
                "The camera is at the vanilla 4 blocks. A chat notice appears.",
                () -> ScaleMeConfig.thirdPersonDistance = 10.0F).camera(BACK).zone(HypixelLocation.Zone.MINIGAME));
        s.add(new Scene("Hypixel zones", "Scroll zoom in a minigame", ZONES,
                "The camera is at the vanilla 4 blocks, although it was zoomed out to 10. Alt + scroll still moves it closer. No chat notice.",
                () -> zoom(-12)).camera(BACK).zone(HypixelLocation.Zone.MINIGAME));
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
    //?}
}
