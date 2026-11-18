package com.github.kdgaming0.scaleme.util;

//? if >=1.21.10 {
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/**
 * The last player or NPC, and the last other entity, that was under the crosshair, so the menu's + Looked At buttons
 * still work once the target has walked off. Kept by name and type rather than the entity, and forgotten when the level
 * changes, since names and NPCs differ between worlds and servers.
 */
public final class LookedAt {
    private static @Nullable ClientLevel level;
    private static @Nullable String playerName;
    private static @Nullable EntityType<?> entityType;

    private LookedAt() {
    }

    public static void tick(Minecraft minecraft) {
        if (minecraft.level != level) {
            level = minecraft.level;
            playerName = null;
            entityType = null;
        }
        // Only what you look at in the world counts; the menu's preview cameras would otherwise pick their own targets.
        if (level == null || screenOpen(minecraft)) return;
        Entity target = minecraft.crosshairPickEntity;
        if (target instanceof Player player && player != minecraft.player) playerName = nameOf(player);
        else if (target != null && !(target instanceof Player || target instanceof ItemEntity || target instanceof ArmorStand))
            entityType = target.getType();
    }

    private static String nameOf(Player player) {
        if (EntityScales.isNpc(player)) {
            String label = OverrideFacts.of(player).newestLabel();
            if (label != null) return label;
        }
        return player.getName().getString();
    }

    public static @Nullable String playerName() {
        return playerName;
    }

    public static @Nullable EntityType<?> entityType() {
        return entityType;
    }

    private static boolean screenOpen(Minecraft minecraft) {
        //? if >=26.2 {
        return minecraft.gui.screen() != null;
        //?} else
        //return minecraft.screen != null;
    }
}
//?}
