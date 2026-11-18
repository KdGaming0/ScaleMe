package com.github.kdgaming0.scaleme.gui.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.gui.OverrideKind;
import com.github.kdgaming0.scaleme.gui.component.preview.LineupGroup;
import com.github.kdgaming0.scaleme.gui.settings.Page.PreviewMode;
import com.github.kdgaming0.scaleme.util.HandOverrides;

import java.util.List;

import static com.github.kdgaming0.scaleme.gui.settings.PreviewTarget.*;

/**
 * Every page of the menu, in order. A new config field shows up in the menu once it is added here.
 */
public final class SettingsPages {
    private static final List<Page> PAGES = List.of(size(), nameTags(), hand(), view());
    private static final Page OVERRIDE = Page.builder("scaleme.screen.page.hand", PreviewMode.FIRST_PERSON)
            .enabledWhen(() -> ScaleMeConfig.customHandEnabled, rows -> {
                handItemRows(rows);
                thirdPersonRows(rows);
                animationRows(rows);
                rows.visibleWhen(() -> ScaleMeConfig.swordBlocking, blocking -> blockingRows(blocking.header("sword_blocking")));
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

    private static Page size() {
        return Page.builder("scaleme.screen.page.size", PreviewMode.LINEUP)
                .lineup(LineupGroup.PLAYERS, LineupGroup.PLAYERS, LineupGroup.LABELS, LineupGroup.MOBS, LineupGroup.ITEMS,
                        LineupGroup.OTHER)
                .header("player_size")
                .setting("ownerScale", OWN_PLAYER)
                .setting("othersScale", OTHER_PLAYER)
                .setting("npcScale", NPC)
                .header("mob_size")
                .setting("hostileMobScale", HOSTILE_MOB)
                .setting("neutralMobScale", NEUTRAL_MOB)
                .setting("passiveMobScale", PASSIVE_MOB)
                .setting("bossMobScale", BOSS_MOB)
                .setting("otherEntityScale", OTHER_ENTITY)
                .header("dropped_items")
                .setting("droppedItemScale", ITEM)
                .setting("droppedItemSpin", ITEM)
                .visibleWhen(() -> ScaleMeConfig.droppedItemSpin, rows -> rows
                        .setting("droppedItemSpinSpeed", ITEM))
                .setting("droppedItemBobbing", ITEM_BOBBING)
                .setting("droppedItemsLieFlat", ITEM)
                .header("overrides")
                .overrideLink(OverrideKind.PLAYERS)
                .overrideLink(OverrideKind.MOBS)
                .build();
    }

    private static Page nameTags() {
        return Page.builder("scaleme.screen.page.name_tags", PreviewMode.LINEUP)
                .lineup(LineupGroup.LABELS, LineupGroup.PLAYERS, LineupGroup.LABELS, LineupGroup.MOBS, LineupGroup.ITEMS)
                .header("name_tag_size")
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
                .header("name_tag_distance")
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
                .build();
    }

    private static Page hand() {
        return Page.builder("scaleme.screen.page.hand", PreviewMode.FIRST_PERSON)
                .header("hand_general")
                .setting("customHandEnabled", BOTH_HANDS)
                .setting("hideOffHandItem", OFF_HAND)
                .enabledWhen(() -> ScaleMeConfig.customHandEnabled, rows -> {
                    rows.overrideLink(OverrideKind.ITEMS)
                            .preset();
                    handItemRows(rows);
                    rows.header("hand_view")
                            .setting("handFov", BOTH_HANDS)
                            .setting("handSway", BOTH_HANDS)
                            .setting("handBobbing", BOTH_HANDS);
                    thirdPersonRows(rows);
                    rows.header("empty_hand")
                            .setting("hideEmptyHand", EMPTY_HAND)
                            .setting("emptyHandSize", EMPTY_HAND)
                            .group("position", EMPTY_HAND, "emptyHand", "X", "Y", "Z");
                    animationRows(rows);
                    rows.header("sword_blocking")
                            .setting("swordBlocking", SWORD_BLOCKING)
                            .visibleWhen(() -> ScaleMeConfig.swordBlocking, SettingsPages::blockingRows);
                })
                .build();
    }

    // Shared by the Hand page and an item override's page, which edit the same settings in different places.
    private static void handItemRows(Page.Builder rows) {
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
                        .group("rotation", OFF_HAND, "offItem", "Pitch", "Yaw", "Roll"));
    }

    private static void thirdPersonRows(Page.Builder rows) {
        rows.header("third_person_items")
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
                .setting("mainAdvancedSwing", MAIN_HAND)
                .visibleWhen(() -> HandOverrides.editedSettings().mainAdvancedSwing, advanced -> advancedSwingRows(advanced, "main", MAIN_HAND))
                .visibleWhen(() -> !HandOverrides.editedSettings().mainAdvancedSwing, simple -> simpleSwingRows(simple, "main", MAIN_HAND))
                .setting("repeatedSwings", BOTH_HANDS)

                .header("off_hand_animation")
                .setting("offHandSameAnimation", OFF_HAND)
                .visibleWhen(() -> !HandOverrides.editedSettings().offHandSameAnimation, offHand -> offHand
                        .setting("offEquipAnimation", OFF_HAND)
                        .setting("offLowerAfterUse", OFF_HAND)
                        .setting("offSwingStyle", OFF_HAND)
                        .setting("offSwingSpeed", OFF_HAND)
                        .setting("offIgnoreHaste", OFF_HAND)
                        .setting("offIgnoreMiningFatigue", OFF_HAND)
                        .setting("offAdvancedSwing", OFF_HAND)
                        .visibleWhen(() -> HandOverrides.editedSettings().offAdvancedSwing, advanced -> advancedSwingRows(advanced, "off", OFF_HAND))
                        .visibleWhen(() -> !HandOverrides.editedSettings().offAdvancedSwing, simple -> simpleSwingRows(simple, "off", OFF_HAND)));
    }

    private static void simpleSwingRows(Page.Builder rows, String hand, PreviewTarget target) {
        boolean main = hand.equals("main");
        rows.setting(hand + "SwingStrength", target)
                .setting(hand + "SwingFollowsSize", target)
                .visibleWhen(() -> !(main ? HandOverrides.editedSettings().mainSwingFollowsSize : HandOverrides.editedSettings().offSwingFollowsSize),
                        movement -> movement.setting(hand + "SwingMovement", target));
    }

    private static void advancedSwingRows(Page.Builder rows, String hand, PreviewTarget target) {
        for (String field : new String[]{"SwingTurnX", "SwingTurnY", "SwingTurnZ", "SwingFollowsSize", "SwingMoveX", "SwingMoveY", "SwingMoveZ", "SwingAngle"}) {
            rows.setting(hand + field, target);
        }
        boolean main = hand.equals("main");
        rows.visibleWhen(() -> (main ? HandOverrides.editedSettings().mainSwingAngle : HandOverrides.editedSettings().offSwingAngle) != 0,
                turnBack -> turnBack.setting(hand + "SwingTurnBack", target));
    }

    private static void blockingRows(Page.Builder rows) {
        rows.setting("blockPose", SWORD_BLOCKING)
                .setting("swingWhileBlocking", SWORD_BLOCKING);
    }

    private static Page view() {
        return Page.builder("scaleme.screen.page.view", PreviewMode.CAMERA)
                .header("camera")
                .setting("perspectiveCycle", NONE)
                .setting("thirdPersonCrosshair", THIRD_PERSON_CROSSHAIR)
                .setting("thirdPersonDistance", CAMERA_DISTANCE)
                .setting("scrollZoom", CAMERA_DISTANCE)
                .setting("showOwnNameTag", OWN_NAME_TAG)
                .header("other_players")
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
                .header("totem_animation")
                .setting("totemAnimationSize", TOTEM_ANIMATION)
                .setting("totemAnimationDuration", TOTEM_ANIMATION)
                .setting("totemAnimationHeight", TOTEM_ANIMATION)
                .header("hypixel")
                .setting("showHypixelNotice", NONE)
                .build();
    }
}
//?}
