package com.github.kdgaming0.scaleme.duck;

// For renderers whose state has no scale of its own, such as the Ender Dragon's.
public interface ModelScaleHolder {
    float scaleme$getModelScale();

    void scaleme$setModelScale(float scale);
}
