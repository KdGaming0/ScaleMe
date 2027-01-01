package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.override.ItemOverride.Entry;
import com.github.kdgaming0.scaleme.config.override.ItemOverride.Type;
import com.github.kdgaming0.scaleme.config.override.ItemOverrides;
import com.github.kdgaming0.scaleme.config.override.MobOverride;
import com.github.kdgaming0.scaleme.config.override.MobOverrides;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.github.kdgaming0.scaleme.config.PasteBackup;
import com.github.kdgaming0.scaleme.config.override.PlayerOverrides;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.ShareCode;
import com.github.kdgaming0.scaleme.config.SharePart;
import com.github.kdgaming0.scaleme.preset.UserHandPreset;
import com.github.kdgaming0.scaleme.preset.UserHandPresets;
import com.github.kdgaming0.scaleme.preset.HandPresets;
//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.ShareChoice;
import com.github.kdgaming0.scaleme.gui.settings.Page;
import com.github.kdgaming0.scaleme.gui.settings.SettingsPages;
//?}
import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.TestStations.*;
import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

// Share codes: copying, pasting, undo and the menu's Share page.
final class ShareScenes {
    private ShareScenes() {}

    // Share codes: parts, round trips, repair, errors and undo. Codes are read straight from text, never the clipboard.
    static void add(List<Scene> s) {
        s.add(new Scene("Share", "Parts match the tabs", PLAYERS,
                "Nothing changes in the world. The log has no SMOKE PROBLEM lines: every shared setting is in exactly one part, "
                        + "the notices in none, and each menu tab's settings are in that tab's part.", ShareScenes::checkShareParts));
        s.add(new Scene("Share", "Round trip", PLAYERS,
                "Every part was copied as one code, everything reset and the code pasted: you are twice as tall, name tags "
                        + "are one and a half times as large, and Technoblade is three times as tall. The log has no SMOKE PROBLEM lines.", () -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    ScaleMeConfig.nameTagScale = 1.5F;
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemSize = 1.4F;
                    ScaleMeConfig.fireOverlayOpacity = 40;
                    addItem("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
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
                            + "\"nametags\":{\"showOwnNameTag\":true},"
                            + "\"view\":{\"hideOtherPlayersMode\":\"FUTURE_MODE\"}}}"));
                    if (ScaleMeConfig.ownerScale != 5.0F || ScaleMeConfig.othersScale != 1.0F
                            || ScaleMeConfig.showOwnNameTag != ScaleMeConfig.OwnNameTag.THIRD_PERSON
                            || ScaleMeConfig.hideOtherPlayersMode != ScaleMeConfig.HideOtherPlayers.OFF)
                        TestSmoke.problem("share code: the hand-edited code gave owner {}, others {}, ownTag {}, hide {}",
                                ScaleMeConfig.ownerScale, ScaleMeConfig.othersScale, ScaleMeConfig.showOwnNameTag, ScaleMeConfig.hideOtherPlayersMode);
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
                    addItem("Staffs", 0.6F, new Entry(Type.NAME, "staff"));
                    String code = ShareCode.encode("Theirs", List.of(SharePart.SIZE, SharePart.HAND, SharePart.ITEMS));
                    TestConfig.reset();
                    ScaleMeConfig.ownerScale = 1.5F;
                    addItem("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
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
}
