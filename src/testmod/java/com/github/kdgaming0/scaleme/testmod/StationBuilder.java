package com.github.kdgaming0.scaleme.testmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
// EntityType.create takes a spawn reason from 1.21.2.
//? if >=1.21.2
import net.minecraft.world.entity.EntitySpawnReason;
//? if >=26.2 {
import net.minecraft.world.entity.EntityTypes;
//?} else {
/*import net.minecraft.world.entity.EntityType;
*///?}
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//? if >=1.21.11 {
import net.minecraft.world.entity.animal.pig.Pig;
//?} else
//import net.minecraft.world.entity.animal.Pig;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

// Places test entities relative to a station. dx is in blocks from its centre, positive to the viewer's right.
public final class StationBuilder {
    // Names placed so far, so smoke mode can check them without its own list.
    static final Set<String> REAL_PLAYERS = new HashSet<>();
    static final Set<String> NPCS = new HashSet<>();

    private static final String HIDDEN_TAG_TEAM = "scaleme_hidden_tag";

    private final MinecraftServer server;
    private final ServerLevel level;
    private final int originX;

    StationBuilder(MinecraftServer server, int originX) {
        this.server = server;
        this.level = server.overworld();
        this.originX = originX;
    }

    // Needs a real account name: only those get the version 4 UUID that the mod treats as a player.
    public void otherPlayer(String accountName, double dx) {
        REAL_PLAYERS.add(accountName);
        fakePlayer(accountName, dx);
    }

    // Needs a name with no real account: Carpet then gives it an offline UUID, which the mod treats as an NPC.
    public void npc(String unusedName, double dx) {
        NPCS.add(unusedName);
        fakePlayer(unusedName, dx);
    }

    // An NPC labelled the way Hypixel does it: its own tag is hidden, so stands above it carry every visible line.
    public void labelledNpc(String unusedName, double dx) {
        npc(unusedName, dx);
        TestWorld.command(server, "team add " + HIDDEN_TAG_TEAM);
        TestWorld.command(server, "team modify " + HIDDEN_TAG_TEAM + " nametagVisibility never");
        // Teams match names exactly, and Carpet lowercases fake player names on older versions.
        TestWorld.command(server, "team join " + HIDDEN_TAG_TEAM + " " + unusedName);
        TestWorld.command(server, "team join " + HIDDEN_TAG_TEAM + " " + unusedName.toLowerCase(Locale.ROOT));
    }

    public void labelStand(String name, double dx, double height) {
        ArmorStand stand = stand(name, dx, height);
        stand.setInvisible(true);
    }

    public ArmorStand stand(String name, double dx, double height) {
        ArmorStand stand = new ArmorStand(level, x(dx), TestWorld.FLOOR_Y + height, 0.5D);
        stand.setNoGravity(true);
        named(stand, name);
        level.addFreshEntity(stand);
        return stand;
    }

    // Floating text further out than the station line, up to dz 30 (the chunks loaded for the test world).
    public void farLabel(String name, double dx, double dz) {
        ArmorStand stand = new ArmorStand(level, x(dx), TestWorld.FLOOR_Y, 0.5D + dz);
        stand.setNoGravity(true);
        stand.setInvisible(true);
        named(stand, name);
        level.addFreshEntity(stand);
    }

    // A null name leaves the item without a tag.
    public void item(Item item, String name, double dx) {
        item(item, name, dx, 1);
    }

    public void item(Item item, String name, double dx, int count) {
        ItemEntity entity = new ItemEntity(level, x(dx), TestWorld.FLOOR_Y, 0.5D, new ItemStack(item, count), 0.0D, 0.0D, 0.0D);
        entity.setNeverPickUp();
        entity.setUnlimitedLifetime();
        if (name != null) named(entity, name);
        level.addFreshEntity(entity);
    }

