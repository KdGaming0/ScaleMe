package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ItemOverride;
import com.github.kdgaming0.scaleme.config.ItemOverride.Entry;
import com.github.kdgaming0.scaleme.config.ItemOverride.Type;
import com.github.kdgaming0.scaleme.config.ItemOverrides;
import com.github.kdgaming0.scaleme.config.MobOverride;
import com.github.kdgaming0.scaleme.config.OverrideList;
import com.github.kdgaming0.scaleme.config.OverrideLists;
import com.github.kdgaming0.scaleme.config.PlayerOverride;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.ShareCode;
import com.github.kdgaming0.scaleme.config.SharePart;
import com.github.kdgaming0.scaleme.preset.UserHandPreset;
import com.github.kdgaming0.scaleme.preset.UserHandPresets;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.preset.HandPresets;
//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.OverrideKind;
import com.github.kdgaming0.scaleme.gui.PresetChoice;
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.settings.Page;
import com.github.kdgaming0.scaleme.gui.settings.SettingsPages;
import com.github.kdgaming0.scaleme.gui.settings.SettingsSnapshot;
import com.github.kdgaming0.scaleme.preview.PreviewHeldItem;
//?}
import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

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

import static com.github.kdgaming0.scaleme.testmod.Steps.*;
import static com.github.kdgaming0.scaleme.testmod.TestStations.*;
import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

// Item overrides, hand presets, override files and their menu pages.
final class OverrideScenes {
    private OverrideScenes() {}

