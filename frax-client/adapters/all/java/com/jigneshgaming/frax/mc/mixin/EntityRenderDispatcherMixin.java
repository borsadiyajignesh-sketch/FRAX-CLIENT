package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.Hooks;
import com.jigneshgaming.frax.mc.Client;
import com.jigneshgaming.frax.mc.Names;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    /** Only ever hides entities vanilla would have drawn. */
    @ModifyReturnValue(method = "shouldRender", at = @At("RETURN"), require = 0)
    private boolean frax$limitDistance(boolean original, @Local(argsOnly = true) Entity entity) {
        if (!original || !Hooks.entityFilterActive()) {
            return original;
        }
        return Hooks.shouldRenderEntity(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())),
                entity.distanceToSqr(Names.cameraPosition(Client.camera())));
    }
}
