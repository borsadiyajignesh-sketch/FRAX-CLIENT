package com.jigneshgaming.frax.mc;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Path;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;

public final class Input {
    private Input() {
    }

    public static boolean isKeyDown(int glfwKey) {
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), glfwKey);
    }

    public static void openPath(Path path) {
        Util.getPlatform().openFile(path.toFile());
    }
}
