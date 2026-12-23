package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import com.jigneshgaming.frax.gui.LoadingBrand;
import com.jigneshgaming.frax.mc.McCanvas;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {
    @Shadow
    private long fadeOutStart;

    @Inject(method = "extractRenderState", at = @At("RETURN"), require = 0)
    private void frax$brand(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
        // Not over the fade into the title screen.
        if (fadeOutStart == -1 && Hooks.customLoadingScreen()) {
            LoadingBrand.draw(new McCanvas(graphics));
        }
    }
}
