package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.FraxClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "runTick", at = @At("HEAD"))
    private void frax$frame(CallbackInfo ci) {
        FraxClient frax = FraxClient.get();
        if (frax != null) {
            frax.frame();
        }
    }
}
