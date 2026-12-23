package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    @Inject(method = "submitFire", at = @At("HEAD"), require = 0)
    private static void frax$lowerFire(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.pushPose();
        pose.translate(0, -Hooks.lowFireOffset(), 0);
    }

    @Inject(method = "submitFire", at = @At("RETURN"), require = 0)
    private static void frax$restoreFire(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.popPose();
    }
}
