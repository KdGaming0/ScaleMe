package com.github.kdgaming0.scaleme.gui.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.gui.settings.Page.PreviewMode;
import com.github.kdgaming0.scaleme.util.HandOverrides;

import java.util.List;

import static com.github.kdgaming0.scaleme.gui.settings.PreviewTarget.*;

/**
 * Every page of the menu, in order. A new config field shows up in the menu once it is added here.
 */
public final class SettingsPages {
    private static final List<Page> PAGES = List.of(scale(), hand(), overrides(), view());
    private static final Page OVERRIDE = Page.builder("scaleme.screen.page.overrides", PreviewMode.FIRST_PERSON)
            .enabledWhen(() -> ScaleMeConfig.customHandEnabled, rows -> {
                heldItemRows(rows);
                animationRows(rows);
            })
            .build();

    private SettingsPages() {
    }

    public static List<Page> all() {
        return PAGES;
    }

    public static Page overridePage() {
        return OVERRIDE;
    }

    private static Page scale() {
        return Page.builder("scaleme.screen.page.scale", PreviewMode.LINEUP)
                .header("player_size")
                .setting("ownerScale", OWN_PLAYER)
                .setting("othersScale", OTHER_PLAYER)
                .setting("npcScale", NPC)
                .header("mob_size")
                .setting("hostileMobScale", HOSTILE_MOB)
                .setting("neutralMobScale", NEUTRAL_MOB)
                .setting("passiveMobScale", PASSIVE_MOB)
                .setting("bossMobScale", BOSS_MOB)
                .setting("otherEntityScale", NONE)
                .header("name_tags")
                .setting("moveNameTagWithScale", ALL)
                .setting("splitNameTagScale", ALL)
                .visibleWhen(() -> !ScaleMeConfig.splitNameTagScale, rows -> rows
                        .setting("nameTagScale", ALL))
                .visibleWhen(() -> ScaleMeConfig.splitNameTagScale, rows -> rows
                        .setting("ownerNameTagScale", OWN_PLAYER)
                        .setting("othersNameTagScale", OTHER_PLAYER)
                        .setting("npcNameTagScale", NPC)
                        .setting("otherNameTagScale", MOB)
                        .setting("armorStandNameTagScale", ARMOR_STAND)
                        .setting("itemNameTagScale", ITEM))
                .header("name_tag_look")
                .setting("nameTagBackground", ALL)
                .setting("nameTagShadow", ALL)
                .setting("nameTagsThroughWalls", ALL)
                .setting("nameTagMaxDistance", ALL)
                .setting("splitNameTagDistanceSize", ALL)
                .visibleWhen(() -> !ScaleMeConfig.splitNameTagDistanceSize, rows -> rows
                        .setting("nameTagDistanceSize", ALL))
                .visibleWhen(() -> ScaleMeConfig.splitNameTagDistanceSize, rows -> rows
                        .setting("ownerTagDistanceSize", OWN_PLAYER)
                        .setting("othersTagDistanceSize", OTHER_PLAYER)
                        .setting("npcTagDistanceSize", NPC)
                        .setting("otherTagDistanceSize", MOB)
                        .setting("armorStandTagDistanceSize", ARMOR_STAND)
                        .setting("itemTagDistanceSize", ITEM))
                .header("dropped_items")
                .setting("droppedItemScale", ITEM)
                .setting("droppedItemSpin", ITEM)
                .visibleWhen(() -> ScaleMeConfig.droppedItemSpin, rows -> rows
                        .setting("droppedItemSpinSpeed", ITEM))
                .setting("droppedItemBobbing", ITEM)
                .setting("droppedItemsLieFlat", ITEM)
                .build();
    }

    private static Page hand() {
        return Page.builder("scaleme.screen.page.hand", PreviewMode.FIRST_PERSON)
                .header("hand_general")
                .setting("customHandEnabled", BOTH_HANDS)
                .setting("hideOffHandItem", OFF_HAND)
                .enabledWhen(() -> ScaleMeConfig.customHandEnabled, rows -> {
                    rows.preset()

                            .header("hand_view")
                            .setting("handFov", BOTH_HANDS)
                            .setting("handSway", BOTH_HANDS)
                            .setting("handBobbing", BOTH_HANDS);
                    heldItemRows(rows);
                    rows.header("empty_hand")
                            .setting("hideEmptyHand", EMPTY_HAND)
                            .setting("emptyHandSize", EMPTY_HAND)
                            .group("position", EMPTY_HAND, "emptyHand", "X", "Y", "Z");
                    animationRows(rows);
                })
                .build();
    }

