package com.github.kdgaming0.scaleme.duck;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public interface StandLayoutHolder {
    Layout scaleme$layout();

    final class Layout {
        public int npcHeightBucket = -1;
        public int stackHeightBucket = -1;

        public float npcHeight;
        public double stackHeight;
        public double ownTagGap;

        public Player npc;
        public Mob mob;

        public float tagScale = 1.0F;
        public double tagYOffset;
    }
}