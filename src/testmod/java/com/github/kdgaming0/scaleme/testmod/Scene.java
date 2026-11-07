package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.util.HypixelLocation;
import net.minecraft.client.CameraType;

// One step of the test: settings to apply, where to stand, and what should be visible.
public final class Scene {
    final String group;
    final String name;
    final Station station;
    final String expected;
    final Runnable settings;
    CameraType camera = CameraType.FIRST_PERSON;
    HypixelLocation.Zone zone = HypixelLocation.Zone.OFF_HYPIXEL;
    String mainHand = "air";
    String offHand = "air";
    String[] effects = new String[0];

    public Scene(String group, String name, Station station, String expected, Runnable settings) {
        this.group = group;
        this.name = name;
        this.station = station;
        this.expected = expected;
        this.settings = settings;
    }

    public Scene camera(CameraType camera) {
        this.camera = camera;
        return this;
    }

    // Item ids for the player's hands, such as "iron_sword". Hands are empty otherwise.
    public Scene hands(String mainHand, String offHand) {
        this.mainHand = mainHand;
        this.offHand = offHand;
        return this;
    }

    // Effect ids to give the player, such as "haste". Effects are cleared otherwise.
    public Scene effects(String... effects) {
        this.effects = effects;
        return this;
    }

    public Scene zone(HypixelLocation.Zone zone) {
        this.zone = zone;
        return this;
    }
}
