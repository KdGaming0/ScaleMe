package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.util.HypixelLocation;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.function.Consumer;

// One step of the test: settings to apply, where to stand, and what should be visible.
public final class Scene {
    final String group;
    final String name;
    final Station station;
    final String expected;
    final Runnable settings;
    CameraType camera = CameraType.FIRST_PERSON;
    HypixelLocation.Zone zone = HypixelLocation.Zone.OFF_HYPIXEL;
    // The SkyBlock island faked with an OPEN zone; null for none.
    String skyblockArea;
    String mainHand = "air";
    String offHand = "air";
    String head = "air";
    boolean onFire;
    boolean frozen;
    String[] effects = new String[0];
    int menuPage = -1;
    Runnable menuOpened = () -> {};
    int classicMenuTab = -1;
    boolean inventory;
    Consumer<Minecraft> everyTick = client -> {};
    Boolean blocking;
    // Place in the full scene list, 1-based, set by TestScenes.all().
    int number;
    // What the player or the world does while the scene is shown, looped. Empty: nothing happens by itself.
    List<Step> script = List.of();
    // Items for hotbar slots 1 to 8, for scripts that switch slots. Slot 0 is the main hand.
    String[] hotbar = new String[0];
    String hookOff;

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

    // An item id for the player's head slot, such as "carved_pumpkin". Empty otherwise.
    public Scene head(String head) {
        this.head = head;
        return this;
    }

    // Keeps the player burning for the whole scene.
    public Scene onFire() {
        this.onFire = true;
        return this;
    }

    // Keeps the player fully frozen, as if standing in powder snow, for the whole scene.
    public Scene frozen() {
        this.frozen = true;
        return this;
    }

    // Effect ids to give the player, such as "haste". Effects are cleared otherwise.
    public Scene effects(String... effects) {
        this.effects = effects;
        return this;
    }

    // Opens the live settings menu on this tab (0 Size, 1 Name Tags, 2 Hand, 3 View) once the scene is set up.
    public Scene menu(int page) {
        this.menuPage = page;
        return this;
    }

    // Runs once the live settings menu is open, for state the menu resets when it opens.
    public Scene menuOpened(Runnable menuOpened) {
        this.menuOpened = menuOpened;
        return this;
    }

    // Opens MidnightLib's menu (/scaleme config) on this tab (0 Size & Name Tags, 1 Hand, ...) once the scene is set up.
    public Scene classicMenu(int tab) {
        this.classicMenuTab = tab;
        return this;
    }

    // Opens the survival inventory once the scene is set up.
    public Scene inventory() {
        this.inventory = true;
        return this;
    }

    // Runs on the client every tick while the scene is shown, for state that wears off on its own.
    public Scene everyTick(Consumer<Minecraft> everyTick) {
        this.everyTick = everyTick;
        return this;
    }

    // Treats this optional hook feature (a HookFeatures name) as turned off by another mod, for the scene only.
    public Scene hookOff(String feature) {
        this.hookOff = feature;
        return this;
    }

    /**
     * What happens during the scene, step by step, looped: built with {@link Steps}. Auto mode performs every step;
     * press P to do them yourself instead.
     */
    public Scene script(Step... steps) {
        this.script = List.of(steps);
        return this;
    }

    // Items for hotbar slots 1, 2, ... (slot 0 holds the main hand item), so a script can switch to them.
    public Scene hotbar(String... items) {
        this.hotbar = items;
        return this;
    }

    public Scene zone(HypixelLocation.Zone zone) {
        this.zone = zone;
        return this;
    }

    // On SkyBlock, on this island (1.21.9 and newer).
    public Scene skyblockArea(String area) {
        this.zone = HypixelLocation.Zone.OPEN;
        this.skyblockArea = area;
        return this;
    }

    // Smoke runs check that your main hand shows the sword block pose, or doesn't.
    public Scene blocking(boolean blocking) {
        this.blocking = blocking;
        return this;
    }
}
