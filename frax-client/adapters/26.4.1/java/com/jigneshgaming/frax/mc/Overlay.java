package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.modules.PvpModules;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;

/** The hurt colour lives in the top half of vanilla's 16x16 entity overlay texture. */
public final class Overlay {
    private Overlay() {
    }

    public static void setHurtTint(Integer argb) {
        int texel = PvpModules.HitColor.overlayTexel(argb);
        try (NativeImage image = new NativeImage(16, 16, false)) {
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    // The bottom half is vanilla's white flash, unchanged.
                    int white = ((int) ((1.0F - x / 15.0F * 0.75F) * 255.0F) << 24) | 0xFFFFFF;
                    Pixels.set(image, x, y, y < 8 ? texel : white);
                }
            }
            image.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(),
                    Minecraft.getInstance().gameRenderer.overlayTexture().getTextureView().texture());
        }
    }
}
