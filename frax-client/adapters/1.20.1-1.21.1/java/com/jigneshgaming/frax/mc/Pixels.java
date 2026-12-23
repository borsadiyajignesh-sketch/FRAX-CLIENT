package com.jigneshgaming.frax.mc;

import com.mojang.blaze3d.platform.NativeImage;

public final class Pixels {
    private Pixels() {
    }

    public static void set(NativeImage image, int x, int y, int argb) {
        // These versions take ABGR, the byte order of the image in memory.
        int abgr = (argb & 0xFF00FF00) | ((argb >> 16) & 0xFF) | ((argb & 0xFF) << 16);
        image.setPixelRGBA(x, y, abgr);
    }
}
