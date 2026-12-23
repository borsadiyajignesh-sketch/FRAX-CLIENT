package com.jigneshgaming.frax.mc;

import com.jigneshgaming.frax.platform.Platform;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;

public final class FabricPlatform implements Platform {
    private List<LoadedMod> mods;

    private static String version(String modId) {
        return FabricLoader.getInstance().getModContainer(modId)
                .map(m -> m.getMetadata().getVersion().getFriendlyString())
                .orElse("?");
    }

    @Override
    public String minecraftVersion() {
        return version("minecraft");
    }

    @Override
    public String loaderVersion() {
        return version("fabricloader");
    }

    @Override
    public Path gameDir() {
        return FabricLoader.getInstance().getGameDir();
    }

    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public List<LoadedMod> mods() {
        if (mods == null) {
            mods = FabricLoader.getInstance().getAllMods().stream()
                    .map(m -> new LoadedMod(m.getMetadata().getId(),
                            m.getMetadata().getVersion().getFriendlyString(), m.getMetadata().getName()))
                    .toList();
        }
        return mods;
    }

    @Override
    public String gpuRenderer() {
        try {
            return String.valueOf(Textures.gpuRenderer());
        } catch (RuntimeException e) {
            return "";
        }
    }

    @Override
    public String gpuVendor() {
        try {
            return String.valueOf(Textures.gpuVendor());
        } catch (RuntimeException e) {
            return "";
        }
    }
}
