package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.mc.OwnName;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @ModifyReturnValue(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z", at = @At("RETURN"),
            require = 0)
    private boolean frax$ownName(boolean original, @Local(argsOnly = true) LivingEntity entity) {
        return original || OwnName.show(entity);
    }
}
