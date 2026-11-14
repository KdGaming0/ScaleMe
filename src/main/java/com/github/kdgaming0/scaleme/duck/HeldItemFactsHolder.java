package com.github.kdgaming0.scaleme.duck;

import com.github.kdgaming0.scaleme.config.ItemOverride;
import net.minecraft.world.item.ItemStack;

public interface HeldItemFactsHolder {
    Facts scaleme$heldItemFacts(int slot);

    final class Facts {
        public ItemStack stack;
        public int bucket = -1;
        public int revision = -1;
        public ItemOverride override;
    }
}
