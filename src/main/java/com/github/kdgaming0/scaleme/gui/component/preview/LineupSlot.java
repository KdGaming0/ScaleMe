package com.github.kdgaming0.scaleme.gui.component.preview;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.util.EntityScales;
import com.github.kdgaming0.scaleme.util.PlayerScales;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
// The entity type constants moved to EntityTypes in 26.2.
//? if >=26.2
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * One entity of the Scale page's lineup.
 */
public record LineupSlot(Entity entity, Component label, @Nullable Component nameTag, PreviewTarget target) {
    private static final int FIRST_ID = -1_000_000;
    private static final int NPC_UUID_VERSION = 2;
    private static final float OTHER_YAW = 115.0F;

    public static Map<LineupGroup, List<LineupSlot>> create(Minecraft minecraft) {
        ClientLevel level = Objects.requireNonNull(minecraft.level);
        Player self = Objects.requireNonNull(minecraft.player);
        int[] nextId = {FIRST_ID};

        RemotePlayer other = withId(new RemotePlayer(level, new GameProfile(uuidWithVersion(4), "Steve")), nextId);
        RemotePlayer npc = withId(new RemotePlayer(level, new GameProfile(uuidWithVersion(NPC_UUID_VERSION), "NPC")), nextId);
        LineupSlot npcSlot = new LineupSlot(npc, label("npc"), npc.getDisplayName(), PreviewTarget.NPC);

        Map<LineupGroup, List<LineupSlot>> groups = new EnumMap<>(LineupGroup.class);
        groups.put(LineupGroup.PLAYERS, List.of(
                new LineupSlot(self, label("you"), self.getDisplayName(), PreviewTarget.OWN_PLAYER),
                new LineupSlot(other, label("other_player"), other.getDisplayName(), PreviewTarget.OTHER_PLAYER),
                npcSlot));

        List<LineupSlot> labels = new ArrayList<>();
        labels.add(npcSlot);
        ArmorStand stand = withId(new ArmorStand(level, 0.0D, 0.0D, 0.0D), nextId);
        stand.setInvisible(true);
        labels.add(new LineupSlot(stand, label("floating_text"), label("floating_text_tag"), PreviewTarget.ARMOR_STAND));
        //? if >=26.2 {
        Entity pig = create(level, EntityTypes.PIG, nextId);
        //?} else
        //Entity pig = create(level, EntityType.PIG, nextId);
        if (pig != null)
            labels.add(new LineupSlot(pig, label("mob"), pig.getDisplayName(), PreviewTarget.MOB));
        groups.put(LineupGroup.LABELS, List.copyOf(labels));

        List<LineupSlot> mobs = new ArrayList<>();
        //? if >=26.2 {
        mob(mobs, level, EntityTypes.ZOMBIE, "hostile_mob", PreviewTarget.HOSTILE_MOB, nextId);
        mob(mobs, level, EntityTypes.WOLF, "neutral_mob", PreviewTarget.NEUTRAL_MOB, nextId);
        mob(mobs, level, EntityTypes.PIG, "passive_mob", PreviewTarget.PASSIVE_MOB, nextId);
        mob(mobs, level, EntityTypes.WITHER, "boss_mob", PreviewTarget.BOSS_MOB, nextId);
        //?} else {
        /*mob(mobs, level, EntityType.ZOMBIE, "hostile_mob", PreviewTarget.HOSTILE_MOB, nextId);
        mob(mobs, level, EntityType.WOLF, "neutral_mob", PreviewTarget.NEUTRAL_MOB, nextId);
        mob(mobs, level, EntityType.PIG, "passive_mob", PreviewTarget.PASSIVE_MOB, nextId);
        mob(mobs, level, EntityType.WITHER, "boss_mob", PreviewTarget.BOSS_MOB, nextId);
        *///?}
        groups.put(LineupGroup.MOBS, List.copyOf(mobs));

        groups.put(LineupGroup.ITEMS, List.of(
                item(level, Items.APPLE, nextId),
                item(level, Items.IRON_SWORD, nextId),
                item(level, Items.GRASS_BLOCK, nextId)));

        List<LineupSlot> others = new ArrayList<>();
        //? if >=26.2 {
        other(others, level, EntityTypes.OAK_BOAT, nextId);
        other(others, level, EntityTypes.MINECART, nextId);
        other(others, level, EntityTypes.ARROW, nextId);
        //?} else {
        /*other(others, level, EntityType.OAK_BOAT, nextId);
        other(others, level, EntityType.MINECART, nextId);
        other(others, level, EntityType.ARROW, nextId);
        *///?}
        groups.put(LineupGroup.OTHER, List.copyOf(others));
        return groups;
    }

