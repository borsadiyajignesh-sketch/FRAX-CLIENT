package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.Hooks;
import com.jigneshgaming.frax.mc.Anchored;
import com.jigneshgaming.frax.mc.McCanvas;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void frax$hud(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
        FraxClient frax = FraxClient.get();
        if (frax != null) {
            frax.renderHud(new McCanvas(graphics));
        }
    }

    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    private void frax$crosshair(CallbackInfo ci) {
        if (Hooks.replaceCrosshair()) {
            ci.cancel();
        }
    }

    @WrapMethod(method = "extractScoreboardSidebar", require = 0)
    private void frax$scoreboard(GuiGraphicsExtractor graphics, Operation<Void> original) {
        if (Hooks.hideScoreboard()) {
            return;
        }
        McCanvas canvas = new McCanvas(graphics);
        boolean moved = Anchored.push(canvas, canvas.width(), canvas.height() / 2, Hooks.scoreboardScale(),
                Hooks.scoreboardOffset());
        try {
            original.call(graphics);
        } finally {
            if (moved) {
                canvas.pop();
            }
        }
    }
}
