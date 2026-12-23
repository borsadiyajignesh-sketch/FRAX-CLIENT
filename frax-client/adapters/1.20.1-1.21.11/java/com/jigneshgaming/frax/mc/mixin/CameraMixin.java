package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Freelook: the camera follows its own angles instead of the player's. */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @ModifyExpressionValue(method = "setup",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewYRot(F)F"))
    private float frax$yaw(float yaw) {
        return Hooks.freelookActive() ? Hooks.freelookYaw() : yaw;
    }

    @ModifyExpressionValue(method = "setup",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewXRot(F)F"))
    private float frax$pitch(float pitch) {
        return Hooks.freelookActive() ? Hooks.freelookPitch() : pitch;
    }
}
