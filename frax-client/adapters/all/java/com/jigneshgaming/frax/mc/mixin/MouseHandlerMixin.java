package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    /** The scroll wheel adjusts the zoom instead of the hotbar while zooming. */
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void frax$zoomScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (vertical != 0 && Hooks.cancelScroll(vertical)) {
            ci.cancel();
        }
    }

    @WrapOperation(method = "turnPlayer",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void frax$turn(LocalPlayer player, double yaw, double pitch, Operation<Void> original) {
        if (Hooks.freelookActive()) {
            Hooks.freelookTurn(yaw, pitch);
            return;
        }
        double sensitivity = Hooks.mouseSensitivity();
        original.call(player, yaw * sensitivity, pitch * sensitivity);
    }
}
