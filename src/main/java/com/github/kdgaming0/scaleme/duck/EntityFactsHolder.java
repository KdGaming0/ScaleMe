package com.github.kdgaming0.scaleme.duck;

import com.github.kdgaming0.scaleme.util.EntityFacts;

public interface EntityFactsHolder {
    <T> EntityFacts<T> scaleme$facts();

    boolean scaleme$isInLevel();
}
