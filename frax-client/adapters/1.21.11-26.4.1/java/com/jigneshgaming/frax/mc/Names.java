package com.jigneshgaming.frax.mc;

import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.resources.Identifier;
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

    public static Identifier texture(String id) {
        return Identifier.parse(id);
    }

    public static String id(ResourceKey<?> key) {
        return key.identifier().toString();
    }

    public static Vec3 cameraPosition(Camera camera) {
        return camera.position();
    }

    public static float cameraYaw(Camera camera) {
        return camera.yRot();
    }

    public static float cameraPitch(Camera camera) {
        return camera.xRot();
    }

    public static OptionInstance<?> graphics(Options options) {
        return options.graphicsPreset();
    }

    /** F3 text only: {@code showDebugScreen()} is also true while chunk borders are on. */
    public static boolean debugOpen(Minecraft mc) {
        return mc.debugEntries.isOverlayVisible();
    }

    public static void setChunkBorders(Minecraft mc, boolean shown) {
        mc.debugEntries.setStatus(DebugScreenEntries.CHUNK_BORDERS,
                shown ? DebugScreenEntryStatus.ALWAYS_ON : DebugScreenEntryStatus.NEVER);
    }
}