    // Shared by the Hand page and an item override's page, which edit the same settings in different places.
    private static void heldItemRows(Page.Builder rows) {
        rows.header("main_hand")
                .setting("mainItemSize", MAIN_HAND)
                .group("position", MAIN_HAND, "mainItem", "X", "Y", "Z")
                .group("rotation", MAIN_HAND, "mainItem", "Pitch", "Yaw", "Roll")
                .setting("keepItemTransformWhileUsing", MAIN_HAND)

                .header("off_hand")
                .setting("offHandSamePosition", OFF_HAND)
                .visibleWhen(() -> !HandOverrides.editedSettings().offHandSamePosition, offHand -> offHand
                        .setting("offItemSize", OFF_HAND)
                        .group("position", OFF_HAND, "offItem", "X", "Y", "Z")
                        .group("rotation", OFF_HAND, "offItem", "Pitch", "Yaw", "Roll"))

                .header("third_person_items")
                .setting("splitHeldItemSize", HELD_ITEMS)
                .visibleWhen(() -> !HandOverrides.editedSettings().splitHeldItemSize, size -> size
                        .setting("heldItemSize", HELD_ITEMS))
                .visibleWhen(() -> HandOverrides.editedSettings().splitHeldItemSize, size -> size
                        .setting("ownerHeldItemSize", OWN_PLAYER)
                        .setting("othersHeldItemSize", OTHER_PLAYER)
                        .setting("npcHeldItemSize", NPC)
                        .setting("mobHeldItemSize", HOSTILE_MOB));
    }

    private static void animationRows(Page.Builder rows) {
        rows.header("main_hand_animation")
                .setting("mainEquipAnimation", MAIN_HAND)
                .setting("lowerOnAttackCooldown", MAIN_HAND)
                .setting("mainLowerAfterUse", MAIN_HAND)
                .setting("mainSwingStyle", MAIN_HAND)
                .setting("mainSwingSpeed", MAIN_HAND)
                .setting("mainIgnoreHaste", MAIN_HAND)
                .setting("mainIgnoreMiningFatigue", MAIN_HAND)
                .setting("mainSwingStrength", MAIN_HAND)
                .setting("mainSwingFollowsSize", MAIN_HAND)
                .visibleWhen(() -> !HandOverrides.editedSettings().mainSwingFollowsSize,
                        movement -> movement.setting("mainSwingMovement", MAIN_HAND))
                .setting("finishSwingBeforeRestart", BOTH_HANDS)

                .header("off_hand_animation")
                .setting("offHandSameAnimation", OFF_HAND)
                .visibleWhen(() -> !HandOverrides.editedSettings().offHandSameAnimation, offHand -> offHand
                        .setting("offEquipAnimation", OFF_HAND)
                        .setting("offLowerAfterUse", OFF_HAND)
                        .setting("offSwingStyle", OFF_HAND)
                        .setting("offSwingSpeed", OFF_HAND)
                        .setting("offIgnoreHaste", OFF_HAND)
                        .setting("offIgnoreMiningFatigue", OFF_HAND)
                        .setting("offSwingStrength", OFF_HAND)
                        .setting("offSwingFollowsSize", OFF_HAND)
                        .visibleWhen(() -> !HandOverrides.editedSettings().offSwingFollowsSize,
                                movement -> movement.setting("offSwingMovement", OFF_HAND)));
    }

    private static Page overrides() {
        return Page.builder("scaleme.screen.page.overrides", PreviewMode.FIRST_PERSON)
                .enabledWhen(() -> ScaleMeConfig.customHandEnabled, Page.Builder::overrideList)
                .build();
    }

    private static Page view() {
        return Page.builder("scaleme.screen.page.view", PreviewMode.CAMERA)
                .header("camera")
                .setting("perspectiveCycle", NONE)
                .setting("thirdPersonCrosshair", THIRD_PERSON_CROSSHAIR)
                .setting("thirdPersonDistance", CAMERA_DISTANCE)
                .setting("scrollZoom", CAMERA_DISTANCE)
                .setting("showOwnNameTag", OWN_NAME_TAG)
                .setting("hideOtherPlayersMode", NONE)
                .visibleWhen(() -> ScaleMeConfig.hideOtherPlayersMode == ScaleMeConfig.HideOtherPlayers.WITHIN, rows -> rows
                        .setting("hideOtherPlayersDistance", NONE))
                .header("overlays")
                .setting("fireOverlayLower", FIRE_OVERLAY)
                .setting("fireOverlayOpacity", FIRE_OVERLAY)
                .setting("pumpkinOverlayOpacity", PUMPKIN_OVERLAY)
                .setting("powderSnowOverlayOpacity", POWDER_SNOW_OVERLAY)
                .setting("portalOverlayOpacity", PORTAL_OVERLAY)
                .setting("underwaterOverlayOpacity", UNDERWATER_OVERLAY)
                .setting("spyglassOverlayOpacity", SPYGLASS_OVERLAY)
                .setting("totemAnimationSize", TOTEM_ANIMATION)
                .setting("totemAnimationDuration", TOTEM_ANIMATION)
                .setting("totemAnimationHeight", TOTEM_ANIMATION)
                .header("other")
                .setting("showHypixelNotice", NONE)
                .build();
    }
}
//?}
