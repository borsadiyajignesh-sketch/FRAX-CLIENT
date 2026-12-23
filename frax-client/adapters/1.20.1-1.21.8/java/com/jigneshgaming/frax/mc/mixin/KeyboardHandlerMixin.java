package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"))
    private void frax$key(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        Hooks.onKey(key, action, modifiers);
    }
}
