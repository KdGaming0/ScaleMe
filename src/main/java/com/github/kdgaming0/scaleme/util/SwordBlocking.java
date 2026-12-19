package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.regex.Pattern;

//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.ItemLore;
import java.util.List;
//?}

public final class SwordBlocking {
    private static final float ARM_PITCH = 0.9424778F;
    private static final float ARM_YAW = 0.5235988F;
    private static final Pattern SKYBLOCK_SWORD = Pattern.compile(
            "(?:COMMON|UNCOMMON|RARE|EPIC|LEGENDARY|MYTHIC|DIVINE|VERY SPECIAL|SPECIAL)\\s+(?:DUNGEON\\s+)?(?:SWORD|LONGSWORD)\\b");
    private static final long CACHE_NANOS = 1_000_000_000L;

    private static boolean useReached;

    private static float armBase;

    private static ItemStack checkedStack;
    private static long checkedAt;
    private static boolean checkedSword;

    private SwordBlocking() {
    }

    public static void usedItem(InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND) useReached = true;
    }

    public static boolean firstPerson(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND && blocks(HandOverrides.stackFor(hand));
    }

    public static boolean hidesSwing(InteractionHand hand) {
        return firstPerson(hand) && !HandOverrides.forHand(hand).swingWhileBlocking;
    }

    public static boolean thirdPerson(Entity entity) {
        Minecraft client = Minecraft.getInstance();
        if (entity == client.player) return blocks(client.player.getMainHandItem());
        return MenuPreview.blockPose() && MenuPreview.isOwnerStandIn(entity) && entity instanceof LivingEntity holder
                && allowed(holder.getMainHandItem());
    }

    public static void applyFirstPerson(PoseStack poseStack, HumanoidArm arm) {
        float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        rotate(poseStack, Axis.YP, 45.0F * side);
        poseStack.scale(0.4F, 0.4F, 0.4F);
        poseStack.translate(-0.5F * side, 0.2F, 0.0F);
        rotate(poseStack, Axis.YP, 30.0F * side);
        rotate(poseStack, Axis.XP, -80.0F);
        rotate(poseStack, Axis.YP, 60.0F * side);
        poseStack.scale(2.5F, 2.5F, 2.5F);
        rotate(poseStack, Axis.YP, -45.0F * side);
        float size = HeldItemTransform.size(InteractionHand.MAIN_HAND);
        poseStack.scale(size, size, size);
    }

    public static void rememberArm(ModelPart arm) {
        armBase = arm.xRot;
    }

    public static void poseArm(ModelPart arm, HumanoidArm side) {
        arm.xRot = armBase * 0.5F - ARM_PITCH;
        arm.yRot = side == HumanoidArm.RIGHT ? -ARM_YAW : ARM_YAW;
    }

    private static boolean blocks(ItemStack stack) {
        return held() && allowed(stack);
    }

    private static boolean held() {
        if (MenuPreview.blockPose()) return true;
        Minecraft client = Minecraft.getInstance();
        if (!client.options.keyUse.isDown()) {
            useReached = false;
            return false;
        }
        LocalPlayer player = client.player;
        return useReached && player != null && !player.isUsingItem();
    }

    private static boolean allowed(ItemStack stack) {
        if (!ScaleMeConfig.customHandActive() || !ScaleMeConfig.swordBlocking || stack.isEmpty()) return false;
        HandSettings settings = HandOverrides.forStack(stack);
        return switch (settings.blockPose) {
            case ALWAYS -> true;
            case NEVER -> false;
            case VANILLA_SWORDS -> stack.is(ItemTags.SWORDS);
            case AUTO -> isSword(stack);
        };
    }

    private static boolean isSword(ItemStack stack) {
        if (stack.is(ItemTags.SWORDS)) return true;
        if (HypixelLocation.zone() == HypixelLocation.Zone.OFF_HYPIXEL) return false;
        long now = System.nanoTime();
        if (stack != checkedStack || now - checkedAt >= CACHE_NANOS) {
            checkedStack = stack;
            checkedAt = now;
            checkedSword = isSkyBlockSword(stack);
        }
        return checkedSword;
    }

    private static boolean isSkyBlockSword(ItemStack stack) {
        //? if >=1.21 {
        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore == null) return false;
        List<Component> lines = lore.lines();
        for (int i = lines.size() - 1; i >= 0; i--) {
            String line = ChatFormatting.stripFormatting(lines.get(i).getString());
            if (line != null && line.contains("SWORD") && SKYBLOCK_SWORD.matcher(line).find()) return true;
        }
        //?}
        return false;
    }

    private static void rotate(PoseStack poseStack, Axis axis, float degrees) {
        //? if >=26.3 {
        poseStack.rotateDegrees(axis, degrees);
        //?} else
        //poseStack.mulPose(axis.rotationDegrees(degrees));
    }
}
