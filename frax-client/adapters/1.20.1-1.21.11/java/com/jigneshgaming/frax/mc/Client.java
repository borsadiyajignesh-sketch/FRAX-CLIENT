package com.jigneshgaming.frax.mc;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.material.FogType;

/** Client internals that 26.x reorganised. */
public final class Client {
    private Client() {
    }

    private static Minecraft mc() {
        return Minecraft.getInstance();
    }

    public static Screen screen() {
        return mc().screen;
    }

    public static void setScreen(Screen screen) {
        mc().setScreen(screen);
    }

    /** The resource loading overlay (or another overlay) is showing. */
    public static boolean overlayOpen() {
        return mc().getOverlay() != null;
    }

    public static boolean hudHidden() {
        return mc().options.hideGui;
    }

    public static void setHudHidden(boolean hidden) {
        mc().options.hideGui = hidden;
    }

    public static void message(Component message) {
        mc().gui.getChat().addMessage(message);
    }

    public static RenderTarget renderTarget() {
        return mc().getMainRenderTarget();
    }

    public static Camera camera() {
        return mc().gameRenderer.getMainCamera();
    }

    public static FogType fluidInCamera() {
        return camera().getFluidInCamera();
    }

    public static long dayTime(ClientLevel level) {
        return level.getDayTime();
    }

    public static void rebuildChunks() {
        if (mc().level != null) {
            mc().levelRenderer.allChanged();
        }
    }

    public static void resizeGui() {
        mc().resizeDisplay();
    }

    public static void playClickSound() {
        mc().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    /** Whether the block below is one a zombie could stand on to spawn. */
    public static boolean canSpawnZombieOn(ClientLevel level, BlockPos pos) {
        return level.getBlockState(pos).isValidSpawn(level, pos, EntityType.ZOMBIE);
    }
}
