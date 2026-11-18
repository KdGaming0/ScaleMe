package com.github.kdgaming0.scaleme.compat;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.mixin.transformer.ext.Extensions;
import org.spongepowered.asm.mixin.transformer.ext.IExtension;
import org.spongepowered.asm.mixin.transformer.ext.ITargetClassContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Mixin config plugin that reports optional hooks ({@link CompatHook}, {@code require = 0}) that found nothing to
 * hook, usually because another mod replaced or rewrote the target. Mixin itself skips them silently.
 * <p>
 * MixinExtras applies most of its injectors after the plugin's postApply, from its own Mixin extension, which can be
 * registered before or after this one. So a class is only checked once the next class transformed on its thread
 * reaches this extension, or when {@link #checkFinished()} is called, by which time every extension is done with it.
 * If the extension isn't active, nothing is checked rather than everything reported.
 */
public final class OptionalHooks implements IMixinConfigPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger("scaleme");
    private static final String COMPAT_HOOK = Type.getDescriptor(CompatHook.class);
    private static final Reporter REPORTER = new Reporter();
    // Optional handlers per target class (internal name) waiting for the class to finish: {handler name, feature}.
    private static final Map<String, List<String[]>> PENDING = new ConcurrentHashMap<>();
    // Each mixin's optional handlers, read once from its class: {handler name, feature}.
    private static final Map<String, List<String[]>> HOOKS = new ConcurrentHashMap<>();
    // Read by the test mod's smoke run, which counts a skipped hook as a problem and zero checks as a broken check.
    private static final AtomicInteger CHECKED = new AtomicInteger();
    private static final List<String> SKIPPED = new CopyOnWriteArrayList<>();
    // The features turned off, by their CompatHook name.
    private static final Set<String> OFF = ConcurrentHashMap.newKeySet();
    // Per thread, the class it transformed last, waiting until every extension is done with it. Classes load on more
    // than one thread, so a thread only checks its own.
    private static final Map<Thread, Finished> FINISHED = new ConcurrentHashMap<>();
    private static Extensions extensions;

    @Override
    public void onLoad(String mixinPackage) {
        synchronized (OptionalHooks.class) {
            if (extensions != null) return;
            Object transformer = MixinEnvironment.getCurrentEnvironment().getActiveTransformer();
            if (transformer instanceof IMixinTransformer mixinTransformer
                    && mixinTransformer.getExtensions() instanceof Extensions registry) {
                registry.add(REPORTER);
                extensions = registry;
            }
        }
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (extensions == null || !extensions.getActiveExtensions().contains(REPORTER)) return;
        List<String[]> hooks = HOOKS.computeIfAbsent(mixinClassName, name -> hooks(mixinInfo.getClassNode(0)));
        if (!hooks.isEmpty()) PENDING.computeIfAbsent(targetClass.name, name -> new ArrayList<>()).addAll(hooks);
    }

    private static List<String[]> hooks(ClassNode mixin) {
        List<String[]> hooks = new ArrayList<>();
        for (MethodNode handler : mixin.methods) {
            String feature = feature(handler);
            if (feature != null) hooks.add(new String[]{handler.name, feature});
        }
        return hooks.isEmpty() ? List.of() : hooks;
    }

    private static String feature(MethodNode method) {
        List<AnnotationNode> annotations = new ArrayList<>();
        if (method.visibleAnnotations != null) annotations.addAll(method.visibleAnnotations);
        if (method.invisibleAnnotations != null) annotations.addAll(method.invisibleAnnotations);
        for (AnnotationNode annotation : annotations) {
            if (!COMPAT_HOOK.equals(annotation.desc) || annotation.values == null) continue;
            for (int i = 0; i + 1 < annotation.values.size(); i += 2) {
                if ("value".equals(annotation.values.get(i))) return (String) annotation.values.get(i + 1);
            }
        }
        return null;
    }

    private static boolean isCalled(ClassNode targetClass, String handlerName) {
        String suffix = "$" + handlerName;
        for (MethodNode method : targetClass.methods) {
            for (AbstractInsnNode insn : method.instructions) {
                if (insn instanceof MethodInsnNode call && call.owner.equals(targetClass.name)
                        && (call.name.equals(handlerName) || call.name.endsWith(suffix))) return true;
            }
        }
        return false;
    }

    /**
     * Checks the classes every extension has finished with. Called again at client start and by the smoke run, so the
     * last class transformed is checked too.
     */
    public static void checkFinished() {
        for (Thread thread : FINISHED.keySet()) {
            Finished finished = FINISHED.remove(thread);
            if (finished != null) finished.check();
        }
    }

    /**
     * Whether a hook of this feature found nothing to hook, so the feature is turned off.
     */
    public static boolean isOff(String feature) {
        checkFinished();
        return OFF.contains(feature);
    }

    private record Finished(ClassNode targetClass, List<String[]> hooks) {
        void check() {
            for (String[] hook : hooks) {
                CHECKED.incrementAndGet();
                if (isCalled(targetClass, hook[0])) continue;
                SKIPPED.add(targetClass.name + "#" + hook[0]);
                OFF.add(hook[1]);
                String target = targetClass.name.substring(targetClass.name.lastIndexOf('/') + 1);
                // In development no other mod is the likely cause, but a target that changed in this version.
                if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
                    LOGGER.error("Scale Me: optional hook {} found nothing to hook in {}; check its target ('{}').", hook[0], target, hook[1]);
                } else {
                    LOGGER.warn("Scale Me turned off '{}' because another installed mod changes the same part of the game ({}) in a way Scale Me can't work alongside. This prevents a crash. The rest of Scale Me still works.", hook[1], target);
                }
            }
        }
    }

    private static final class Reporter implements IExtension {
        @Override
        public boolean checkActive(MixinEnvironment environment) {
            return true;
        }

        @Override
        public void preApply(ITargetClassContext context) {
        }

        @Override
        public void postApply(ITargetClassContext context) {
            ClassNode targetClass = context.getClassNode();
            List<String[]> hooks = PENDING.remove(targetClass.name);
            Finished previous = FINISHED.remove(Thread.currentThread());
            if (previous != null) previous.check();
            if (hooks != null) FINISHED.put(Thread.currentThread(), new Finished(targetClass, hooks));
        }

        @Override
        public void export(MixinEnvironment env, String name, boolean force, ClassNode classNode) {
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
