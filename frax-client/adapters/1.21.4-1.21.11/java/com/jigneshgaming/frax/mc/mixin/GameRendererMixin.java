package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @ModifyReturnValue(method = "getFov", at = @At("RETURN"))
    private float frax$fov(float fov, @Local(argsOnly = true) boolean useFovSetting) {
        // The held item is drawn with useFovSetting false and keeps its normal size.
        return useFovSetting ? (float) Hooks.modifyFov(fov) : fov;
    }
}
