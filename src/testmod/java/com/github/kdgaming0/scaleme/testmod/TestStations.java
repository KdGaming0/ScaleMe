package com.github.kdgaming0.scaleme.testmod;

import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

// Everything standing in the test world. To add one: declare a Station here and list it in ALL.
// Fake players must have unique names across stations, and an NPC name must not be a real account.
public final class TestStations {
    public static final Station PLAYERS = new Station("Players", -45, b -> {
        b.otherPlayer("Notch", -2);
        b.npc("ScaleTestNpcA", 2);
    });

    public static final Station ARMOR_STANDS = new Station("Armor stands", -25, b -> {
        // Two labels on an NPC, a stack of labels, and a stand with nothing near it.
        b.labelledNpc("ScaleTestNpcB", -5);
        b.labelStand("NPC low", -5, 0.2D);
        b.labelStand("NPC high", -5, 0.5D);
        b.labelStand("Stack bottom", 0, 0.0D);
        b.labelStand("Stack middle", 0, 0.3D);
        b.labelStand("Stack top", 0, 0.6D);
        b.stand("Lone stand", 5, 0.0D);
    });

    public static final Station NPC_LABELS = new Station("NPC labels", 55, b -> {
        // Left: every line is a stand, as on Hypixel. Right: the NPC's own tag is the bottom line, with stands above it.
        b.labelledNpc("ScaleTestNpcD", -4);
        b.labelStand("Stand low", -4, 0.2D);
        b.labelStand("Stand high", -4, 0.5D);
        b.npc("ScaleTestNpcE", 4);
        b.labelStand("Above tag low", 4, 0.2D);
        b.labelStand("Above tag high", 4, 0.5D);
    });

    public static final Station ITEMS_AND_MOBS = new Station("Items and mobs", -5, b -> {
        b.item(Items.DIAMOND, "Named item", -5);
        b.item(Items.IRON_INGOT, null, -2);
        b.item(Items.GRASS_BLOCK, "Named block", 2);
        b.namedMob("Named mob", 5);
    });

    public static final Station CULLING = new Station("Culling", 15, b -> {
        b.otherPlayer("jeb_", 0);
        b.labelStand("High stack bottom", 3, 0.0D);
        b.labelStand("High stack top", 3, 0.5D);
    });

    public static final Station ZONES = new Station("Hypixel zones", 35, b -> {
        b.otherPlayer("Dream", -4);
        b.labelledNpc("ScaleTestNpcC", 0);
        b.labelStand("Zone NPC label", 0, 0.2D);
        b.item(Items.DIAMOND, "Zone item", 4);
    });

    public static final Station DROPPED_ITEMS = new Station("Dropped items", 5, b -> {
        // Between the item and culling stations, so kept narrow. Flat items on the left, blocks on the right.
        b.item(Items.DIAMOND, "Flat item", -2);
        b.item(Items.IRON_INGOT, null, -1, 16);
        b.item(Items.TORCH, null, 0);
        b.item(Items.OAK_SLAB, null, 1);
        b.item(Items.GRASS_BLOCK, "Block", 2);
        b.item(Items.STONE, null, 3, 32);
        b.item(Items.PLAYER_HEAD, null, 4);
    });

    public static final Station NAME_TAGS = new Station("Name tags", -35, b -> {
        // Left: floating text 7, 14, 22 and 37 blocks away, spread out. Right: an NPC behind a wall.
        b.labelStand("7 blocks", -1, 0.0D);
        b.farLabel("14 blocks", -4, 7);
        b.farLabel("22 blocks", -10, 15);
        b.farLabel("37 blocks", -22, 30);
        b.npc("ScaleTestNpcF", 3);
        b.wall(2, 4, -3, -3, 4);
    });

    public static final Station CAMERA_WALLS = new Station("Camera walls", -57, b -> {
        // You stand at z -6.5, with a wall 3.5 blocks behind you.
        b.wall(-3, 2, -10, -10, 4);
    });

    public static final Station MOBS = new Station("Mobs", 25, b -> {
        // One mob of each kind, named after its kind, from hostile on the left to the boss on the right.
        b.mob("creeper", "Hostile", -4);
        b.mob("wolf", "Neutral", -1.5D);
        b.mob("pig", "Passive", 1);
        // An Elder Guardian rather than the Wither, whose boss bar would show in other stations' scenes.
        b.mob("elder_guardian", "Boss", 4);
    });

