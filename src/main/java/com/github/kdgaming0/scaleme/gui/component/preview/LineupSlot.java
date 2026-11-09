package com.github.kdgaming0.scaleme.gui.component.preview;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.util.EntityScales;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
// The entity type constants moved to EntityTypes in 26.2.
//? if >=26.2 {
import net.minecraft.world.entity.EntityTypes;
//?} else
//import net.minecraft.world.entity.EntityType;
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
public record LineupSlot(Entity entity, Component label, Component nameTag, PreviewTarget target) {
    private static final int FIRST_ID = -1_000_000;
    private static final int NPC_UUID_VERSION = 2;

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
        Entity pig = EntityTypes.PIG.create(level, EntitySpawnReason.LOAD);
        //?} else
        //Entity pig = EntityType.PIG.create(level, EntitySpawnReason.LOAD);
        if (pig != null)
            labels.add(new LineupSlot(withId(pig, nextId), label("mob"), pig.getDisplayName(), PreviewTarget.MOB));
        groups.put(LineupGroup.LABELS, List.copyOf(labels));

        groups.put(LineupGroup.ITEMS, List.of(
                item(level, Items.APPLE, nextId),
                item(level, Items.IRON_SWORD, nextId),
                item(level, Items.GRASS_BLOCK, nextId)));
        return groups;
    }

    public @Nullable Float modelScale() {
        if (entity instanceof Player) return EntityScales.modelScale(entity);
        if (entity instanceof ItemEntity) return EntityScales.droppedItemScale();
        return null;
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
