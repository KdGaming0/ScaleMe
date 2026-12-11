package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.github.kdgaming0.scaleme.preset.HandPresets;
import net.minecraft.world.entity.Mob;

import java.util.ArrayList;
import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

/**
 * Dedicated screenshot scenes for the README images. Launch with:
 * {@code ./gradlew :26.3:runTestWorld -Pgroup=Readme}
 * <p>
 * Press {@code H} once to hide the test panel, {@code ←}/{@code →} to step through the 6 shots, and {@code F2} (or a
 * screen recorder for the hero GIF) to capture each one.
 */
final class ReadmeScenes {
    static final boolean ENABLED = "readme".equalsIgnoreCase(System.getProperty("scaleme.test.group", "").trim());

    private static final Station SIZE = new Station("README Size", 0, b -> {
        b.otherPlayer("Etho", -1.5D);
        // Iron helmet keeps the zombie from burning in daylight.
        Mob zombie = b.mob("zombie", null, 1.5D, 0.5D);
        b.mobWearsHead(zombie, "iron_helmet");
        b.mob("cow", null, 4.0D);
    });

    private static final Station NAME_TAGS = new Station("README Name Tags", 25, b -> {
        b.otherPlayer("Notch", -2.5D);
        b.npc("ScaleTestNpcA", 2.5D);
        b.otherPlayer("Dream", -1.5D, 16.0D);
        b.farLabel("12 blocks", 1.5D, 12.0D);
        b.farLabel("24 blocks", 3.5D, 24.0D);
    });

    private static final Station OVERRIDES = new Station("README Overrides", 50, b -> {
        b.otherPlayer("Technoblade", -3.0D);
        b.otherPlayer("MumboJumbo", 0.0D);
        b.otherPlayer("Grian", 3.0D);
    });

    private ReadmeScenes() {}

    static List<Station> stations() {
        return List.of(SIZE, NAME_TAGS, OVERRIDES);
    }

    static List<Scene> all() {
        List<Scene> s = new ArrayList<>();

        s.add(new Scene("Readme", "1. hero.webp (Menu GIF)", SIZE,
                "Press H to hide this panel, then run /scaleme, drag a Size slider and a Hand slider, and record the live preview updating.",
                () -> {
                    ScaleMeConfig.ownerScale = 0.7F;
                    ScaleMeConfig.customHandEnabled = true;
                }).hands("diamond_sword", "shield"));

        s.add(new Scene("Readme", "2. size.webp", SIZE,
                "Tiny you (0.45x) next to Etho (1x), a giant zombie (2.2x) and a small cow (0.5x). Walk closer or adjust camera, press H/F1, then F2.",
                () -> {
                    ScaleMeConfig.ownerScale = 0.45F;
                    ScaleMeConfig.othersScale = 1.0F;
                    ScaleMeConfig.hostileMobScale = 2.2F;
                    ScaleMeConfig.passiveMobScale = 0.5F;
                }).camera(BACK).hands("diamond_sword", "air"));

        s.add(new Scene("Readme", "3. name-tags.webp", NAME_TAGS,
                "Name tags kept readable at distance and following resized players/NPCs, with text shadow. Press H/F1, then F2.",
                () -> {
                    ScaleMeConfig.othersScale = 2.0F;
                    ScaleMeConfig.npcScale = 0.5F;
                    ScaleMeConfig.moveNameTagWithScale = true;
                    ScaleMeConfig.nameTagDistanceSize = 100;
                    ScaleMeConfig.nameTagShadow = true;
                    ScaleMeConfig.nameTagBackground = 140;
                }));

        s.add(new Scene("Readme", "4. custom-hand.webp", SIZE,
                "Live menu on the Hand tab with the Small preset active. Switch presets or click Swing in the preview to capture custom-hand.webp.",
                HandPresets.SMALL::applyToMain)
                .hands("diamond_sword", "totem_of_undying").menu(2));

        s.add(new Scene("Readme", "5. sword-blocking.webp", SIZE,
                "1.8 sword block pose held automatically in first person (or hold right-click). Press H, then F2.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.swordBlocking = true;
                    ScaleMeConfig.blockPose = ScaleMeConfig.BlockPose.AUTO;
                    ScaleMeConfig.swingWhileBlocking = true;
                    TestConfig.showBlockPose(true);
                }).hands("diamond_sword", "air"));

        s.add(new Scene("Readme", "6. overrides.webp", OVERRIDES,
                "Player override makes Technoblade 2x while MumboJumbo and Grian stay normal size. Press H/F1, then F2.",
                () -> addPlayer("Technoblade", 2.0F, 1.3F, new PlayerOverride.Entry("Technoblade"))));

        for (int i = 0; i < s.size(); i++) s.get(i).number = i + 1;
        return s;
    }
}
