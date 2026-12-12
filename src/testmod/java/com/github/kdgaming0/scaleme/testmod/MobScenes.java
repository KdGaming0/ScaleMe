package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.override.ItemOverride.Type;
import com.github.kdgaming0.scaleme.config.override.MobOverride;
import com.github.kdgaming0.scaleme.config.override.MobOverrides;
import com.github.kdgaming0.scaleme.config.override.OverrideEntry;
import com.github.kdgaming0.scaleme.config.override.OverrideVisibility;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.OverrideKind;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.component.preview.LineupGroup;
//?}
import net.minecraft.world.item.Items;

import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.Steps.*;
import static com.github.kdgaming0.scaleme.testmod.TestStations.*;
import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

// Mob categories, bosses, riders and leads, entity overrides and their menu (MOBS, MOB_LABELS, DRAGON).
final class MobScenes {
    private MobScenes() {}

    static void add(List<Scene> s) {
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
        s.add(new Scene("Mobs", "Override: highlight", MOB_LABELS,
                "The creeper has an aqua outline (matched by its floating label, at normal size) and the pig has a gold outline.", () -> {
                    MobOverride creeper = addMob("Labelled", 1.0F, new MobOverride.Entry(MobOverride.Type.NAME, "test creeper"));
                    creeper.highlight = true;
                    creeper.highlightColor = "#55FFFF";
                    MobOverride pig = addMob("Pigs", 1.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "minecraft:pig"));
                    pig.highlight = true;
                    pig.highlightColor = "#FFAA00";
                    MobOverrides.changed();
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
        // You ride the horse yourself, so the camera's seat offset is tested, not only how a rider is drawn.
        s.add(new Scene("Mobs", "Ride a resized horse", RIDING,
                "Passive Mob Size 3: you get on a horse three times as large. Your view rises to its back, and in the back "
                        + "view you sit on top of it, not inside it.",
                () -> ScaleMeConfig.passiveMobScale = 3.0F)
                .script(ride("horse", "You get on the horse: your view rises to its scaled back"),
                        pause(40, "First person: the horse's head is in front of you, at the right height"),
                        camera(BACK, "Back view: you sit on its back, not inside it"),
                        pause(40, "Back view"),
                        camera(net.minecraft.client.CameraType.FIRST_PERSON, "First person again"),
                        dismount("You get off: your view drops back to the floor"),
                        pause(30, "Standing again")));
        s.add(new Scene("Mobs", "Tall label stack", DRAGON,
                "Hostile Mob Size 2: the creeper and husk are twice as tall, and all four labels above the creeper moved up "
                        + "together, evenly spaced.",
                () -> ScaleMeConfig.hostileMobScale = 2.0F));
        s.add(new Scene("Mobs", "Culling", MOBS,
                "Every mob is five times as large and the camera is close: none of them vanish at the screen edges while you look around.",
                () -> allMobs(5.0F))
                .script(look(0, -30, 20, "Look up"), turn(70, 70, "Turn slowly right until the mobs leave the screen: nothing pops out early"), turn(-140, 140, "Turn slowly left past the station: nothing pops out"), turn(70, 70, "Back to the middle"), look(0, 0, 20, "Look ahead")));

        // Live settings menu scenes, which exist from 1.21.10.
        //? if >=1.21.10 {
        s.add(new Scene("Mobs", "Menu: size tab", MOBS,
                "Group buttons Players / Floating Text / Mobs / Items, Mobs selected: Hostile, Neutral, Passive and Boss. The zombie is "
                        + "twice as tall with ×2.00 under it, the Wither half size with ×0.50. The Mobs and Entities section has five sliders.", () -> {
                    ScaleMeConfig.hostileMobScale = 2.0F;
                    ScaleMeConfig.bossMobScale = 0.5F;
                    ScaleMeState.session().lineupGroup = LineupGroup.MOBS;
                }).menu(0));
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
        //?}
    }
}