    public static final Station DRAGON = new Station("Dragon", -15, b -> {
        // Set back, because its wings span 16 blocks. With no AI it stays still, and outside the End it has no boss bar.
        b.mob("ender_dragon", "Dragon", 0, 10);
        // In front, where the dragon leaves room: a husk on a horse, a pig tied to a fence with a label stand riding it, and
        // a creeper under a label stack whose top is more than 2 blocks above it.
        b.rider("husk", "horse", -4);
        b.ridingLabel("Riding label", b.leashedMob("pig", 0, 1.5D));
        b.mob("creeper", null, 4);
        b.labelStand("Tall stack 1", 4, 2.3D);
        b.labelStand("Tall stack 2", 4, 2.8D);
        b.labelStand("Tall stack 3", 4, 3.3D);
        b.labelStand("Tall stack 4", 4, 3.8D);
    });

    public static final Station MOB_LABELS = new Station("Mob labels", 45, b -> {
        // Left: a creeper labelled by two stands, as on SkyBlock. Right: a pig with its own custom name.
        b.mob("creeper", null, -3);
        b.labelStand("[Lv5] Test Creeper", -3, 0.2D);
        b.labelStand("Label top", -3, 0.5D);
        b.mob("pig", "Zealot Pig", 3);
    });

    public static final Station PLAYER_OVERRIDES = new Station("Player overrides", 65, b -> {
        // Two real players, so an override can catch one, and an NPC known only by the label above it, as on Hypixel.
        b.otherPlayer("Technoblade", -4);
        b.labelledNpc("ScaleTestNpcG", 0);
        b.labelStand("Banker", 0, 0.2D);
        b.labelStand("CLICK", 0, 0.5D);
        b.otherPlayer("Grian", 4);
    });

    // A horse in front of you for Steps.ride, with nothing else near it, so "nearest horse" is always this one.
    public static final Station RIDING = new Station("Riding", -76, b -> b.mob("horse", null, 0, 1.5D));

    public static final Station HELD_ITEMS = new Station("Held items", -66, b -> {
        // A player, an NPC and a husk (it doesn't burn in daylight), each with a sword and a shield.
        // Kept off the centre, where your own player would hide them.
        b.otherPlayer("MumboJumbo", -4.5D);
        b.playerHolds("MumboJumbo", "iron_sword", "shield");
        b.npc("ScaleTestNpcH", 2.0D);
        b.playerHolds("ScaleTestNpcH", "iron_sword", "shield");
        b.mobHolds(b.mob("husk", null, 4, 0.0D), "iron_sword", "shield");
    });

    public static final Station OTHER_ENTITIES = new Station("Other entities", 75, b -> {
        // Left to right: a named minecart, a boat, an item frame on a wall, an arrow in the air and floating display text.
        b.summon("minecart", "Minecart", -5, 0.0D, "");
        b.boat(-2.5D);
        b.itemFrame(Items.DIAMOND, 0);
        b.summon("arrow", null, 2.5D, 1.0D, "");
        b.textDisplay("Display text", 5, 1.5D);
    });

    // Only built for the Profile World run: rows of mobs behind the middle stations, half of them named, so the work
    // done per entity is large enough to measure.
    public static final Station CROWD = new Station("Crowd", 0, b -> {
        String[] types = {"pig", "cow", "sheep", "husk", "wolf"};
        int count = 0;
        for (int row = 0; row < 5; row++) {
            for (int column = -4; column <= 4; column++) {
                String name = count % 2 == 0 ? "Crowd " + count : null;
                b.mob(types[count % types.length], name, column * 3.0D, 4.0D + row * 2.0D);
                count++;
            }
        }
    });

    public static final List<Station> ALL = all();

    private static List<Station> all() {
        if (ReadmeScenes.ENABLED) return ReadmeScenes.stations();
        List<Station> all = new ArrayList<>(List.of(PLAYERS, ARMOR_STANDS, NPC_LABELS, ITEMS_AND_MOBS, CULLING, ZONES, DROPPED_ITEMS,
                CAMERA_WALLS, NAME_TAGS, MOBS, MOB_LABELS, DRAGON, PLAYER_OVERRIDES, HELD_ITEMS, OTHER_ENTITIES, RIDING));
        if (TestProfile.ENABLED) all.add(CROWD);
        return all;
    }

    private TestStations() {}
}
