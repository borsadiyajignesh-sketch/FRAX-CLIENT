package com.jigneshgaming.frax.platform;

import java.nio.file.Path;
import java.util.List;

/** Loader and hardware information. */
public interface Platform {
    String minecraftVersion();

    String loaderVersion();

    Path gameDir();

    Path configDir();

    /** Mods loaded by Fabric Loader, including nested ones. */
    List<LoadedMod> mods();

    default boolean isModLoaded(String id) {
        return mods().stream().anyMatch(m -> m.id().equals(id));
    }

    /** OpenGL (or Vulkan) device name; empty before the renderer exists. */
    String gpuRenderer();

    String gpuVendor();

    record LoadedMod(String id, String version, String name) {
    }
}
