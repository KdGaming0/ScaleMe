package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.util.ArmorStandNameTags;
import com.github.kdgaming0.scaleme.util.EntityScales;
import com.github.kdgaming0.scaleme.util.NameTagScales;
import com.github.kdgaming0.scaleme.util.MobScales;
import com.github.kdgaming0.scaleme.util.SwordBlocking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
// Render states were added in 1.21.2.
//? if >=1.21.2 {
import com.github.kdgaming0.scaleme.duck.RenderExtrasHolder;
import com.github.kdgaming0.scaleme.util.DroppedItemPhysics;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
//?}

// Only with -Psmoke: walks through every scene unattended, logs what the mod decided, saves a screenshot of
// each scene, and quits. Proves a version launches and runs, but a person still has to judge how it looks.
final class TestSmoke {
    private static final Logger LOGGER = LoggerFactory.getLogger("ScaleMe Smoke");
    private static final boolean ENABLED = Boolean.getBoolean("scaleme.test.smoke");
    // A scene shows at least this long; one with a script stays until its script has played through once.
    private static final int TICKS_PER_SCENE = 30;
    private static final int FIRST_SCENE_TICK = 100;

    private static int scenesDone;
    private static int problems;
    // Set once the last scene is reported: the client still ticks once after it is told to stop.
    private static boolean finished;

    private TestSmoke() {}

    // Logged in the words the log is searched for, and counted in the run's last line. Scenes report through this too.
    static void problem(String message, Object... arguments) {
        problems++;
        LOGGER.error("SMOKE PROBLEM " + message, arguments);
    }

    static void tick(Minecraft client, int ticksInWorld) {
        if (!ENABLED || finished || ticksInWorld < FIRST_SCENE_TICK || TestRunner.sceneTicks() < TICKS_PER_SCENE) return;
        if (ScriptPlayer.hasScript() && !ScriptPlayer.playedOnce()) return;

        report(client);
        scenesDone++;

        if (scenesDone < TestRunner.sceneCount()) {
            TestRunner.showScene(client, scenesDone);
        } else {
            // Last, because Carpet looks names up online and the players arrive a few seconds after the build.
            checkPlayers(client);
            checkOptionalHooks();
            finished = true;
            LOGGER.info("SMOKE DONE scenes={} problems={}", scenesDone, problems);
            client.stop();
        }
    }

    private static void checkPlayers(Minecraft client) {
        int found = 0;
        for (Player player : client.level.players()) {
            if (player == client.player) continue;
            found++;
            boolean real = StationBuilder.REAL_PLAYERS.contains(player.getScoreboardName());
            if (real == EntityScales.isNpc(player)) {
                problem("{} has UUID version {}", player.getScoreboardName(), player.getUUID().version());
            }
        }
        int expected = StationBuilder.REAL_PLAYERS.size() + StationBuilder.NPCS.size();
        if (found != expected) {
            problem("expected {} test players, found {}", expected, found);
        }
    }

    // The culling checks first ask, from the settings alone, whether anything could be drawn larger, and skip the
    // entity when not. Each of those gates must agree with the rule it stands in for, or enlarged things get culled.
    private static void checkCullingGates(Minecraft client) {
        boolean tags = gate(NameTagScales.class, "canEnlargeTags");
        boolean heldItems = gate(EntityScales.class, "canEnlargeHeldItems");
        boolean labels = gate(ArmorStandNameTags.class, "canChangeLabels");
        String scene = TestRunner.scene().name;
        for (Entity entity : client.level.entitiesForRendering()) {
            String who = entity.getScoreboardName() + " (" + MobScales.typeId(entity) + ")";
            if (!tags && (entity instanceof Player || entity.hasCustomName())) {
                float tagScale = NameTagScales.nameTagScale(entity) * NameTagScales.distanceTagScale(entity);
                if (tagScale > 1.0F) problem("[{}] {}: name tag scale {} but canEnlargeTags is false", scene, who, tagScale);
            }
            if (!heldItems && entity instanceof LivingEntity holder) {
                boolean rightHanded = holder.getMainArm() == HumanoidArm.RIGHT;
                float right = EntityScales.heldItemScale(holder, 0, rightHanded ? holder.getMainHandItem() : holder.getOffhandItem());
                float left = EntityScales.heldItemScale(holder, 1, rightHanded ? holder.getOffhandItem() : holder.getMainHandItem());
                if (Math.max(right, left) > 1.0F) problem("[{}] {}: held item scale {} but canEnlargeHeldItems is false", scene, who, Math.max(right, left));
            }
            if (!labels && entity instanceof ArmorStand stand && stand.shouldShowName() && ArmorStandNameTags.resolve(stand) != null) {
                problem("[{}] {}: label layout changes but canChangeLabels is false", scene, who);
            }
        }
    }

    private static boolean gate(Class<?> owner, String name) {
        try {
            Method method = owner.getDeclaredMethod(name);
            method.setAccessible(true);
            return (boolean) method.invoke(null);
        } catch (ReflectiveOperationException e) {
            problem("can't call {}.{}: {}", owner.getSimpleName(), name, e.toString());
            return true;
        }
    }