    // Item overrides and presets. A fresh config has no overrides, so each scene adds what it is about.
    static void add(List<Scene> s) {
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
                    addItem("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "Off-hand item", PLAYERS,
                "The shield is about half size. The sword is unchanged.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    addItem("Shields", 0.5F, new Entry(Type.GROUP, "shields"));
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "Switched off", PLAYERS,
                "The Swords override is off: the sword sits in the vanilla spot at normal size.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    addItem("Swords", 1.6F, new Entry(Type.GROUP, "swords")).enabled = false;
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "Name contains", PLAYERS,
                "The sword named Mage Staff is small, matched by the word \"staff\" in its name.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    addItem("Staffs", 0.6F, new Entry(Type.NAME, "staff"));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Name regex", PLAYERS,
                "The sword named Mage Staff is small, matched by the regex ^mage (staff|wand)$.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    addItem("Staffs", 0.6F, Entry.regex("^mage (staff|wand)$"));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Broken regex", PLAYERS,
                "The regex staff( has a mistake, so it matches nothing: the sword is normal size and nothing crashes.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    addItem("Staffs", 0.6F, Entry.regex("staff("));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Unknown entry type", PLAYERS,
                "A pasted code holds an entry of a type this version doesn't know. It is dropped and nothing crashes: "
                        + "the sword is much larger, from the code's other entry.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ItemOverride swords = addItem("Swords", 1.6F, new Entry(Type.GROUP, "swords"), new Entry(Type.ITEM, "minecraft:stick"));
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
                    addItem("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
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
                    addItem("Swords", 2.5F, new Entry(Type.GROUP, "swords"));
                    addItem("Iron sword", 1.8F, new Entry(Type.ITEM, "minecraft:iron_sword"));
                    addItem("Staffs", 0.5F, new Entry(Type.NAME, "staff"));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Item beats group", PLAYERS,
                "Swords (huge) and Iron sword (small) both match; the exact item wins, so the sword is small.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    addItem("Swords", 2.5F, new Entry(Type.GROUP, "swords"));
                    addItem("Iron sword", 0.5F, new Entry(Type.ITEM, "minecraft:iron_sword"));
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "List order breaks ties", PLAYERS,
                "Two overrides match the Mage Staff by name; the one higher in the list (small) wins, so the sword is small, not huge.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    addItem("Mage", 0.5F, new Entry(Type.NAME, "mage"));
                    addItem("Staffs", 2.5F, new Entry(Type.NAME, "staff"));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Preset: Small", PLAYERS,
                "Like Tiny, but larger: the sword sits in the same spot. Click: a slow swing that moves only a little.",
                HandPresets.SMALL::applyToMain).hands(sword, shield)
                .script(click("Click: a slow swing that moves only a little"), pause(30, "Small swing")));
        s.add(new Scene("Overrides", "Preset: Tiny", PLAYERS,
                "The sword and shield are about half size and fully on screen. Click: a slow swing that moves only a little.",
                HandPresets.TINY::applyToMain).hands(sword, shield)
                .script(click("Click: a slow swing that moves only a little"), pause(30, "Small swing")));
        s.add(new Scene("Overrides", "Preset: Legacy", PLAYERS,
                "The sword is a little smaller, higher, closer and nearer the middle, turned slightly. Attack: no cooldown dip.",
                HandPresets.LEGACY::applyToMain).hands(sword, shield)
                .script(click("Attack: no cooldown dip afterwards"), pause(30, "No dip")));
        s.add(new Scene("Overrides", "Preset: Steady", PLAYERS,
                "Vanilla size. Switch items: no dip. Turn and walk: the hand neither lags nor bobs. Click: a normal swing.",
                HandPresets.STEADY::applyToMain).hands(sword, shield).hotbar("bread")
                .script(slot(1, "Switch to the bread: no dip"), slot(0, "Switch back: no dip"), turn(90, 8, "Turn quickly: the hand doesn't lag behind"), turn(-90, 8, "And back"), walk(30, "Walk: the hand doesn't bob"), walkBack(30, "Walk back"), click("Click: a normal swing"), pause(20, "Normal swing")));
        s.add(new Scene("Overrides", "Preset: Still", PLAYERS,
                "Like Steady, but clicking doesn't swing either.",
                HandPresets.STILL::applyToMain).hands(sword, shield)
                .script(click("Click: no swing at all"), pause(20, "Nothing moves"), turn(90, 8, "Turn quickly: no lag"), turn(-90, 8, "And back"), walk(30, "Walk: no bobbing"), walkBack(30, "Walk back")));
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
                    addItem("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                    addItem("Iron sword", 0.5F, new Entry(Type.ITEM, "minecraft:iron_sword")).enabled = false;
                    addItem("Staffs", 0.6F, new Entry(Type.NAME, "staff"));
                    ScaleMeState.session().openList = OverrideKind.ITEMS;
                    PreviewHeldItem.setSlot(0);
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: Custom Hand off", PLAYERS,
                "Item Overrides with Custom Hand off: the back arrow stays clickable, the Swords row and New Override are greyed out, and hovering one says to "
                        + "turn on Custom Hand. The preview has no override button under the item picker.",
                () -> {
                    addItem("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                    ScaleMeState.session().openList = OverrideKind.ITEMS;
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: override page", PLAYERS,
                "Hand tab with the Swords override open: a small back arrow, the name box and an ON button in one row, Applies To "
                        + "with a Swords row and a name box reading staff, + Held / + Group / + Name, then Hand Settings "
                        + "with the Presets field and Copy From Hand Tab, then the Main Hand sliders with Size 1.60. The preview "
                        + "holds a large Iron Sword and has no override button.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeState.session().openList = OverrideKind.ITEMS;
                    ScaleMeState.session().openOverride = addItem("Swords", 1.6F, new Entry(Type.GROUP, "swords"), new Entry(Type.NAME, "staff"));
                    PreviewHeldItem.setSlot(0);
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: group picker", PLAYERS,
                "The Tools override is open with the group picker showing: a dark tray in a gold frame under the + buttons, "
                        + "with two rows of item icons. The pickaxe has a gold check mark (already added); hovering the "
                        + "sword says it is used by Swords.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    addItem("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                    ScaleMeState.session().openList = OverrideKind.ITEMS;
                    ScaleMeState.session().openOverride = addItem("Tools", 0.8F, new Entry(Type.GROUP, "pickaxes"));
                    ScaleMeState.session().groupPickerOpen = true;
                    PreviewHeldItem.setSlot(1);
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: regex entries", PLAYERS,
                "The Staffs override is open with two name boxes, both with a yellow .* button: ^mage (staff|wand)$ in white "
                        + "and staff( in red. The hint under the preview says the item doesn't use this override in game.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeState.session().openList = OverrideKind.ITEMS;
                    ScaleMeState.session().openOverride = addItem("Staffs", 0.6F, Entry.regex("^mage (staff|wand)$"), Entry.regex("staff("));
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
                    addItem("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                    addMob("Arrows", 3.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "arrow"));
                    addPlayer("Techno", 2.0F, 2.0F, new PlayerOverride.Entry("technoblade"));
                    saveReadBackCancel(0);
                }).hands(sword, shield));
        //?}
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
}
