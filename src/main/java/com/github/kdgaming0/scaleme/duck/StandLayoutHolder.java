package com.github.kdgaming0.scaleme.duck;

public interface StandLayoutHolder {
    Layout scaleme$layout();

    final class Layout {
        public int npcHeightBucket = -1;
        public int stackHeightBucket = -1;

        public float npcHeight;
        public double stackHeight;
        public double ownTagGap;

        public float tagScale = 1.0F;
        public double tagYOffset;
    }
}