package com.jigneshgaming.frax.selftest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** Creates a new flat creative world with commands allowed. */
final class SelfTestWorld {
    private SelfTestWorld() {
    }

    static void create(Minecraft mc) {
        LevelSettings settings = new LevelSettings("selftest", GameType.CREATIVE, false, Difficulty.NORMAL, true,
                new GameRules(FeatureFlags.DEFAULT_FLAGS), WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel("frax-selftest", settings, new WorldOptions(1L, false, false),
                registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT)
                        .value().createWorldDimensions(), new net.minecraft.client.gui.screens.TitleScreen());
    }
}
