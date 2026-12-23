package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.Hooks;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

public final class OwnName {
    private OwnName() {
    }

    /** Whether to show the player's own nametag (third person only). */
    public static boolean show(LivingEntity entity) {
        Minecraft mc = Minecraft.getInstance();
        return entity == mc.player && Hooks.showOwnNametag() && !mc.options.getCameraType().isFirstPerson()
                && !Client.hudHidden();
    }
}
