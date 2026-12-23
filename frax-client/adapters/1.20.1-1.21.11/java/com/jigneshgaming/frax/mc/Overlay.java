package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.mc.mixin.OverlayTextureAccessor;
import com.jigneshgaming.frax.modules.PvpModules;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;

/** The hurt colour lives in the top half of vanilla's 16x16 entity overlay texture. */
public final class Overlay {
    private Overlay() {
    }

    public static void setHurtTint(Integer argb) {
        DynamicTexture texture = ((OverlayTextureAccessor) Minecraft.getInstance().gameRenderer.overlayTexture())
                .frax$texture();
        NativeImage image = texture.getPixels();
        if (image == null) {
            return;
        }
        int texel = PvpModules.HitColor.overlayTexel(argb);
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 16; x++) {
                Pixels.set(image, x, y, texel);
            }
        }
        texture.upload();
    }
}
