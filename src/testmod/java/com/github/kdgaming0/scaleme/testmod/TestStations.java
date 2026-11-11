package com.github.kdgaming0.scaleme.testmod;

import net.minecraft.world.item.Items;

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

    public static final Station CAMERA_WALLS = new Station("Camera walls", -57, b -> {
        // You stand at z -6.5: one wall 1.5 blocks to your right, one 3.5 blocks behind you.
        b.wall(2, 2, -12, -1, 4);
        b.wall(-3, 2, -10, -10, 4);
    });

    public static final List<Station> ALL = List.of(PLAYERS, ARMOR_STANDS, NPC_LABELS, ITEMS_AND_MOBS, CULLING, ZONES, DROPPED_ITEMS,
            CAMERA_WALLS);

    private TestStations() {}
}
