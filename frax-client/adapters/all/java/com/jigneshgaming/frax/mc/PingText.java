package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.platform.Canvas;

/** The ping number that replaces the signal bars in the player list. */
public final class PingText {
    private PingText() {
    }

    public static void draw(Canvas c, int right, int y, int latency) {
        String text = latency < 0 ? "?" : String.valueOf(latency);
        int color = latency < 0 ? 0xFFAAAAAA : latency < 100 ? 0xFF55FF55 : latency < 200 ? 0xFFFFFF55
                : latency < 400 ? 0xFFFFAA00 : 0xFFFF5555;
        int width = c.textWidth(text);
        // Vanilla only leaves room for its icon, so wide numbers are shrunk.
        float scale = width > 13 ? 13f / width : 1;
        c.push();
        c.translate(right - width * scale, y + 4 * (1 - scale));
        c.scale(scale);
        c.text(text, 0, 0, color, true);
        c.pop();
    }
}
