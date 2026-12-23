package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.platform.Canvas;

/** Scales and shifts a vanilla HUD part around the screen edge it is attached to. */
public final class Anchored {
    private Anchored() {
    }

    /** Returns whether a transform was pushed, which the caller then has to pop. */
    public static boolean push(Canvas c, int anchorX, int anchorY, float scale, int offsetY) {
        if (scale == 1 && offsetY == 0) {
            return false;
        }
        c.push();
        c.translate(anchorX, anchorY + offsetY);
        c.scale(scale);
        c.translate(-anchorX, -anchorY);
        return true;
    }
}
