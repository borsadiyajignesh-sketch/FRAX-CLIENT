package com.jigneshgaming.frax.mc.mixin;

import com.jigneshgaming.frax.mc.ViewModelPose;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsMixin {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"), require = 0)
    private void frax$moveHand(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose,
            @Local(argsOnly = true) InteractionHand hand) {
        ViewModelPose.push(pose, hand);
    }

    @Inject(method = "submitArmWithItem", at = @At("RETURN"), require = 0)
    private void frax$restoreHand(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.popPose();
    }
}
