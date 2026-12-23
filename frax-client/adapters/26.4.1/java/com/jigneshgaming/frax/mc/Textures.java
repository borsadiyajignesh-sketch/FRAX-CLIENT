package com.jigneshgaming.frax.mc;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;

final class Textures {
    private Textures() {
    }

    static Texture create(String id, NativeImage image) {
        TextureResources resources = TextureResources.from2dImage(() -> id, image);
        Minecraft.getInstance().getTextureManager()
                .registerProvider(Names.texture(id), new ExternalTextureProvider(resources));
        return new Texture() {
            @Override
            public NativeImage image() {
                return image;
            }

            @Override
            public void upload() {
                image.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), resources.texture());
            }

            @Override
            public void close() {
                Minecraft.getInstance().getTextureManager().release(Names.texture(id));
                image.close();
            }
        };
    }

    static String gpuRenderer() {
        return RenderSystem.getDevice().getDeviceInfo().name();
    }

    static String gpuVendor() {
        return RenderSystem.getDevice().getDeviceInfo().vendorName();
    }
}
