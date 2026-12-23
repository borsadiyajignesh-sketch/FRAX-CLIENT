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
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.material.FogType;

/** Client internals that 26.x reorganised. */
public final class Client {
    private Client() {
    }

    private static Minecraft mc() {
        return Minecraft.getInstance();
    }

    public static Screen screen() {
        return mc().gui.screen();
    }

    public static void setScreen(Screen screen) {
        mc().gui.setScreen(screen);
    }

    /** The resource loading overlay (or another overlay) is showing. */
    public static boolean overlayOpen() {
        return mc().gui.overlay() != null;
    }

    public static boolean hudHidden() {
        return mc().gui.hud.isHidden();
    }

    public static void setHudHidden(boolean hidden) {
        if (mc().gui.hud.isHidden() != hidden) {
            mc().gui.hud.toggle();
        }
    }

    public static void message(Component message) {
        mc().gui.hud.getChat().addClientSystemMessage(message);
    }

    public static RenderTarget renderTarget() {
        return mc().gameRenderer.mainRenderTarget();
    }

    public static Camera camera() {
        return mc().gameRenderer.mainCamera();
    }

    public static FogType fluidInCamera() {
        return camera().getFogType();
    }

    public static long dayTime(ClientLevel level) {
        return level.getDefaultClockTime();
    }

    public static void rebuildChunks() {
        Minecraft mc = mc();
        if (mc.level != null) {
            mc.levelRenderer.invalidateCompiledGeometry(mc.level, mc.options, camera(), mc.getBlockColors());
        }
    }

    public static void resizeGui() {
        mc().resizeGui();
    }

    public static void playClickSound() {
        mc().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
    }

    /** Whether the block below is one a zombie could stand on to spawn. */
    public static boolean canSpawnZombieOn(ClientLevel level, BlockPos pos) {
        return level.getBlockState(pos).isValidSpawn(level, pos, EntityTypes.ZOMBIE);
    }
}
