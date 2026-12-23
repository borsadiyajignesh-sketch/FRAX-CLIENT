package com.jigneshgaming.frax.mc;

import com.mojang.blaze3d.platform.NativeImage;

/** A texture FRAX created, keeping its pixels so it can be updated in place. */
public interface Texture {
    NativeImage image();

    /** Sends changed pixels to the GPU. */
    void upload();

    void close();
}
