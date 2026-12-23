package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Field of view (zoom, FOV changer) and freelook. */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @ModifyReturnValue(method = "calculateFov", at = @At("RETURN"))
    private float frax$fov(float fov) {
        return (float) Hooks.modifyFov(fov);
    }

    @ModifyExpressionValue(method = "alignWithEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewYRot(F)F"))
    private float frax$yaw(float yaw) {
        return Hooks.freelookActive() ? Hooks.freelookYaw() : yaw;
    }

    @ModifyExpressionValue(method = "alignWithEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewXRot(F)F"))
    private float frax$pitch(float pitch) {
        return Hooks.freelookActive() ? Hooks.freelookPitch() : pitch;
    }
}
