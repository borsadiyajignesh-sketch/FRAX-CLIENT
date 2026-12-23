package com.jigneshgaming.frax.mc;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;

final class Textures {
    private Textures() {
    }

    static Texture create(String id, NativeImage image) {
        DynamicTexture texture = new DynamicTexture(() -> id, image);
        Minecraft.getInstance().getTextureManager().register(Names.texture(id), texture);
        return new Texture() {
            @Override
            public NativeImage image() {
                return texture.getPixels();
            }

            @Override
            public void upload() {
                texture.upload();
            }

            @Override
            public void close() {
                Minecraft.getInstance().getTextureManager().release(Names.texture(id));
            }
        };
    }

    static String gpuRenderer() {
        return RenderSystem.getDevice().getRenderer();
    }

    static String gpuVendor() {
        return RenderSystem.getDevice().getVendor();
    }
}
