package com.jigneshgaming.frax.perf;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Picks a performance profile and render distance from the detected hardware. */
public final class AutoConfig {
    private AutoConfig() {
    }

    public record Recommendation(String profileId, int renderDistance, List<String> reasons) {
    }

    private static final List<String> ORDER = List.of("potato", "ultra_low", "performance", "balanced", "quality");

    private static final String[] WEAK_GPUS = {
            "mali-4", "mali-t", "mali-g31", "mali-g51", "mali-g52", "adreno (tm) 3", "adreno (tm) 4",
            "adreno (tm) 50", "powervr", "llvmpipe", "swiftshader", "gl4es", "videocore", "hd graphics 2",
            "hd graphics 3", "hd graphics 4", "gma ",
    };

    private static final String[] STRONG_GPUS = {
            "rtx", "gtx 16", "gtx 107", "gtx 108", "radeon rx 5", "radeon rx 6", "radeon rx 7", "radeon rx 9",
            "arc a7", "arc b5", "apple m1", "apple m2", "apple m3", "apple m4", "apple m5",
    };

    public static Recommendation recommend(DeviceInfo d) {
        List<String> reasons = new ArrayList<>();
        long ram = d.totalRamMb() > 0 ? d.totalRamMb() : d.maxHeapMb() * 2;
        int level;
        // Reported totals are below the marketed size, e.g. 2 GB devices report ~1.8 GB.
        if (ram <= 2600) {
            level = 0;
            reasons.add("About 2 GB of RAM or less: use minimum settings.");
        } else if (ram <= 3600) {
            level = 1;
            reasons.add("About 3 GB of RAM: very low settings leave memory for the game.");
        } else if (ram <= 6500) {
            level = 2;
            reasons.add("4-6 GB of RAM: favour frame rate over visuals.");
        } else {
            level = 3;
            reasons.add("More than 6 GB of RAM: balanced settings are safe.");
        }
        if (d.cores() <= 4 && level > 1) {
            level--;
            reasons.add("Only " + d.cores() + " CPU cores: chunk building will be slower.");
        }
        String gpu = d.gpu().toLowerCase(Locale.ROOT);
        if (contains(gpu, WEAK_GPUS)) {
            level = Math.min(level, d.android() ? 1 : 2);
            reasons.add("Entry-level or software GPU detected (" + d.gpu() + ").");
        } else if (contains(gpu, STRONG_GPUS) && ram > 7000) {
            level = 4;
            reasons.add("Fast GPU detected: quality settings are fine.");
        }
        if (d.android()) {
            level = Math.min(level, 2);
            reasons.add("Android device: heat and battery favour performance settings.");
        }
        if (d.maxHeapMb() < 1100) {
            level = Math.min(level, 1);
            reasons.add("Java heap is only " + d.maxHeapMb() + " MB; allocate 1.5-2 GB if the device allows.");
        }
        String profile = ORDER.get(level);
        int distance = new int[]{2, 4, 8, 10, 16}[level];
        return new Recommendation(profile, distance, reasons);
    }

    private static boolean contains(String haystack, String[] needles) {
        for (String n : needles) {
            if (haystack.contains(n)) {
                return true;
            }
        }
        return false;
    }

    /** Render distance advice from measured performance. */
    public static Recommendation adviseRenderDistance(DeviceInfo d, FrameStats.Summary stats, int current,
                                                      int targetFps) {
        List<String> reasons = new ArrayList<>();
        Recommendation base = recommend(d);
        int cap = Math.max(base.renderDistance() + 4, 8);
        if (d.totalRamMb() > 0 && d.totalRamMb() <= 4500) {
            cap = Math.min(cap, 8);
        }
        int advised = current;
        if (stats.samples() < 100) {
            advised = base.renderDistance();
            reasons.add("Not enough frame data yet; based on hardware only.");
        } else if (stats.averageFps() < targetFps * 0.6) {
            advised = current - 4;
            reasons.add(String.format(Locale.ROOT, "Average %.0f FPS is far below %d.", stats.averageFps(), targetFps));
        } else if (stats.averageFps() < targetFps * 0.9) {
            advised = current - 2;
            reasons.add(String.format(Locale.ROOT, "Average %.0f FPS is below %d.", stats.averageFps(), targetFps));
        } else if (stats.onePercentLow() > targetFps * 1.2) {
            advised = current + 2;
            reasons.add("Plenty of headroom even in the slowest frames.");
        } else {
            reasons.add("The current distance suits this target.");
        }
        advised = Math.max(2, Math.min(cap, advised));
        if (advised < current && cap < current) {
            reasons.add("This device should not go above " + cap + " chunks.");
        }
        return new Recommendation(base.profileId(), advised, reasons);
    }
}