    public static List<LineupSlot> heldItems(Minecraft minecraft) {
        ClientLevel level = Objects.requireNonNull(minecraft.level);
        Player self = Objects.requireNonNull(minecraft.player);
        int[] nextId = {FIRST_ID - 3000};
        RemotePlayer you = withId(new RemotePlayer(level, self.getGameProfile()), nextId);
        RemotePlayer other = withId(new RemotePlayer(level, new GameProfile(uuidWithVersion(4), "Steve")), nextId);
        RemotePlayer npc = withId(new RemotePlayer(level, new GameProfile(uuidWithVersion(NPC_UUID_VERSION), "NPC")), nextId);
        PlayerScales.previewOwner(you);

        List<LineupSlot> slots = new ArrayList<>();
        slots.add(new LineupSlot(you, label("you"), self.getDisplayName(), PreviewTarget.OWN_PLAYER));
        slots.add(new LineupSlot(other, label("other_player"), other.getDisplayName(), PreviewTarget.OTHER_PLAYER));
        slots.add(new LineupSlot(npc, label("npc"), npc.getDisplayName(), PreviewTarget.NPC));
        //? if >=26.2 {
        mob(slots, level, EntityTypes.ZOMBIE, "mob", PreviewTarget.HOSTILE_MOB, nextId);
        //?} else
        //mob(slots, level, EntityType.ZOMBIE, "mob", PreviewTarget.HOSTILE_MOB, nextId);
        return List.copyOf(slots);
    }

    public void hold(ItemStack mainHand, ItemStack offHand) {
        if (!(entity instanceof LivingEntity living) || entity == Minecraft.getInstance().player) return;
        if (living.getMainHandItem() != mainHand) living.setItemSlot(EquipmentSlot.MAINHAND, mainHand);
        if (living.getOffhandItem() != offHand) living.setItemSlot(EquipmentSlot.OFFHAND, offHand);
    }

    public static List<LineupSlot> forTypes(Minecraft minecraft, List<EntityType<?>> types, int limit) {
        ClientLevel level = Objects.requireNonNull(minecraft.level);
        int[] nextId = {FIRST_ID - 1000};
        List<LineupSlot> slots = new ArrayList<>();
        for (EntityType<?> type : types) {
            if (slots.size() >= limit) break;
            Entity entity = create(level, type, nextId);
            if (entity instanceof Mob || isOther(entity)) {
                // Other entities show no name tag in game.
                boolean living = entity instanceof LivingEntity;
                if (!living) face(entity);
                slots.add(new LineupSlot(entity, entity.getDisplayName(), living ? entity.getDisplayName() : null, PreviewTarget.MOB_OVERRIDE));
            }
        }
        return List.copyOf(slots);
    }

    /**
     * Other players with these names, for a player override's lineup.
     */
    public static List<LineupSlot> forNames(Minecraft minecraft, List<String> names, int limit) {
        ClientLevel level = Objects.requireNonNull(minecraft.level);
        int[] nextId = {FIRST_ID - 2000};
        List<LineupSlot> slots = new ArrayList<>();
        for (String name : names) {
            if (slots.size() >= limit) break;
            // Profile names are at most 16 characters.
            String profileName = name.length() > 16 ? name.substring(0, 16) : name;
            RemotePlayer player = withId(new RemotePlayer(level, new GameProfile(uuidWithVersion(4), profileName)), nextId);
            slots.add(new LineupSlot(player, player.getDisplayName(), player.getDisplayName(), PreviewTarget.PLAYER_OVERRIDE));
        }
        return List.copyOf(slots);
    }

    public @Nullable Float modelScale() {
        if (entity instanceof Player || entity instanceof Mob) return EntityScales.modelScale(entity);
        if (entity instanceof ItemEntity) return EntityScales.droppedItemScale();
        if (isOther(entity)) return EntityScales.otherEntityScale(entity);
        return null;
    }

    private static void mob(List<LineupSlot> slots, ClientLevel level, EntityType<?> type, String key, PreviewTarget target, int[] nextId) {
        Entity entity = create(level, type, nextId);
        if (entity != null) slots.add(new LineupSlot(entity, label(key), entity.getDisplayName(), target));
    }

    private static void other(List<LineupSlot> slots, ClientLevel level, EntityType<?> type, int[] nextId) {
        Entity entity = create(level, type, nextId);
        if (entity == null) return;
        face(entity);
        slots.add(new LineupSlot(entity, entity.getDisplayName(), null, PreviewTarget.OTHER_ENTITY));
    }

    // What the Other Entities slider sizes: anything that isn't living or a dropped item.
    private static boolean isOther(@Nullable Entity entity) {
        return entity != null && !(entity instanceof LivingEntity) && !(entity instanceof ItemEntity);
    }

    // Turned side-on, as the lineup turns its mobs, so a boat or arrow doesn't point straight at the viewer.
    private static void face(Entity entity) {
        entity.setYRot(OTHER_YAW);
        entity.yRotO = OTHER_YAW;
    }

    private static @Nullable Entity create(ClientLevel level, EntityType<?> type, int[] nextId) {
        Entity entity = type.create(level, EntitySpawnReason.LOAD);
        return entity == null ? null : withId(entity, nextId);
    }

    private static LineupSlot item(ClientLevel level, Item item, int[] nextId) {
        ItemStack stack = new ItemStack(item);
        ItemEntity entity = withId(new ItemEntity(level, 0.0D, 0.0D, 0.0D, stack), nextId);
        return new LineupSlot(entity, stack.getHoverName(), stack.getHoverName(), PreviewTarget.ITEM);
    }

    private static <E extends Entity> E withId(E entity, int[] nextId) {
        entity.setId(nextId[0]--);
        return entity;
    }

    private static Component label(String key) {
        return Component.translatable("scaleme.screen.preview." + key);
    }

    private static UUID uuidWithVersion(int version) {
        UUID random = UUID.randomUUID();
        long mostSignificantBits = (random.getMostSignificantBits() & ~0xF000L) | ((long) version << 12);
        return new UUID(mostSignificantBits, random.getLeastSignificantBits());
    }
}
//?}
