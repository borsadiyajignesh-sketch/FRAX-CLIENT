package com.jigneshgaming.frax.mc;

import com.mojang.blaze3d.platform.NativeImage;

public final class Pixels {
    private Pixels() {
    }

    public static void set(NativeImage image, int x, int y, int argb) {
        image.setPixel(x, y, argb);
    }
}
