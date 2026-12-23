package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import com.jigneshgaming.frax.mc.McCanvas;
import com.jigneshgaming.frax.mc.PingText;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {
    @Inject(method = "extractPingIcon", at = @At("HEAD"), cancellable = true, require = 0)
    private void frax$numericPing(GuiGraphicsExtractor graphics, int width, int x, int y, PlayerInfo info,
            CallbackInfo ci) {
        if (Hooks.numericPing()) {
            PingText.draw(new McCanvas(graphics), x + width - 1, y, info.getLatency());
            ci.cancel();
        }
    }
}
