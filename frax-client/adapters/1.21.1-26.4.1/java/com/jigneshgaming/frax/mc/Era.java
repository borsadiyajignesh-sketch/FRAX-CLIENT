package com.jigneshgaming.frax.mc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

/** APIs Mojang changed after 1.20.1. */
public final class Era {
    private Era() {
    }

    public static boolean debugOpen(Minecraft mc) {
        return mc.getDebugOverlay().showDebugScreen();
    }

    public static MobEffect effect(MobEffectInstance instance) {
        return instance.getEffect().value();
    }

    public static Screen options(Screen back) {
        return new OptionsScreen(back, Minecraft.getInstance().options);
    }

    public static Screen videoSettings(Screen back) {
        Minecraft mc = Minecraft.getInstance();
        return new VideoSettingsScreen(back, mc, mc.options);
    }

    public static Screen controls(Screen back) {
        return new ControlsScreen(back, Minecraft.getInstance().options);
    }
}
