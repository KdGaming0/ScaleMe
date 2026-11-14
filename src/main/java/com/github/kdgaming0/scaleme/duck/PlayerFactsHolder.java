package com.github.kdgaming0.scaleme.duck;

import com.github.kdgaming0.scaleme.config.PlayerOverride;

import java.util.HashMap;
import java.util.Map;

public interface PlayerFactsHolder {
    Facts scaleme$playerFacts();

    final class Facts {
        public int bucket = -1;
        public int revision = -1;
        public PlayerOverride override;
        // Floating labels found above an NPC, by stand id, so name entries can match them.
        public final Map<Integer, MobFactsHolder.Label> labels = new HashMap<>();
    }
}
