package com.github.kdgaming0.scaleme.testmod;

import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordedFrame;
import jdk.jfr.consumer.RecordedMethod;
import jdk.jfr.consumer.RecordedStackTrace;
import jdk.jfr.consumer.RecordedThread;
import jdk.jfr.consumer.RecordingFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Run by the profileReport task, outside the game: reads the IntelliJ profiler snapshot of a Profile World run and
 * says, for each phase {@link TestProfile} ran, how much of the render thread's time and allocation is Scale Me's own.
 * Uses only the JDK, so it runs without Minecraft on the classpath.
 * <p>
 * A sample is Scale Me's when a Scale Me frame is on its stack and the game hasn't been called back into below it
 * through a wrapped operation; vanilla work that merely passes through a hook is not counted.
 */
public final class ProfileReport {
    private static final String MARKER_CLASS = "TestProfile";
    private static final String MARKER_METHOD = "phaseMarker";
    // Marker samples closer together than this belong to one marker.
    private static final long CLUSTER_GAP_NANOS = 1_000_000_000L;
    private static final int TOP_METHODS = 6;

    private ProfileReport() {}

    private record Sample(long thread, long time, boolean marker, boolean inLoop, boolean mixin, String owner, double weight) {}

    private record Phase(String name, int seconds, double fps, int entities) {}

    private record Result(String name, int samples, int owned, double ownedBytesPerSecond, double fps) {
        double share() {
            return samples == 0 ? 0.0D : 100.0D * owned / samples;
        }
    }

    public static void main(String[] args) throws IOException {
        Path profiles = Path.of(args[0]);
        Path snapshot = snapshot(Path.of(args[1]), args[2]);
        if (snapshot == null) {
            fail("No snapshot named " + args[2] + "*.jfr in " + args[1] + ". Run the Profile World configuration with "
                    + "IntelliJ's profiler first, or pass -Psnapshot=<file>.");
            return;
        }

        List<Sample> cpu = new ArrayList<>();
        List<Sample> allocations = new ArrayList<>();
        read(snapshot, cpu, allocations);
        cpu.sort(Comparator.comparingLong(Sample::time));
        allocations.sort(Comparator.comparingLong(Sample::time));

        StringBuilder out = new StringBuilder();
        out.append("Snapshot: ").append(snapshot).append('\n');
        out.append("Render thread: ").append(cpu.size()).append(" CPU samples, ").append(allocations.size())
                .append(" allocation samples\n\n");

        List<Result> results = new ArrayList<>();
        results.add(startup(cpu, out));

        List<Phase> phases = phases(profiles.resolve("phases.tsv"));
        List<long[]> cpuWindows = windows(cpu);
        List<long[]> allocationWindows = windows(allocations);
        if (phases.isEmpty() || cpuWindows.size() != phases.size()) {
            out.append("No phases: phases.tsv lists ").append(phases.size()).append(" and the snapshot holds ")
                    .append(cpuWindows.size()).append(" marked windows, so the whole run is reported as one.\n");
            results.add(result("Whole run", cpu, allocations, null, null, 0, 0.0D, out));
        } else {
            boolean allocationsMarked = allocationWindows.size() == phases.size();
            if (!allocationsMarked) out.append("Allocation samples hold no phase markers, so allocation is left out.\n");
            // The first phase only warms the JVM up.
            for (int i = 1; i < phases.size(); i++) {
                Phase phase = phases.get(i);
                results.add(result(phase.name + " (" + phase.entities + " entities)", cpu, allocations, cpuWindows.get(i),
                        allocationsMarked ? allocationWindows.get(i) : null, phase.seconds, phase.fps, out));
            }
        }

        out.insert(0, table(results, previous(profiles, snapshot)) + "\n");
        String name = snapshot.getFileName().toString().replaceFirst("\\.jfr$", "");
        Files.createDirectories(profiles);
        Files.writeString(profiles.resolve(name + ".txt"), out);
        Files.write(profiles.resolve(name + ".tsv"), results.stream()
                .map(r -> String.format(Locale.ROOT, "%s\t%.3f\t%.1f\t%.0f", r.name, r.share(), r.fps, r.ownedBytesPerSecond)).toList());
        System.out.println(out);
        System.out.println("Report saved to " + profiles.resolve(name + ".txt"));
    }

    private static void fail(String message) {
        System.err.println(message);
        System.exit(1);
    }

    // The file itself, or the newest snapshot in the folder that the run configuration's name starts.
    private static Path snapshot(Path where, String prefix) throws IOException {
        if (Files.isRegularFile(where)) return where;
        if (!Files.isDirectory(where)) return null;
        try (Stream<Path> files = Files.list(where)) {
            return files.filter(file -> file.getFileName().toString().startsWith(prefix) && file.toString().endsWith(".jfr"))
                    .max(Comparator.comparingLong(file -> file.toFile().lastModified())).orElse(null);
        }
    }

