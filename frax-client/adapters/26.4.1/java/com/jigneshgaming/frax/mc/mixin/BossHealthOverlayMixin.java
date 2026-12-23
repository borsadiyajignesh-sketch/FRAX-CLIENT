package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import com.jigneshgaming.frax.mc.Anchored;
import com.jigneshgaming.frax.mc.McCanvas;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BossHealthOverlay.class)
public abstract class BossHealthOverlayMixin {
    @WrapMethod(method = "extractRenderState", require = 0)
    private void frax$bossBar(GuiGraphicsExtractor graphics, Operation<Void> original) {
        if (Hooks.hideBossBar()) {
            return;
        }
        McCanvas canvas = new McCanvas(graphics);
        boolean moved = Anchored.push(canvas, canvas.width() / 2, 0, Hooks.bossBarScale(), Hooks.bossBarOffset());
        try {
            original.call(graphics);
        } finally {
            if (moved) {
                canvas.pop();
            }
        }
    }
}
