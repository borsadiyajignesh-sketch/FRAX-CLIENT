package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import com.jigneshgaming.frax.mc.Sdl;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"))
    private void frax$key(long window, int action, KeyEvent event, CallbackInfo ci) {
        // SDL: release 0, press 1, repeat -1. FRAX expects GLFW's 0, 1, 2.
        int glfwAction = action == 0 ? 0 : action < 0 || event.repeat() ? 2 : 1;
        Hooks.onKey(Sdl.glfwKey(event.key()), glfwAction, Sdl.glfwModifiers(event.modifiers()));
    }
}
