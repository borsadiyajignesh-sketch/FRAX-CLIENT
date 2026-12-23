package com.jigneshgaming.frax.mc;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;

public final class Input {
    private Input() {
    }

    public static boolean isKeyDown(int glfwKey) {
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), glfwKey);
    }

    public static void openPath(Path path) {
        Util.getPlatform().openPath(path);
    }
}
