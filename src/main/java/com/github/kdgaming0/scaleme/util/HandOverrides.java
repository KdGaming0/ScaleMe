package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.override.ItemOverride;
import com.github.kdgaming0.scaleme.config.override.ItemOverrides;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

//? if >=1.21.10
import com.github.kdgaming0.scaleme.preview.PreviewHeldItem;

/**
 * Decides which Hand settings apply to each hand: the enabled item override that matches the item in that hand most
 * specifically, or the main settings (those in {@link com.github.kdgaming0.scaleme.config.ScaleMeConfig}). Read
 * per-item hand settings through {@link #forHand}, not from the config.
 */
public final class HandOverrides {
    private static final long CACHE_NANOS = 1_000_000_000L;
    private static final HandSettings MAIN = new HandSettings();
    private static final ItemStack[] DRAWING = new ItemStack[2];
    private static final HandSettings[] DRAWING_SETTINGS = new HandSettings[2];
    private static final ItemFacts[] CACHE = new ItemFacts[4];
    private static int newest;
    private static boolean mainStale = true;

    private HandOverrides() {
    }

    public static HandSettings forHand(InteractionHand hand) {
        int ordinal = hand.ordinal();
        HandSettings drawn = DRAWING_SETTINGS[ordinal];
        if (drawn != null) return drawn;
        HandSettings resolved = forStack(stackFor(hand));
        if (DRAWING[ordinal] != null) DRAWING_SETTINGS[ordinal] = resolved;
        return resolved;
    }

    public static HandSettings forStack(ItemStack stack) {
        ItemOverride edited = MenuPreview.edited();
        if (edited != null) return edited.settings;
        ItemOverride override = overrideFor(stack);
        return override != null ? override.settings : mainSettings();
    }

    public static HandSettings mainSettings() {
        if (mainStale) {
            MAIN.loadFromConfig();
            mainStale = false;
        }
        return MAIN;
    }

    // The copy is read again each tick, since any menu can write the config. Code that writes ScaleMeConfig's hand
    // fields and draws them in the same tick (the menu's Setting, HandSettings.writeToConfig, the test scenes) calls this.
    public static void mainChanged() {
        mainStale = true;
        ScaleGates.refresh();
    }

    public static void startDrawing(InteractionHand hand, ItemStack stack) {
        int ordinal = hand.ordinal();
        DRAWING[ordinal] = stack;
        DRAWING_SETTINGS[ordinal] = null;
    }

    public static void stopDrawing(InteractionHand hand) {
        int ordinal = hand.ordinal();
        DRAWING[ordinal] = null;
        DRAWING_SETTINGS[ordinal] = null;
    }

    // The settings the menu's Hand rows edit: the open item override's, else the main ones.
    public static HandSettings editedSettings() {
        ItemOverride edited = MenuPreview.edited();
        return edited != null ? edited.settings : mainSettings();
    }

    public static ItemOverride overrideFor(ItemStack stack) {
        return stack.isEmpty() || ItemOverrides.all().isEmpty() ? null : facts(stack).enabled;
    }

    public static ItemOverride heldOverride(LivingEntity holder, int slot, ItemStack stack) {
        if (stack.isEmpty()) return null;
        ItemOverride edited = MenuPreview.editedFor(holder);
        if (edited != null) return edited;
        if (ItemOverrides.all().isEmpty()) return null;
        HeldFacts facts = EntityFacts.of(holder).held(slot);
        int bucket = EntityScales.refreshBucket(holder);
        if (facts.stack != stack || facts.bucket != bucket || facts.revision != ItemOverrides.revision()) {
            facts.stack = stack;
            facts.bucket = bucket;
            facts.revision = ItemOverrides.revision();
            facts.override = bestEnabled(stack);
        }
        return facts.override;
    }

