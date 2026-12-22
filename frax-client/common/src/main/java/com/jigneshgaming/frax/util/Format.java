package com.jigneshgaming.frax.util;

import java.util.Locale;

public final class Format {
    private Format() {
    }

    /** "minecraft:golden_apple" to "Golden Apple". */
    public static String title(String id) {
        String s = id.substring(id.indexOf(':') + 1);
        s = s.substring(s.lastIndexOf('/') + 1).replace('_', ' ');
        StringBuilder out = new StringBuilder();
        for (String word : s.split(" ")) {
            if (word.isEmpty()) {
                continue;
            }
            if (out.length() > 0) {
                out.append(' ');
            }
            out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1).toLowerCase(Locale.ROOT));
        }
        return out.toString();
    }

    /** Compass direction for a Minecraft yaw (0 = south, +90 = west). */
    public static String facing(float yaw) {
        float y = ((yaw % 360) + 360) % 360;
        String[] names = {"South (+Z)", "South-West", "West (-X)", "North-West",
                "North (-Z)", "North-East", "East (+X)", "South-East"};
        return names[Math.round(y / 45f) % 8];
    }

    public static long day(long dayTime) {
        return Math.floorDiv(dayTime, 24000L);
    }

    /** Minecraft clock: tick 0 is 06:00. */
    public static String clock(long dayTime) {
        long t = Math.floorMod(dayTime + 6000, 24000L);
        long hour = t / 1000;
        long minute = (t % 1000) * 60 / 1000;
        return String.format(Locale.ROOT, "%02d:%02d", hour, minute);
    }

    public static String stopwatch(long millis) {
        long minutes = millis / 60000;
        long seconds = (millis / 1000) % 60;
        long tenths = (millis / 100) % 10;
        return String.format(Locale.ROOT, "%02d:%02d.%d", minutes, seconds, tenths);
    }

    public static String duration(long seconds) {
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        return h > 0 ? String.format(Locale.ROOT, "%dh %02dm", h, m) : String.format(Locale.ROOT, "%dm %02ds", m, s);
    }

    public static String effectTime(int ticks) {
        if (ticks < 0 || ticks > 20 * 60 * 60) {
            return "**:**";
        }
        int s = ticks / 20;
        return String.format(Locale.ROOT, "%d:%02d", s / 60, s % 60);
    }

    public static String roman(int amplifier) {
        String[] numerals = {"", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return amplifier >= 0 && amplifier < numerals.length ? numerals[amplifier] : String.valueOf(amplifier + 1);
    }
}
