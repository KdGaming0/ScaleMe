package com.github.kdgaming0.scaleme.util;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TridentItem;

//? if >=1.21
import net.minecraft.core.component.DataComponents;

import java.util.Locale;
import java.util.function.Predicate;

/**
 * Vanilla item groups an item override can match. Saved by {@link #id()}, so the order here can change. {@link #byId}
 * returns null for an unknown id.
 */
public enum ItemGroup {
    SWORDS(Items.IRON_SWORD, stack -> stack.is(ItemTags.SWORDS)),
    AXES(Items.IRON_AXE, stack -> stack.is(ItemTags.AXES)),
    PICKAXES(Items.IRON_PICKAXE, stack -> stack.is(ItemTags.PICKAXES)),
    SHOVELS(Items.IRON_SHOVEL, stack -> stack.is(ItemTags.SHOVELS)),
    HOES(Items.IRON_HOE, stack -> stack.is(ItemTags.HOES)),
    // Spears arrived in 1.21.11.
    //? if >=1.21.11 {
    SPEARS(Items.IRON_SPEAR, stack -> stack.is(ItemTags.SPEARS)),
    //?} else
    //SPEARS(Items.STICK, stack -> false),
    BOWS(Items.BOW, stack -> stack.getItem() instanceof ProjectileWeaponItem),
    TRIDENTS(Items.TRIDENT, stack -> stack.getItem() instanceof TridentItem),
    SHIELDS(Items.SHIELD, stack -> stack.getItem() instanceof ShieldItem),
    FISHING_RODS(Items.FISHING_ROD, stack -> stack.getItem() instanceof FishingRodItem),
    BLOCKS(Items.GRASS_BLOCK, stack -> stack.getItem() instanceof BlockItem),
    // Food became a data component in 1.20.5.
    //? if >=1.21 {
    FOOD(Items.APPLE, stack -> stack.has(DataComponents.FOOD));
    //?} else
    //FOOD(Items.APPLE, ItemStack::isEdible);

    private final Item icon;
    private final Predicate<ItemStack> test;

    ItemGroup(Item icon, Predicate<ItemStack> test) {
        this.icon = icon;
        this.test = test;
    }

    public boolean matches(ItemStack stack) {
        return test.test(stack);
    }

    public Item icon() {
        return icon;
    }

    public boolean exists() {
        //? if >=1.21.11 {
        return true;
        //?} else
        //return this != SPEARS;
    }

    public String translationKey() {
        return "scaleme.group." + id();
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static ItemGroup byId(String id) {
        for (ItemGroup group : values()) {
            if (group.id().equals(id.trim().toLowerCase(Locale.ROOT))) return group;
        }
        return null;
    }
}