    private static ItemOverride bestEnabled(ItemStack stack) {
        ItemOverride best = null;
        int bestRank = -1;
        String name = null;
        String lowerName = null;
        String itemId = null;
        for (ItemOverride override : ItemOverrides.all()) {
            if (!override.enabled) continue;
            int rank = -1;
            for (ItemOverride.Entry entry : override.entries) {
                int entryRank = entry.type.ordinal();
                if (entryRank <= rank || entryRank <= bestRank) continue;
                String wanted = entry.lower();
                if (wanted.isEmpty()) continue;
                boolean matched;
                switch (entry.type) {
                    case NAME:
                        if (name == null) name = plainName(stack);
                        if (entry.regex) {
                            matched = entry.find(name);
                        } else {
                            if (lowerName == null) lowerName = name.toLowerCase(Locale.ROOT);
                            matched = lowerName.contains(wanted);
                        }
                        break;
                    case ITEM:
                        if (itemId == null) itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                        matched = itemId.equals(entry.id());
                        break;
                    case GROUP:
                        ItemGroup group = ItemGroup.byId(wanted);
                        matched = group != null && group.matches(stack);
                        break;
                    default:
                        matched = false;
                        break;
                }
                if (matched) rank = entryRank;
            }
            if (rank > bestRank) {
                best = override;
                bestRank = rank;
            }
        }
        return best;
    }

    public static ItemOverride anyOverrideFor(ItemStack stack) {
        return stack.isEmpty() ? null : facts(stack).any();
    }

    public static boolean matches(ItemOverride override, ItemStack stack) {
        return !stack.isEmpty() && facts(stack).rank(override) >= 0;
    }

    public static String plainName(ItemStack stack) {
        return ChatFormatting.stripFormatting(stack.getHoverName().getString());
    }

    public static ItemStack stackFor(InteractionHand hand) {
        ItemStack drawing = DRAWING[hand.ordinal()];
        if (drawing != null) return drawing;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return ItemStack.EMPTY;
        // The settings menu's Hand preview can show another item than the one held.
        //? if >=1.21.10 {
        return PreviewHeldItem.inHand(player, hand, player.getItemInHand(hand));
        //?} else
        //return player.getItemInHand(hand);
    }

    private static ItemFacts facts(ItemStack stack) {
        long now = System.nanoTime();
        for (ItemFacts facts : CACHE) {
            if (facts != null && facts.stack == stack && facts.revision == ItemOverrides.revision()
                    && now - facts.read < CACHE_NANOS) return facts;
        }
        newest = (newest + 1) % CACHE.length;
        return CACHE[newest] = new ItemFacts(stack, now);
    }

    // An entity's last match for the item in one hand.
    public static final class HeldFacts {
        ItemStack stack;
        int bucket = -1;
        int revision = -1;
        ItemOverride override;
    }

    private static final class ItemFacts {
        final ItemStack stack;
        final long read;
        final ItemOverride enabled;
        private ItemOverride any;
        private boolean anyFound;
        final int revision;
        private String name;
        private String lowerName;
        private String itemId;

        ItemFacts(ItemStack stack, long read) {
            this.stack = stack;
            this.read = read;
            this.enabled = best(true);
            this.revision = ItemOverrides.revision();
        }

        // The menu asks for disabled matches.
        ItemOverride any() {
            if (!anyFound) {
                any = enabled != null ? enabled : best(false);
                anyFound = true;
            }
            return any;
        }

        private ItemOverride best(boolean enabled) {
            ItemOverride best = null;
            int bestRank = -1;
            for (ItemOverride override : ItemOverrides.all()) {
                if (override.enabled != enabled) continue;
                int rank = rank(override);
                if (rank > bestRank) {
                    best = override;
                    bestRank = rank;
                }
            }
            return best;
        }

        int rank(ItemOverride override) {
            int rank = -1;
            for (ItemOverride.Entry entry : override.entries) {
                if (entry.type.ordinal() > rank && matches(entry)) rank = entry.type.ordinal();
            }
            return rank;
        }

        private boolean matches(ItemOverride.Entry entry) {
            String wanted = entry.lower();
            if (wanted.isEmpty()) return false;
            switch (entry.type) {
                case NAME:
                    if (name == null) name = plainName(stack);
                    if (entry.regex) {
                        return entry.find(name);
                    }
                    if (lowerName == null) lowerName = name.toLowerCase(Locale.ROOT);
                    return lowerName.contains(wanted);
                case ITEM:
                    if (itemId == null) itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                    return itemId.equals(entry.id());
                case GROUP:
                    ItemGroup group = ItemGroup.byId(wanted);
                    return group != null && group.matches(stack);
                default:
                    return false;
            }
        }
    }
}
