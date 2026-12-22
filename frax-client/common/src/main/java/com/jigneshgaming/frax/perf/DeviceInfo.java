package com.jigneshgaming.frax.perf;

import com.jigneshgaming.frax.platform.Platform;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public record DeviceInfo(int cores, long totalRamMb, long maxHeapMb, String os, String arch,
                         boolean android, boolean pojavLauncher, String gpu, String gpuVendor) {

    public static DeviceInfo detect(Platform platform) {
        Runtime rt = Runtime.getRuntime();
        Map<String, String> env = System.getenv();
        boolean android = env.containsKey("ANDROID_ROOT") || Files.exists(Path.of("/system/build.prop"));
        boolean pojav = env.keySet().stream().anyMatch(k -> k.startsWith("POJAV_"));
        return new DeviceInfo(rt.availableProcessors(), readTotalRamMb(), rt.maxMemory() / (1024 * 1024),
                System.getProperty("os.name", "?"), System.getProperty("os.arch", "?"),
                android, pojav, platform.gpuRenderer(), platform.gpuVendor());
    }

    /** Physical memory in MiB, or -1 when it cannot be determined. */
    private static long readTotalRamMb() {
        Path meminfo = Path.of("/proc/meminfo");
        if (Files.isReadable(meminfo)) {
            try {
                for (String line : Files.readAllLines(meminfo)) {
                    if (line.startsWith("MemTotal:")) {
                        return Long.parseLong(line.replaceAll("[^0-9]", "")) / 1024;
                    }
                }
            } catch (IOException | NumberFormatException ignored) {
                // Fall through to the management API.
            }
        }
        try {
            Class<?> factory = Class.forName("java.lang.management.ManagementFactory");
            Object bean = factory.getMethod("getOperatingSystemMXBean").invoke(null);
            Class<?> type = Class.forName("com.sun.management.OperatingSystemMXBean");
            Object bytes = type.getMethod("getTotalMemorySize").invoke(bean);
            return ((Number) bytes).longValue() / (1024 * 1024);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            return -1;
        }
    }

    public String summary() {
        return (android ? "Android" : os) + " " + arch + " | " + cores + " cores | RAM "
                + (totalRamMb < 0 ? "unknown" : String.format(java.util.Locale.ROOT, "%.1f GB", totalRamMb / 1024.0))
                + " | heap " + maxHeapMb + " MB | GPU " + (gpu.isEmpty() ? "unknown" : gpu)
                + (pojavLauncher ? " | PojavLauncher" : "");
    }
}
