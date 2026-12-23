package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    /** Only the terrain fog; the sky keeps its horizon gradient. */
    @ModifyReturnValue(method = "setupFog", at = @At("RETURN"), require = 0)
    private static FogParameters frax$noFog(FogParameters original,
            @Local(argsOnly = true) FogRenderer.FogMode mode) {
        return mode == FogRenderer.FogMode.FOG_TERRAIN && Hooks.noFog() ? FogParameters.NO_FOG : original;
    }
}
