package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WeatherEffectRenderer.class)
public abstract class WeatherEffectRendererMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private void frax$hideRain(CallbackInfo ci) {
        if (Hooks.hideWeather()) {
            ci.cancel();
        }
    }
}
