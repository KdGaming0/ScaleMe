package com.github.kdgaming0.scaleme.gui.settings;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.gui.OverrideKind;
import com.github.kdgaming0.scaleme.gui.component.preview.LineupGroup;
import com.github.kdgaming0.scaleme.gui.settings.Page.PreviewMode;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.github.kdgaming0.scaleme.util.HypixelLocation;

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
                animationRows(rows);
                rows.visibleWhen(() -> ScaleMeConfig.swordBlocking, blocking -> blockingRows(blocking.header("sword_blocking")));
                thirdPersonRows(rows);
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
                .overrideLink(OverrideKind.PLAYERS)
                .header("mob_size")
                .setting("hostileMobScale", HOSTILE_MOB)
                .setting("neutralMobScale", NEUTRAL_MOB)
                .setting("passiveMobScale", PASSIVE_MOB)
                .setting("bossMobScale", BOSS_MOB)
                .setting("otherEntityScale", OTHER_ENTITY)
                .overrideLink(OverrideKind.MOBS)
                .header("dropped_items")
                .setting("droppedItemScale", ITEM)
                .setting("droppedItemSpin", ITEM)
                .visibleWhen(() -> ScaleMeConfig.droppedItemSpin, rows -> rows
                        .setting("droppedItemSpinSpeed", ITEM))
                .setting("droppedItemBobbing", ITEM_BOBBING)
                .setting("droppedItemsLieFlat", ITEM)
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
                .needsHook(HookFeatures.NAME_TAG_BACKGROUND, rows -> rows.setting("nameTagBackground", ALL))
                .needsHook(HookFeatures.NAME_TAG_SHADOW, rows -> rows.setting("nameTagShadow", ALL))
                .needsHook(HookFeatures.NAME_TAGS_THROUGH_WALLS, rows -> rows.setting("nameTagsThroughWalls", ALL))
                .setting("showOwnNameTag", OWN_PLAYER)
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
                .enabledWhen(() -> ScaleMeConfig.customHandEnabled, rows -> rows
                        .setting("hideOffHandItem", OFF_HAND))
                .preset()
                .enabledWhen(() -> ScaleMeConfig.customHandEnabled, rows -> {
                    rows.overrideLink(OverrideKind.ITEMS);
                    handItemRows(rows);
                    rows.header("empty_hand")
                            .setting("hideEmptyHand", EMPTY_HAND)
                            .setting("emptyHandSize", EMPTY_HAND)
                            .group("position", EMPTY_HAND, "emptyHand", "X", "Y", "Z");
                    rows.header("hand_view")
                            .setting("handFov", BOTH_HANDS)
                            .setting("handSway", BOTH_HANDS)
                            .setting("handBobbing", BOTH_HANDS);
                    animationRows(rows);
                    rows.header("sword_blocking")
                            .setting("swordBlocking", SWORD_BLOCKING)
                            .visibleWhen(() -> ScaleMeConfig.swordBlocking, SettingsPages::blockingRows);
                    thirdPersonRows(rows);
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
                .needsHook(HookFeatures.CROSSHAIR, rows -> rows.setting("thirdPersonCrosshair", THIRD_PERSON_CROSSHAIR))
                .needsHook(HookFeatures.CAMERA_DISTANCE, rows -> rows.setting("thirdPersonDistance", CAMERA_DISTANCE))
                .setting("scrollZoom", CAMERA_DISTANCE)
                .header("other_players")
                .setting("hideOtherPlayersMode", NONE)
                .visibleWhen(() -> ScaleMeConfig.hideOtherPlayersMode == ScaleMeConfig.HideOtherPlayers.WITHIN, rows -> rows
                        .setting("hideOtherPlayersDistance", NONE))
                .visibleWhen(() -> ScaleMeConfig.hideOtherPlayersMode != ScaleMeConfig.HideOtherPlayers.OFF
                        && HypixelLocation.onSkyblock(), rows -> rows
                        .setting("hideOnlyInChosenAreas", NONE)
                        .visibleWhen(() -> ScaleMeConfig.hideOnlyInChosenAreas, areas -> areas
                                .skyblockAreas("hideInSkyblockAreas", NONE)))
                .needsHook(HookFeatures.HIDDEN_PLAYER_PARTICLES, rows -> rows.setting("hiddenPlayerParticles", NONE))
                .header("overlays")
                .needsHook(HookFeatures.FIRE_OVERLAY_HEIGHT, rows -> rows.setting("fireOverlayLower", FIRE_OVERLAY))
                .needsHook(HookFeatures.FIRE_OVERLAY_OPACITY, rows -> rows.setting("fireOverlayOpacity", FIRE_OVERLAY))
                .needsHook(HookFeatures.PUMPKIN_OVERLAY_OPACITY, rows -> rows.setting("pumpkinOverlayOpacity", PUMPKIN_OVERLAY))
                .needsHook(HookFeatures.POWDER_SNOW_OVERLAY_OPACITY, rows -> rows.setting("powderSnowOverlayOpacity", POWDER_SNOW_OVERLAY))
                .needsHook(HookFeatures.PORTAL_OVERLAY_OPACITY, rows -> rows.setting("portalOverlayOpacity", PORTAL_OVERLAY))
                .needsHook(HookFeatures.UNDERWATER_OVERLAY_OPACITY, rows -> rows.setting("underwaterOverlayOpacity", UNDERWATER_OVERLAY))
                .needsHook(HookFeatures.SPYGLASS_OVERLAY_OPACITY, rows -> rows.setting("spyglassOverlayOpacity", SPYGLASS_OVERLAY))
                .header("totem_animation")
                .needsHook(HookFeatures.TOTEM_ANIMATION, rows -> rows
                        .setting("totemAnimationSize", TOTEM_ANIMATION)
                        .setting("totemAnimationDuration", TOTEM_ANIMATION)
                        .setting("totemAnimationHeight", TOTEM_ANIMATION))
                .header("hypixel")
                .setting("showHypixelNotice", NONE)
                .build();
    }
}
//?}