    // Keeps the render thread's samples: the thread with the game's main method on its stacks. Its name differs between
    // event types, and a deep stack can be cut off before main, so one such stack marks the whole thread.
    private static void read(Path snapshot, List<Sample> cpu, List<Sample> allocations) throws IOException {
        List<Sample> allCpu = new ArrayList<>();
        List<Sample> allAllocations = new ArrayList<>();
        Set<Long> cpuThreads = new HashSet<>();
        Set<Long> allocationThreads = new HashSet<>();
        try (RecordingFile file = new RecordingFile(snapshot)) {
            while (file.hasMoreEvents()) {
                RecordedEvent event = file.readEvent();
                String type = event.getEventType().getName();
                boolean execution = type.equals("jdk.ExecutionSample");
                if (!execution && !type.equals("jdk.ObjectAllocationSample")) continue;
                RecordedStackTrace stack = event.getStackTrace();
                if (stack == null) continue;

                boolean render = false;
                boolean marker = false;
                boolean inLoop = false;
                boolean mixin = false;
                boolean wrapped = false;
                String owner = null;
                for (RecordedFrame frame : stack.getFrames()) {
                    RecordedMethod method = frame.getMethod();
                    if (method == null || method.getType() == null) continue;
                    String owning = method.getType().getName().replace('/', '.');
                    String name = method.getName();
                    if (owning.equals("net.minecraft.client.main.Main") && name.equals("main")) render = true;
                    if (owning.endsWith(MARKER_CLASS) && name.equals(MARKER_METHOD)) marker = true;
                    if (owning.equals("net.minecraft.client.Minecraft") && name.equals("runTick")) inLoop = true;
                    if (owning.startsWith("org.spongepowered.asm.mixin")) mixin = true;
                    if (owner != null) continue;
                    boolean extras = owning.contains("mixinextras") || name.contains("mixinextras");
                    boolean scaleMe = !owning.contains(".testmod.")
                            && (owning.toLowerCase(Locale.ROOT).contains("scaleme") || name.toLowerCase(Locale.ROOT).contains("scaleme"));
                    if (scaleMe) {
                        // A wrapped call at or below the innermost Scale Me frame means the game is running again.
                        owner = wrapped || extras ? "" : owning.substring(owning.lastIndexOf('.') + 1) + "." + name;
                    } else if (extras) {
                        wrapped = true;
                    }
                }
                RecordedThread thread = event.getThread(execution ? "sampledThread" : "eventThread");
                long threadId = thread == null ? -1L : thread.getId();
                if (render) (execution ? cpuThreads : allocationThreads).add(threadId);
                if (owner != null && owner.isEmpty()) owner = null;
                double weight = execution ? 1.0D : event.getDouble("weight");
                long time = event.getStartTime().getEpochSecond() * 1_000_000_000L + event.getStartTime().getNano();
                (execution ? allCpu : allAllocations).add(new Sample(threadId, time, marker, inLoop, mixin, owner, weight));
            }
        }
        for (Sample sample : allCpu) {
            if (cpuThreads.contains(sample.thread)) cpu.add(sample);
        }
        for (Sample sample : allAllocations) {
            if (allocationThreads.contains(sample.thread)) allocations.add(sample);
        }
    }

    private static List<Phase> phases(Path file) throws IOException {
        List<Phase> phases = new ArrayList<>();
        if (!Files.isRegularFile(file)) return phases;
        for (String line : Files.readAllLines(file)) {
            String[] parts = line.split("\t");
            if (parts.length == 4) {
                phases.add(new Phase(parts[0], Integer.parseInt(parts[1]), Double.parseDouble(parts[2]), Integer.parseInt(parts[3])));
            }
        }
        return phases;
    }

    // Each phase has a marker before and after it: the windows between the 1st and 2nd, the 3rd and 4th, and so on.
    // The two sample kinds use different clocks, so each kind's windows come from its own markers.
    private static List<long[]> windows(List<Sample> samples) {
        List<long[]> markers = new ArrayList<>();
        for (Sample sample : samples) {
            if (!sample.marker) continue;
            if (!markers.isEmpty() && sample.time - markers.get(markers.size() - 1)[1] < CLUSTER_GAP_NANOS) {
                markers.get(markers.size() - 1)[1] = sample.time;
            } else {
                markers.add(new long[]{sample.time, sample.time});
            }
        }
        List<long[]> windows = new ArrayList<>();
        if (markers.size() % 2 != 0) return windows;
        for (int i = 0; i < markers.size(); i += 2) windows.add(new long[]{markers.get(i)[1], markers.get(i + 1)[0]});
        return windows;
    }

