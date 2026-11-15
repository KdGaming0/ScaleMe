package com.github.kdgaming0.scaleme.gui.component.preview;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public enum LineupGroup {
    PLAYERS("players"),
    LABELS("labels"),
    MOBS("mobs"),
    ITEMS("items"),
    OTHER("other");

    private final Component title;

    LineupGroup(String key) {
        this.title = Component.translatable("scaleme.screen.preview.group." + key);
    }

    public Component title() {
        return title;
    }

    public static @Nullable LineupGroup showing(PreviewTarget target) {
        return switch (target) {
            case OWN_PLAYER, OTHER_PLAYER, NPC -> PLAYERS;
            case MOB, ARMOR_STAND -> LABELS;
            case HOSTILE_MOB, NEUTRAL_MOB, PASSIVE_MOB, BOSS_MOB -> MOBS;
            case ITEM, ITEM_BOBBING -> ITEMS;
            case OTHER_ENTITY -> OTHER;
            default -> null;
        };
    }
}
//?}
