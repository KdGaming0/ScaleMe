package com.github.kdgaming0.scaleme.duck;

import com.github.kdgaming0.scaleme.config.MobOverride;

import java.util.HashMap;
import java.util.Map;

public interface MobFactsHolder {
    Facts scaleme$mobFacts();

    final class Facts {
        public int bucket = -1;
        public int revision = -1;
        public MobOverride override;
        public final Map<Integer, Label> labels = new HashMap<>();
    }

    record Label(String text, int seenAt) {
    }
}
