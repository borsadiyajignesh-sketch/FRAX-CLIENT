package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    /** Only the terrain fog; the sky keeps its horizon gradient. */
    @Inject(method = "setupFog", at = @At("RETURN"), require = 0)
    private static void frax$noFog(Camera camera, FogRenderer.FogMode mode, float distance, boolean thick,
            float partialTick, CallbackInfo ci) {
        if (mode == FogRenderer.FogMode.FOG_TERRAIN && Hooks.noFog()) {
            RenderSystem.setShaderFogStart(1.0E8F);
            RenderSystem.setShaderFogEnd(2.0E8F);
        }
    }
}
