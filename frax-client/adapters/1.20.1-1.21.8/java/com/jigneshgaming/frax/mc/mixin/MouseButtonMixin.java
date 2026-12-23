package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import com.jigneshgaming.frax.mc.MouseState;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseButtonMixin {
    @Inject(method = "onPress", at = @At("HEAD"))
    private void frax$button(long window, int button, int action, int modifiers, CallbackInfo ci) {
        MouseState.set(button, action);
        Hooks.onMouseButton(button, action);
    }
}
