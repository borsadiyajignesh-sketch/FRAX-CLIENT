package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    private static final String UPDATE = "updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V";

    /*
     * The first four floats are where the fog around the player starts and ends;
     * the sky and cloud distances after them are left alone.
     */
    @ModifyVariable(method = UPDATE, at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private float frax$environmentStart(float value) {
        return Hooks.noFog() ? 1.0E8F : value;
    }

    @ModifyVariable(method = UPDATE, at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private float frax$environmentEnd(float value) {
        return Hooks.noFog() ? 2.0E8F : value;
    }

    @ModifyVariable(method = UPDATE, at = @At("HEAD"), argsOnly = true, ordinal = 2, require = 0)
    private float frax$distanceStart(float value) {
        return Hooks.noFog() ? 1.0E8F : value;
    }

    @ModifyVariable(method = UPDATE, at = @At("HEAD"), argsOnly = true, ordinal = 3, require = 0)
    private float frax$distanceEnd(float value) {
        return Hooks.noFog() ? 2.0E8F : value;
    }
}
