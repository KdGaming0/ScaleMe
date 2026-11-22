package com.github.kdgaming0.scaleme.gui.component.preview;

//? if >=1.21.10 {
import com.daqem.uilib.gui.component.AbstractComponent;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.duck.RenderExtrasHolder;
import com.github.kdgaming0.scaleme.gui.ScaleMeStyle;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.util.DroppedItemPhysics;
import com.github.kdgaming0.scaleme.util.DroppedItemTags;
import com.github.kdgaming0.scaleme.util.EntityScales;
import com.github.kdgaming0.scaleme.util.NameTagScales;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.util.LightCoordsUtil;
//?} else
//import net.minecraft.client.renderer.LightTexture;
//? if >=1.21.11 {
import net.minecraft.util.Util;
//?} else
//import net.minecraft.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * The Scale page's preview: every kind of entity the mod resizes, side by side on one floor line, drawn through the
 * same renderers and mixins as the world. Zooms out to keep the tallest in frame and marks each one's normal size.
 */
public class LineupPreviewComponent extends AbstractComponent {
    private static final float BODY_ROTATION = 180.0F + 25.0F;
    private static final Quaternionf MODEL_ROTATION = new Quaternionf().rotateZ((float) Math.PI);
    private static final Quaternionf CAMERA_ANGLE = new Quaternionf();

    private static final float MIN_FRAME_HEIGHT = 3.4F;
    private static final float MIN_FRAME_WIDTH = 0.9F;
    private static final float TAG_REACH = 0.75F;
    private static final int TOP_MARGIN = 8;
    private static final int LABEL_AREA = 26;
    private static final int DASH = 4;
    private static final int FRAME_GAP = 4;
    private static final float ZOOM_SPEED = 0.2F;
    private static final Component HIDDEN = Component.translatable("scaleme.screen.preview.hidden");

    private final Supplier<List<LineupSlot>> group;
    private final Supplier<PreviewTarget> target;
    private final Predicate<LineupSlot> hidden;
    private final BooleanSupplier bobbing;
    private float displaySize = -1.0F;

    public LineupPreviewComponent(int x, int y, int width, int height, Supplier<List<LineupSlot>> group, Supplier<PreviewTarget> target) {
        this(x, y, width, height, group, target, slot -> false, () -> false);
    }

    /**
     * @param hidden  which entities are hidden in game, marked under their label
     * @param bobbing whether dropped items bob, as they do in game; otherwise they rest on the floor line
     */
    public LineupPreviewComponent(int x, int y, int width, int height, Supplier<List<LineupSlot>> group, Supplier<PreviewTarget> target,
                                  Predicate<LineupSlot> hidden, BooleanSupplier bobbing) {
        super(x, y, width, height);
        this.group = group;
        this.target = target;
        this.hidden = hidden;
        this.bobbing = bobbing;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
        graphics.nextStratum();
        List<LineupSlot> slots = group.get();
        int left = getTotalX();
        int top = getTotalY();
        int right = left + getWidth();
        int feetY = top + getHeight() - LABEL_AREA;
        float slotWidth = (float) getWidth() / slots.size();

        EntityRenderState[] states = new EntityRenderState[slots.size()];
        float tallest = MIN_FRAME_HEIGHT;
        float widest = MIN_FRAME_WIDTH;
        boolean bob = bobbing.getAsBoolean();
        for (int i = 0; i < slots.size(); i++) {
            states[i] = prepare(slots.get(i), bob ? Bob.BOBBING : Bob.RESTING);
            // A bobbing item is measured at the top of its bob, so the zoom holds still while it moves.
            EntityRenderState measured = bob && states[i] instanceof ItemEntityRenderState ? prepare(slots.get(i), Bob.TOP) : states[i];
            tallest = Math.max(tallest, heightOf(slots.get(i), measured));
            widest = Math.max(widest, widthOf(slots.get(i)));
        }

        float targetSize = Math.min((feetY - top - TOP_MARGIN) / tallest, slotWidth / widest);
        displaySize = displaySize < 0.0F ? targetSize : displaySize + (targetSize - displaySize) * ZOOM_SPEED;
        float size = displaySize;

        PreviewTarget highlighted = target.get();
        int bottom = top + getHeight();
        int edge = ScaleMeStyle.FRAME_EDGE;
        for (int i = 0; i < slots.size(); i++) {
            graphics.fill(frameLeft(i, left, slotWidth) + edge, feetY, frameRight(i, slots.size(), left, slotWidth) - edge,
                    bottom - edge, ScaleMeStyle.PANEL_BACKGROUND);
        }

        float centerX = left + getWidth() / 2.0F;
        float centerY = top + getHeight() / 2.0F;
        for (int i = 0; i < slots.size(); i++) {
            float slotCenter = left + (i + 0.5F) * slotWidth;
            Vector3f offset = new Vector3f((slotCenter - centerX) / size, (feetY - centerY) / size, 0.0F);
            graphics.entity(states[i], size, offset, MODEL_ROTATION, CAMERA_ANGLE, left, top, right, top + getHeight());
            drawLabel(graphics, slots.get(i), Math.round(slotCenter), feetY + 4, hidden.test(slots.get(i)));
        }

        for (int i = 0; i < slots.size(); i++) {
            int x0 = Math.round(left + i * slotWidth);
            drawNormalSize(graphics, x0, Math.round(x0 + slotWidth), feetY, normalHeight(slots.get(i), states[i]) * size, i == 0);
        }

        for (int i = 0; i < slots.size(); i++) {
            boolean active = highlighted != PreviewTarget.ALL && highlighted.highlights(slots.get(i).target());
            int x0 = frameLeft(i, left, slotWidth);
            ScaleMeStyle.sprite(graphics, active ? ScaleMeStyle.FRAME_ACTIVE : ScaleMeStyle.FRAME, x0, top,
                    frameRight(i, slots.size(), left, slotWidth) - x0, getHeight());
        }
    }