    // A wall of blocks from the floor up. Blocks aren't cleared on rebuild, so a wall must stay where it is.
    public void wall(int dxFrom, int dxTo, int zFrom, int zTo, int height) {
        int xFrom = (int) Math.floor(x(dxFrom));
        int xTo = (int) Math.floor(x(dxTo));
        int top = TestWorld.FLOOR_Y + height - 1;
        TestWorld.command(server, String.format(Locale.ROOT, "fill %d %d %d %d %d %d minecraft:stone_bricks",
                xFrom, TestWorld.FLOOR_Y, zFrom, xTo, top, zTo));
    }

    public void namedMob(String name, double dx) {
        // The entity type constants moved to EntityTypes in 26.2.
        //? if >=26.2 {
        Pig pig = new Pig(EntityTypes.PIG, level);
        //?} else {
        /*Pig pig = new Pig(EntityType.PIG, level);
        *///?}
        pig.setPos(x(dx), TestWorld.FLOOR_Y, 0.5D);
        pig.setNoAi(true);
        named(pig, name);
        level.addFreshEntity(pig);
    }

    // A still mob by type id, such as "creeper", facing the viewer. A null name leaves it without a tag.
    public void mob(String typeId, String name, double dx) {
        mob(typeId, name, dx, 0.0D);
    }

    // dz moves it further from the viewer, for mobs too big for the station line.
    public Mob mob(String typeId, String name, double dx, double dz) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.tryParse("minecraft:" + typeId)).orElseThrow();
        // EntityType.create takes a spawn reason from 1.21.2.
        //? if >=1.21.2 {
        Entity entity = type.create(level, EntitySpawnReason.LOAD);
        //?} else
        //Entity entity = type.create(level);
        if (!(entity instanceof Mob mob)) throw new IllegalArgumentException(typeId + " is not a mob");
        mob.setPos(x(dx), TestWorld.FLOOR_Y, 0.5D + dz);
        mob.setYRot(180.0F);
        mob.setYHeadRot(180.0F);
        mob.setYBodyRot(180.0F);
        mob.setNoAi(true);
        mob.setPersistenceRequired();
        if (name != null) named(mob, name);
        level.addFreshEntity(mob);
        return mob;
    }

    // A still mob riding another, such as a husk on a horse.
    public void rider(String riderTypeId, String vehicleTypeId, double dx) {
        Mob vehicle = mob(vehicleTypeId, null, dx, 0.0D);
        mob(riderTypeId, null, dx, 0.0D).startRiding(vehicle);
    }

    // A still mob on a lead tied to a fence post fenceDx blocks along. The fence block stays after a rebuild.
    public Mob leashedMob(String typeId, double dx, double fenceDx) {
        Mob mob = mob(typeId, null, dx, 0.0D);
        BlockPos fence = BlockPos.containing(x(fenceDx), TestWorld.FLOOR_Y, 0.5D);
        TestWorld.command(server, String.format(Locale.ROOT, "setblock %d %d %d minecraft:oak_fence", fence.getX(), fence.getY(), fence.getZ()));
        mob.setLeashedTo(LeashFenceKnotEntity.getOrCreateKnot(level, fence), true);
        return mob;
    }

    // An invisible label stand riding the mob, as some servers label their mobs.
    public void ridingLabel(String name, Mob mob) {
        ArmorStand stand = new ArmorStand(level, mob.getX(), mob.getY(), mob.getZ());
        stand.setInvisible(true);
        named(stand, name);
        level.addFreshEntity(stand);
        stand.startRiding(mob);
    }

    private void fakePlayer(String name, double dx) {
        // Facing 180 turns them north, towards the viewer.
        String position = String.format(Locale.ROOT, "%.2f %d 0.5", x(dx), TestWorld.FLOOR_Y);
        if (server.getPlayerList().getPlayerByName(name) == null) {
            TestWorld.command(server, "player " + name + " spawn at " + position + " facing 180 0");
        } else {
            TestWorld.command(server, "tp " + name + " " + position + " 180 0");
        }
    }

    // The viewer looks south, so east (positive x) is on their left.
    private double x(double dx) {
        return originX + 0.5D - dx;
    }

    private static void named(Entity entity, String name) {
        entity.setCustomName(Component.literal(name));
        entity.setCustomNameVisible(true);
    }
}
