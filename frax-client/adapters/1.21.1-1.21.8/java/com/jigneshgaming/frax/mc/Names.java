package com.jigneshgaming.frax.mc;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;

/** Names that differ between Minecraft versions. */
public final class Names {
    private Names() {
    }

    public static ResourceLocation texture(String id) {
        return ResourceLocation.parse(id);
    }

    public static String id(ResourceKey<?> key) {
        return key.location().toString();
    }

    public static Vec3 cameraPosition(Camera camera) {
        return camera.getPosition();
    }

    public static float cameraYaw(Camera camera) {
        return camera.getYRot();
    }

    public static float cameraPitch(Camera camera) {
        return camera.getXRot();
    }

    public static OptionInstance<?> graphics(Options options) {
        return options.graphicsMode();
    }

    public static boolean debugOpen(Minecraft mc) {
        return mc.getDebugOverlay().showDebugScreen();
    }

    public static void setChunkBorders(Minecraft mc, boolean shown) {
        // Vanilla only offers a toggle, which returns the new state.
        if (mc.debugRenderer.switchRenderChunkborder() != shown) {
            mc.debugRenderer.switchRenderChunkborder();
        }
    }
}
