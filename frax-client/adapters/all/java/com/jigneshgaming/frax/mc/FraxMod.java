package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.FraxClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

/** Fabric client entry point. Rendering and input hooks are mixins. */
public final class FraxMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricPlatform platform = new FabricPlatform();
        FraxClient frax = FraxClient.init(platform, new McGame(platform));
        ClientTickEvents.END_CLIENT_TICK.register(client -> frax.tick());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> frax.shutdown());
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (player instanceof LocalPlayer && entity instanceof LivingEntity) {
                frax.onAttack(entity.getId());
            }
            return InteractionResult.PASS;
        });
    }
}
