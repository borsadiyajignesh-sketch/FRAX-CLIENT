package com.jigneshgaming.frax.mc;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.HashMap;
import java.util.Map;

/** The textures FRAX has registered, by id (for example {@code frax:minimap}). */
public final class TextureStore {
    private static final Map<String, Texture> TEXTURES = new HashMap<>();

    private TextureStore() {
    }

    public static Texture get(String id) {
        return TEXTURES.get(id);
    }

    /** Registers a new texture, which then owns {@code image}. */
    public static void add(String id, NativeImage image) {
        release(id);
        TEXTURES.put(id, Textures.create(id, image));
    }

    public static void release(String id) {
        Texture texture = TEXTURES.remove(id);
        if (texture != null) {
            texture.close();
        }
    }
}
