package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.mc.mixin.OverlayTextureAccessor;
import com.jigneshgaming.frax.modules.PvpModules;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * The hurt colour lives in the top half of vanilla's 16x16 entity overlay texture.
 * Vanilla closes that texture for writing once it is filled and keeps only a view,
 * so a new texture is built and its view swapped in.
 */
public final class Overlay {
    private Overlay() {
    }

    public static void setHurtTint(Integer argb) {
        int texel = PvpModules.HitColor.overlayTexel(argb);
        OverlayTexture overlay = Minecraft.getInstance().gameRenderer.overlayTexture();
        GpuTextureView old = overlay.getTextureView();
        GpuDevice device = RenderSystem.getDevice();
        try (NativeImage image = new NativeImage(16, 16, false);
                GpuTexture texture = device.createTexture(() -> "FRAX entity overlay", old.texture().usage(),
                        old.texture().getFormat(), 16, 16, 1, 1)) {
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    // The bottom half is vanilla's white flash, unchanged.
                    int white = ((int) ((1.0F - x / 15.0F * 0.75F) * 255.0F) << 24) | 0xFFFFFF;
                    Pixels.set(image, x, y, y < 8 ? texel : white);
                }
            }
            GpuTextureView view = device.createTextureView(texture);
            image.writeToGpuTexture(device.createCommandEncoder(), texture);
            ((OverlayTextureAccessor) overlay).frax$setTextureView(view);
            old.close();
        }
    }
}
