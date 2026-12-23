package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureAtlas.class)
public abstract class TextureAtlasMixin {
    @Inject(method = "cycleAnimationFrames", at = @At("HEAD"), cancellable = true, require = 0)
    private void frax$skipAnimation(CallbackInfo ci) {
        if (Hooks.skipTextureAnimation()) {
            ci.cancel();
        }
    }
}
