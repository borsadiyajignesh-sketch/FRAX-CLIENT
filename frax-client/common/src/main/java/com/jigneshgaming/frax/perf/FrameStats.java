package com.jigneshgaming.frax.perf;

import java.util.Arrays;

/** Ring buffer of frame times with averages and low-percentile figures. */
public final class FrameStats {
    private static final int CAPACITY = 2400;
    private static final long PAUSE_NANOS = 2_000_000_000L;
    private final long[] frames = new long[CAPACITY];
    private int count;
    private int head;
    private long last = -1;

    public record Summary(int samples, double averageFps, double onePercentLow, double pointOnePercentLow,
                          double worstFrameMs, int stutters) {
        public static final Summary EMPTY = new Summary(0, 0, 0, 0, 0, 0);
    }

    /** Call once per rendered frame with System.nanoTime(). */
    public void frame(long now) {
        if (last > 0) {
            long delta = now - last;
            // Loading screens and pauses would swamp the statistics.
            if (delta > 0 && delta < PAUSE_NANOS) {
                add(delta);
            }
        }
        last = now;
    }

    public void add(long frameNanos) {
        frames[head] = frameNanos;
        head = (head + 1) % CAPACITY;
        count = Math.min(count + 1, CAPACITY);
    }

    public void clear() {
        count = 0;
        head = 0;
        last = -1;
    }

    /** The newest {@code max} frame times, oldest first. */
    public long[] recent(int max) {
        int n = Math.min(max, count);
        long[] out = new long[n];
        for (int i = 0; i < n; i++) {
            out[i] = frames[Math.floorMod(head - n + i, CAPACITY)];
        }
        return out;
    }

    public Summary summary() {
        return summarize(recent(CAPACITY));
    }

    /** Statistics over roughly the last {@code seconds} of rendering. */
    public Summary window(double seconds) {
        long budget = (long) (seconds * 1e9);
        long used = 0;
        int n = 0;
        while (n < count && used < budget) {
            used += frames[Math.floorMod(head - 1 - n, CAPACITY)];
            n++;
        }
        return summarize(recent(n));
    }

    public static Summary summarize(long[] times) {
        if (times.length == 0) {
            return Summary.EMPTY;
        }
        long[] sorted = times.clone();
        Arrays.sort(sorted);
        long total = 0;
        for (long t : sorted) {
            total += t;
        }
        double average = sorted.length / (total / 1e9);
        long median = sorted[sorted.length / 2];
        int stutters = 0;
        for (long t : times) {
            if (t > median * 2.5 && t > 25_000_000L) {
                stutters++;
            }
        }
        return new Summary(times.length, average, lowFps(sorted, 0.01), lowFps(sorted, 0.001),
                sorted[sorted.length - 1] / 1e6, stutters);
    }

    /** Frame rate over the slowest {@code fraction} of frames. */
    private static double lowFps(long[] sortedAscending, double fraction) {
        int n = Math.max(1, (int) Math.ceil(sortedAscending.length * fraction));
        long total = 0;
        for (int i = sortedAscending.length - n; i < sortedAscending.length; i++) {
            total += sortedAscending[i];
        }
        return n / (total / 1e9);
    }
}