    private static int frameLeft(int index, int left, float slotWidth) {
        return Math.round(left + index * slotWidth) + (index == 0 ? 0 : FRAME_GAP / 2);
    }

    private static int frameRight(int index, int count, int left, float slotWidth) {
        return Math.round(left + (index + 1) * slotWidth) - (index == count - 1 ? 0 : FRAME_GAP - FRAME_GAP / 2);
    }

    private static EntityRenderState prepare(LineupSlot slot, Bob bob) {
        Entity entity = slot.entity();
        EntityRenderer<? super Entity, ?> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);
        EntityRenderState state = renderer.createRenderState(entity, 1.0F);
        state.shadowPieces.clear();
        state.outlineColor = EntityRenderState.NO_OUTLINE;
        //? if >=26.1 {
        state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
        //?} else
        //state.lightCoords = LightTexture.FULL_BRIGHT;
        if (state instanceof LivingEntityRenderState living) {
            living.bodyRot = BODY_ROTATION;
            living.yRot = 0.0F;
            living.xRot = 0.0F;
        }

        // Vanilla only shows tags near the camera and with the HUD on, so the lineup sets them itself.
        state.nameTag = slot.nameTag();
        state.nameTagAttachment = slot.nameTag() == null ? null
                : entity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, entity.getYRot());
        if (state instanceof ItemEntityRenderState item) {
            item.ageInTicks = Util.getMillis() / 50.0F;
            // Held at the bottom of its bob, resting on the floor line; with bobbing on it rises from there as in game.
            item.bobOffset = switch (bob) {
                case BOBBING -> -(float) (Math.PI / 2.0D);
                case RESTING -> -item.ageInTicks / 10.0F - (float) (Math.PI / 2.0D);
                case TOP -> -item.ageInTicks / 10.0F + (float) (Math.PI / 2.0D);
            };
            // The preview item isn't in a level, so it counts as lying on the ground.
            RenderExtrasHolder.of(item).scaleme$setOnGround(true);
            DroppedItemTags.raise(item);
        } else if ((entity instanceof Player || entity instanceof Mob) && state.nameTagAttachment != null && ScaleMeConfig.moveNameTagWithScale) {
            state.nameTagAttachment = state.nameTagAttachment.scale(EntityScales.modelScale(entity));
        }
        return state;
    }

    // How tall the entity is at scale 1, where its normal-size line is drawn; a dropped item at the bottom of its bob.
    private static float normalHeight(LineupSlot slot, EntityRenderState state) {
        if (state instanceof ItemEntityRenderState item) {
            return item.item.isEmpty() ? 0.0F : DroppedItemPhysics.itemTop(item, -1.0F);
        }
        return slot.entity().isInvisible() ? 0.0F : slot.entity().getBbHeight();
    }

    private static float heightOf(LineupSlot slot, EntityRenderState state) {
        Entity entity = slot.entity();
        Float scale = slot.modelScale();
        float height = state instanceof ItemEntityRenderState item && !item.item.isEmpty()
                ? DroppedItemPhysics.itemTop(item) : normalHeight(slot, state);
        float body = height * (scale == null ? 1.0F : scale) + heldItemReach(entity);
        Vec3 tag = state.nameTagAttachment;
        if (tag == null) return body;
        return Math.max(body, (float) tag.y + TAG_REACH * NameTagScales.nameTagScale(entity));
    }

    private static float widthOf(LineupSlot slot) {
        Float scale = slot.modelScale();
        return slot.entity().getBbWidth() * (scale == null ? 1.0F : scale) + 2.0F * heldItemReach(slot.entity());
    }

    // Large held items stick out past the body, so the lineup zooms out to keep them in their frame.
    private static float heldItemReach(Entity entity) {
        return entity instanceof LivingEntity living ? (float) EntityScales.heldItemReach(living) : 0.0F;
    }

    // Reference line for the size of the entity at scale 1
    private static void drawNormalSize(GuiGraphicsExtractor graphics, int x0, int x1, int feetY, float height, boolean label) {
        if (height <= 0.0F) return;
        int y = Math.round(feetY - height);
        for (int x = x0 + 4; x < x1 - 4; x += DASH * 2) {
            graphics.fill(x, y, Math.min(x + DASH, x1 - 4), y + 1, ScaleMeStyle.GUIDE_LINE);
        }
        if (!label) return;
        Font font = Minecraft.getInstance().font;
        graphics.text(font, Component.translatable("scaleme.screen.preview.normal_size"), x0 + 6, y - font.lineHeight - 1,
                ScaleMeStyle.SECONDARY_TEXT, true);
    }

    private static void drawLabel(GuiGraphicsExtractor graphics, LineupSlot slot, int centerX, int y, boolean hidden) {
        Font font = Minecraft.getInstance().font;
        graphics.centeredText(font, slot.label(), centerX, y, ScaleMeStyle.TEXT);
        // A hidden entity's size doesn't matter in game, so the mark takes the size's place.
        if (hidden) {
            graphics.centeredText(font, HIDDEN, centerX, y + font.lineHeight + 1, ScaleMeStyle.ACCENT);
            return;
        }

        Float scale = slot.modelScale();
        if (scale != null && scale != 1.0F) {
            String text = String.format(Locale.ROOT, "×%.2f", scale);
            graphics.centeredText(font, ScaleMeStyle.line(text), centerX, y + font.lineHeight + 1, ScaleMeStyle.SECONDARY_TEXT);
        }
    }

    private enum Bob {
        RESTING,
        BOBBING,
        TOP
    }
}
//?}
