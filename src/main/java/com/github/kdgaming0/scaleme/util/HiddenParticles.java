package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig.HiddenPlayerParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

// Which particles of hidden players are dropped: those the game makes for the player itself (effects, sprinting,
// eating), and with Nearby also those the server sends to a spot inside a hidden player, which may belong to it.
public final class HiddenParticles {
    // How far around a hidden player's box a server particle still counts as near it.
    private static final double NEARBY_MARGIN = 0.5D;

    private HiddenParticles() {
    }

    public static boolean fromHidden(Entity source) {
        return ScaleMeConfig.hiddenPlayerParticles != HiddenPlayerParticles.SHOW
                && source instanceof Player && EntityScales.isHidden(source);
    }

    public static boolean nearHidden(double x, double y, double z) {
        if (ScaleMeConfig.hiddenPlayerParticles != HiddenPlayerParticles.NEARBY) return false;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return false;
        for (Player player : level.players()) {
            if (!EntityScales.isHidden(player)) continue;
            AABB box = player.getBoundingBox().inflate(NEARBY_MARGIN);
            if (box.contains(x, y, z)) return true;
        }
        return false;
    }
}
