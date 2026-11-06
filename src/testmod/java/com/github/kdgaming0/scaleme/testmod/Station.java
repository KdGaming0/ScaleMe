package com.github.kdgaming0.scaleme.testmod;

import java.util.function.Consumer;

// A spot on the platform. The player stands 7 blocks north of (x, 0) and looks south at what build() places.
public record Station(String name, int x, Consumer<StationBuilder> build) {}
