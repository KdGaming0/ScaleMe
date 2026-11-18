package com.github.kdgaming0.scaleme.preview;

//? if >=1.21.10 {
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

public final class PreviewHeldItem {
    private static final int NONE = -1;

    private static boolean active;
    private static @Nullable List<ItemStack> preset;
    private static int slot = NONE;
    private static int offHandSlot = NONE;

    private PreviewHeldItem() {
    }

    public static void show(boolean usePreset) {
        active = true;
        preset = usePreset ? PresetItems.HOTBAR : null;
    }

    public static void hide() {
        active = false;
    }

    public static void clear() {
        active = false;
        preset = null;
        slot = NONE;
        offHandSlot = NONE;
    }

    public static int slot(int selected) {
        return active && slot != NONE ? slot : selected;
    }

    public static void setSlot(int slot) {
        PreviewHeldItem.slot = slot;
    }

    public static void setOffHandSlot(int slot) {
        offHandSlot = slot;
    }

    /**
     * Steps the shown main-hand item through the hotbar, like the mouse wheel does.
     */
    public static void showNextItem(int step) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;
        slot = Math.floorMod(slot(player.getInventory().getSelectedSlot()) + step, Inventory.getSelectionSize());
    }

    /**
     * Steps the shown off-hand item through the held one (NONE) and then each hotbar slot.
     */
    public static void showNextOffHandItem(int step) {
        offHandSlot = Math.floorMod(offHandSlot + 1 + step, Inventory.getSelectionSize() + 1) - 1;
    }

    /**
     * Shows the first hotbar item that passes, unless an item shown in either hand already does or none does.
     */
    public static void showMatching(Predicate<ItemStack> wanted) {
        Player player = Minecraft.getInstance().player;
        if (player == null || wanted.test(mainHand(player, player.getMainHandItem()))
                || wanted.test(offHand(player, player.getOffhandItem()))) return;
        Inventory inventory = player.getInventory();
        for (int i = 0; i < Inventory.getSelectionSize(); i++) {
            if (wanted.test(hotbarItem(i, inventory.getItem(i)))) {
                slot = i;
                return;
            }
        }
    }

    public static ItemStack hotbarItem(int index, ItemStack actual) {
        return active && preset != null && index >= 0 && index < preset.size() ? preset.get(index) : actual;
    }

    public static ItemStack mainHand(Player player, ItemStack actual) {
        if (!active) return actual;
        Inventory inventory = player.getInventory();
        int shown = slot(inventory.getSelectedSlot());
        return hotbarItem(shown, inventory.getItem(shown));
    }

    public static ItemStack inHand(Player player, InteractionHand hand, ItemStack actual) {
        return hand == InteractionHand.MAIN_HAND ? mainHand(player, actual) : offHand(player, actual);
    }

    public static ItemStack offHand(Player player, ItemStack actual) {
        if (!active) return actual;
        if (offHandSlot != NONE) return hotbarItem(offHandSlot, player.getInventory().getItem(offHandSlot));
        return preset != null ? PresetItems.OFF_HAND : actual;
    }

    private static final class PresetItems {
        // Spears arrived in 1.21.11.
        //? if >=1.21.11 {
        private static final Item SIXTH = Items.IRON_SPEAR;
        //?} else
        //private static final Item SIXTH = Items.MACE;
        static final List<ItemStack> HOTBAR = List.of(new ItemStack(Items.IRON_SWORD), new ItemStack(Items.DIAMOND_PICKAXE),
                new ItemStack(Items.BOW), new ItemStack(Items.CROSSBOW), new ItemStack(Items.TRIDENT), new ItemStack(SIXTH),
                new ItemStack(Items.GRASS_BLOCK), new ItemStack(Items.APPLE), ItemStack.EMPTY);
        static final ItemStack OFF_HAND = new ItemStack(Items.SHIELD);
    }
}
//?}