    // Everything before the game's first frame. Mixin work is all mods' together; a profile can't split it per mod.
    private static Result startup(List<Sample> cpu, StringBuilder out) {
        int samples = 0;
        int owned = 0;
        int mixin = 0;
        Map<String, Integer> owners = new HashMap<>();
        for (Sample sample : cpu) {
            if (sample.inLoop) break;
            samples++;
            if (sample.mixin) mixin++;
            if (sample.owner != null) {
                owned++;
                owners.merge(sample.owner, 1, Integer::sum);
            }
        }
        out.append("Startup, before the first frame: ").append(samples).append(" samples, ").append(owned)
                .append(" Scale Me's, ").append(mixin).append(" applying mixins (all mods)\n");
        top(owners, out);
        return new Result("Startup", samples, owned, 0.0D, 0.0D);
    }

    private static Result result(String name, List<Sample> cpu, List<Sample> allocations, long[] cpuWindow,
                                 long[] allocationWindow, int seconds, double fps, StringBuilder out) {
        int samples = 0;
        int owned = 0;
        Map<String, Integer> owners = new HashMap<>();
        for (Sample sample : cpu) {
            if (!inWindow(sample, cpuWindow) || sample.marker) continue;
            samples++;
            if (sample.owner != null) {
                owned++;
                owners.merge(sample.owner, 1, Integer::sum);
            }
        }
        double bytes = 0.0D;
        double ownedBytes = 0.0D;
        if (cpuWindow == null || allocationWindow != null) {
            for (Sample sample : allocations) {
                if (!inWindow(sample, allocationWindow) || sample.marker) continue;
                bytes += sample.weight;
                if (sample.owner != null) ownedBytes += sample.weight;
            }
        }
        double perSecond = seconds > 0 ? ownedBytes / seconds : 0.0D;
        out.append('\n').append(name).append(": ").append(samples).append(" samples, ").append(owned).append(" Scale Me's");
        if (seconds > 0) {
            out.append(String.format(Locale.ROOT, ", allocating %.0f KB/s of the thread's %.0f KB/s",
                    perSecond / 1024.0D, bytes / seconds / 1024.0D));
        }
        out.append('\n');
        top(owners, out);
        return new Result(name, samples, owned, perSecond, fps);
    }

    private static boolean inWindow(Sample sample, long[] window) {
        return window == null || sample.time > window[0] && sample.time < window[1];
    }

    private static void top(Map<String, Integer> owners, StringBuilder out) {
        owners.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).limit(TOP_METHODS)
                .forEach(entry -> out.append(String.format(Locale.ROOT, "  %4d  %s%n", entry.getValue(), entry.getKey())));
    }

    // The newest earlier report's shares, by phase name.
    private static Map<String, Double> previous(Path profiles, Path snapshot) throws IOException {
        Map<String, Double> shares = new HashMap<>();
        if (!Files.isDirectory(profiles)) return shares;
        String own = snapshot.getFileName().toString().replaceFirst("\\.jfr$", "") + ".tsv";
        Path newest;
        try (Stream<Path> files = Files.list(profiles)) {
            newest = files.filter(file -> file.toString().endsWith(".tsv") && !file.getFileName().toString().equals(own)
                            && !file.getFileName().toString().equals("phases.tsv"))
                    .max(Comparator.comparingLong(file -> file.toFile().lastModified())).orElse(null);
        }
        if (newest == null) return shares;
        for (String line : Files.readAllLines(newest)) {
            String[] parts = line.split("\t");
            if (parts.length >= 2) shares.put(parts[0], Double.parseDouble(parts[1]));
        }
        return shares;
    }

    private static String table(List<Result> results, Map<String, Double> previous) {
        StringBuilder table = new StringBuilder();
        table.append(String.format(Locale.ROOT, "%-34s %8s %8s %9s %9s %8s%n", "Phase", "Samples", "ScaleMe", "Share", "Previous", "FPS"));
        for (Result result : results) {
            Double before = previous.get(result.name);
            table.append(String.format(Locale.ROOT, "%-34s %8d %8d %8.2f%% %9s %8s%n", result.name, result.samples, result.owned,
                    result.share(), before == null ? "-" : String.format(Locale.ROOT, "%.2f%%", before),
                    result.fps > 0.0D ? String.format(Locale.ROOT, "%.0f", result.fps) : "-"));
        }
        table.append("A share under about 0.5% is a handful of samples: compare the sample counts before reading a change into it.\n");
        return table.toString();
    }
}
