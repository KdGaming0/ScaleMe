package com.github.kdgaming0.scaleme.gui;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.PlayerOverride;
import com.github.kdgaming0.scaleme.config.PlayerOverride.Entry;
import com.github.kdgaming0.scaleme.config.PlayerOverrides;
import com.github.kdgaming0.scaleme.util.EntityScales;
import com.github.kdgaming0.scaleme.util.OverrideFacts;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class PlayerOverrideActions {
    private static final String KEY = "scaleme.screen.player_override.";

    private PlayerOverrideActions() {
    }

    public static PlayerOverride create() {
        PlayerOverride override = new PlayerOverride();
        override.name = PlayerOverrides.list().uniqueName(Component.translatable(KEY + "new_name").getString());
        PlayerOverrides.all().add(override);
        PlayerOverrides.changed();
        return override;
    }

    public static @Nullable Player targetedPlayer() {
        Entity entity = Minecraft.getInstance().crosshairPickEntity;
        return entity instanceof Player player && player != Minecraft.getInstance().player ? player : null;
    }

    public static String nameOf(Player player) {
        if (EntityScales.isNpc(player)) {
            String label = OverrideFacts.of(player).newestLabel();
            if (label != null) return label;
        }
        return player.getName().getString();
    }

    public static boolean addName(PlayerOverride override, String name) {
        Entry entry = new Entry(name);
        if (PlayerOverrides.list().has(override, entry)) return false;
        override.entries.add(entry);
        PlayerOverrides.changed();
        return true;
    }

    public static List<String> names(PlayerOverride override) {
        List<String> names = new ArrayList<>();
        for (Entry entry : override.entries) {
            if (!entry.regex && !entry.value.isBlank()) names.add(entry.value.trim());
        }
        return names;
    }

    public static ItemStack icon(Entry entry) {
        return new ItemStack(entry.regex ? Items.NAME_TAG : Items.PLAYER_HEAD);
    }

    public static Component describe(Entry entry) {
        return Component.translatable(KEY + (entry.regex ? "entry.regex" : "entry.name"), entry.value);
    }
}
//?}
