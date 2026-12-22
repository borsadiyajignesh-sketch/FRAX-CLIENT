package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.platform.Canvas;
import java.util.ArrayList;
import java.util.List;

public final class Draw {
    private Draw() {
    }

    public static void border(Canvas c, int x, int y, int w, int h, int color) {
        c.fill(x, y, x + w, y + 1, color);
        c.fill(x, y + h - 1, x + w, y + h, color);
        c.fill(x, y + 1, x + 1, y + h - 1, color);
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    /** Filled rectangle with 1px rounded corners and an outline. */
    public static void panel(Canvas c, int x, int y, int w, int h, int fill, int outline) {
        c.fill(x + 1, y, x + w - 1, y + h, fill);
        c.fill(x, y + 1, x + 1, y + h - 1, fill);
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, fill);
        if (outline != 0) {
            c.fill(x + 1, y, x + w - 1, y + 1, outline);
            c.fill(x + 1, y + h - 1, x + w - 1, y + h, outline);
            c.fill(x, y + 1, x + 1, y + h - 1, outline);
            c.fill(x + w - 1, y + 1, x + w, y + h - 1, outline);
        }
    }

    public static void centered(Canvas c, String s, int cx, int y, int color) {
        c.text(s, cx - c.textWidth(s) / 2, y, color, false);
    }

    public static void right(Canvas c, String s, int right, int y, int color) {
        c.text(s, right - c.textWidth(s), y, color, false);
    }

    public static void scaledText(Canvas c, String s, int x, int y, float scale, int color) {
        c.push();
        c.translate(x, y);
        c.scale(scale);
        c.text(s, 0, 0, color, false);
        c.pop();
    }

    public static String ellipsize(Canvas c, String s, int width) {
        if (c.textWidth(s) <= width) {
            return s;
        }
        String dots = "...";
        int end = s.length();
        while (end > 0 && c.textWidth(s.substring(0, end) + dots) > width) {
            end--;
        }
        return s.substring(0, end) + dots;
    }

    /** Word wraps to a pixel width, honouring explicit newlines. */
    public static List<String> wrap(Canvas c, String text, int width) {
        List<String> out = new ArrayList<>();
        for (String paragraph : text.split("\n", -1)) {
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split(" ", -1)) {
                String candidate = line.length() == 0 ? word : line + " " + word;
                if (c.textWidth(candidate) <= width) {
                    line.setLength(0);
                    line.append(candidate);
                    continue;
                }
                if (line.length() > 0) {
                    out.add(line.toString());
                    line.setLength(0);
                }
                while (c.textWidth(word) > width && word.length() > 1) {
                    int cut = word.length() - 1;
                    while (cut > 1 && c.textWidth(word.substring(0, cut)) > width) {
                        cut--;
                    }
                    out.add(word.substring(0, cut));
                    word = word.substring(cut);
                }
                line.append(word);
            }
            out.add(line.toString());
        }
        return out;
    }

    public static int withAlpha(int argb, float alpha) {
        int a = Math.round(Math.max(0f, Math.min(1f, alpha)) * 255f);
        return (argb & 0x00FFFFFF) | (a << 24);
    }

    public static int lerp(int from, int to, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int a = Math.round(((from >>> 24) & 0xFF) + (((to >>> 24) & 0xFF) - ((from >>> 24) & 0xFF)) * t);
        int r = Math.round(((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
        int g = Math.round(((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
        int b = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
