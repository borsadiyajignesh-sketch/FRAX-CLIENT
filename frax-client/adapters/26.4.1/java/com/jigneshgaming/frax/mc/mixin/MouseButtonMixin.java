package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import com.jigneshgaming.frax.mc.MouseState;
import com.jigneshgaming.frax.mc.Sdl;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseButtonMixin {
    @Inject(method = "onButton", at = @At("HEAD"))
    private void frax$button(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
        int button = Sdl.glfwButton(info.button());
        MouseState.set(button, action);
        Hooks.onMouseButton(button, action);
    }
}
