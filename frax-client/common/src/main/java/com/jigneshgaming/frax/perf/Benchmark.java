package com.jigneshgaming.frax.perf;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.jigneshgaming.frax.config.ConfigManager;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Records frame times for a fixed period and keeps a history of results. */
public final class Benchmark {
    private static final int HISTORY = 20;

    public record Result(String time, int seconds, double averageFps, double onePercentLow,
                         double pointOnePercentLow, double worstFrameMs, int renderDistance, String profile) {
        public String line() {
            return String.format(java.util.Locale.ROOT, "%s  avg %.0f  1%% low %.0f  0.1%% low %.0f  (RD %d)",
                    time, averageFps, onePercentLow, pointOnePercentLow, renderDistance);
        }
    }

    private long[] samples;
    private int count;
    private long startNanos;
    private long lastNanos;
    private int seconds;

    public boolean running() {
        return samples != null;
    }

    public void start(int durationSeconds, long now) {
        seconds = durationSeconds;
        samples = new long[durationSeconds * 1000];
        count = 0;
        startNanos = now;
        lastNanos = now;
    }

    public void cancel() {
        samples = null;
    }

    public double progress(long now) {
        return running() ? Math.min(1, (now - startNanos) / (seconds * 1e9)) : 0;
    }

    /** Records a frame; returns the summary once the run is complete. */
    public FrameStats.Summary frame(long now) {
        if (!running()) {
            return null;
        }
        long delta = now - lastNanos;
        lastNanos = now;
        if (delta > 0 && count < samples.length) {
            samples[count++] = delta;
        }
        if (now - startNanos < seconds * 1_000_000_000L) {
            return null;
        }
        FrameStats.Summary s = FrameStats.summarize(java.util.Arrays.copyOf(samples, count));
        samples = null;
        return s;
    }

    public static Result record(ConfigManager config, FrameStats.Summary s, int seconds, int renderDistance,
                                String profile) {
        Result r = new Result(LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM-dd HH:mm")), seconds,
                s.averageFps(), s.onePercentLow(), s.pointOnePercentLow(), s.worstFrameMs(), renderDistance, profile);
        List<Result> history = new ArrayList<>(history(config));
        history.add(0, r);
        JsonArray array = new JsonArray();
        history.stream().limit(HISTORY).forEach(h -> array.add(ConfigManager.GSON.toJsonTree(h)));
        JsonObject root = new JsonObject();
        root.add("results", array);
        config.write(config.versionFile("benchmarks.json"), root);
        return r;
    }

    public static List<Result> history(ConfigManager config) {
        List<Result> out = new ArrayList<>();
        JsonObject root = config.read(config.versionFile("benchmarks.json"));
        if (root.has("results") && root.get("results").isJsonArray()) {
            for (JsonElement e : root.getAsJsonArray("results")) {
                try {
                    Result r = ConfigManager.GSON.fromJson(e, Result.class);
                    if (r != null && r.time() != null) {
                        out.add(r);
                    }
                } catch (RuntimeException ignored) {
                    // Skip entries that do not parse.
                }
            }
        }
        return out;
    }
}
