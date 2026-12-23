package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.Hooks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

/** Moves and resizes the first person item; always pushes one pose. */
public final class ViewModelPose {
    private ViewModelPose() {
    }

    public static void push(PoseStack pose, InteractionHand hand) {
        pose.pushPose();
        float[] view = Hooks.viewModel();
        if (view == null) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        boolean right = player == null
                || (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
        float side = right ? 1 : -1;
        pose.translate(side * view[0], view[1], -view[2]);
        // Scale about where vanilla holds the item; scaling about the camera would be invisible.
        pose.translate(side * 0.56F, -0.52F, -0.72F);
        pose.scale(view[3], view[3], view[3]);
        pose.translate(-side * 0.56F, 0.52F, 0.72F);
    }
}