    // An optional hook only logs a warning when its target is missing, so on our own versions a skipped one is a
    // broken target. No checks at all means the reporter never ran, and nothing was proven.
    @SuppressWarnings("unchecked")
    private static void checkOptionalHooks() {
        try {
            Class<?> hooks = Class.forName("com.github.kdgaming0.scaleme.compat.OptionalHooks");
            hooks.getMethod("checkFinished").invoke(null);
            Field checked = hooks.getDeclaredField("CHECKED");
            Field skipped = hooks.getDeclaredField("SKIPPED");
            checked.setAccessible(true);
            skipped.setAccessible(true);
            int count = ((AtomicInteger) checked.get(null)).get();
            if (count == 0) problem("no optional hooks were checked");
            for (String hook : (List<String>) skipped.get(null)) problem("optional hook {} found nothing to hook", hook);
            LOGGER.info("SMOKE optional hooks checked={}", count);
        } catch (ReflectiveOperationException e) {
            problem("can't read optional hooks: {}", e.toString());
        }
    }

    // Extracts every entity's render state again and checks that each value Scale Me stores on it is the one decided
    // for that entity, so a value can't end up in another's place.
    //? if >=1.21.2 {
    private static void checkRenderStates(Minecraft client) {
        for (Entity entity : client.level.entitiesForRendering()) {
            EntityRenderState state = client.getEntityRenderDispatcher().getRenderer(entity).createRenderState(entity, 1.0F);
            RenderExtrasHolder extras = RenderExtrasHolder.of(state);
            String who = entity.getScoreboardName() + " (" + MobScales.typeId(entity) + ")";
            expect(who, "other scale", extras.scaleme$otherScale(), EntityScales.otherEntityScale(entity));
            // An armor stand's tag is sized by its label layout instead; unnamed entities skip tag scale extraction.
            //? if >=26.1 {
            boolean hasTag = state.nameTag != null || state.scoreText != null;
            //?} else
            //boolean hasTag = state.nameTag != null;
            if (!(entity instanceof ArmorStand) && hasTag) {
                expect(who, "name tag scale", extras.scaleme$nameTagScale(), NameTagScales.nameTagScale(entity) * NameTagScales.distanceTagScale(entity));
            }
            if (entity instanceof EnderDragon dragon) expect(who, "model scale", extras.scaleme$modelScale(), EntityScales.mobScale(dragon));
            if (entity instanceof ItemEntity item) {
                expect(who, "on ground", extras.scaleme$onGround() ? 1.0F : 0.0F, DroppedItemPhysics.resting(item) ? 1.0F : 0.0F);
                expect(who, "rest angle", extras.scaleme$restAngle(), item.bobOffs);
            }
            if (entity instanceof Player) {
                expect(who, "sword blocking", extras.scaleme$swordBlocking() ? 1.0F : 0.0F, SwordBlocking.thirdPerson(entity) ? 1.0F : 0.0F);
            }
            if (state instanceof ArmedEntityRenderState && entity instanceof LivingEntity holder) {
                expect(who, "right held item scale", extras.scaleme$heldItemScale(HumanoidArm.RIGHT),
                        EntityScales.heldItemScale(holder, 0, holder.getItemHeldByArm(HumanoidArm.RIGHT)));
                expect(who, "left held item scale", extras.scaleme$heldItemScale(HumanoidArm.LEFT),
                        EntityScales.heldItemScale(holder, 1, holder.getItemHeldByArm(HumanoidArm.LEFT)));
            }
        }
    }

    private static void expect(String who, String what, float stored, float decided) {
        if (stored != decided) problem("[{}] {}: {} is {} on the render state, but {} was decided", TestRunner.scene().name, who, what, stored, decided);
    }
    //?}

    private static void report(Minecraft client) {
        //? if >=1.21.2
        checkRenderStates(client);
        checkCullingGates(client);
        StringBuilder scales = new StringBuilder();
        for (Player player : client.level.players()) {
            scales.append(' ').append(player.getScoreboardName()).append('=').append(EntityScales.modelScale(player))
                    .append('/').append(NameTagScales.nameTagScale(player));
        }
        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity instanceof Mob mob) {
                scales.append(' ').append(MobScales.typeId(mob)).append('=').append(EntityScales.modelScale(mob));
            } else if (EntityScales.otherEntityScale(entity) != 1.0F && entity.distanceTo(client.player) < 16.0F) {
                scales.append(' ').append(MobScales.typeId(entity)).append('=').append(EntityScales.otherEntityScale(entity));
            }
        }
        Scene scene = TestRunner.scene();
        if (scene.blocking != null && SwordBlocking.firstPerson(InteractionHand.MAIN_HAND) != scene.blocking) {
            problem("[{}] the main hand {} the sword block pose", scene.name, scene.blocking ? "doesn't show" : "shows");
        }
        LOGGER.info("SMOKE scene={} [{}: {}] item={} models/tags:{}",
                scenesDone + 1, scene.group, scene.name, EntityScales.droppedItemScale(), scales);

        String file = String.format("scene-%02d.png", scenesDone + 1);
        // The render target moved to GameRenderer in 26.2. Before 1.21.9, grab has no int argument.
        //? if >=26.2 {
        Screenshot.grab(client.gameDirectory, file, client.gameRenderer.mainRenderTarget(), 1, message -> {});
        //?} elif >=1.21.9 {
        /*Screenshot.grab(client.gameDirectory, file, client.getMainRenderTarget(), 1, message -> {});
        *///?} else
        //Screenshot.grab(client.gameDirectory, file, client.getMainRenderTarget(), message -> {});
    }
}
