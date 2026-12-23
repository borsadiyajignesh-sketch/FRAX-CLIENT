package com.jigneshgaming.frax.mc;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Path;

public final class Input {
    private Input() {
    }

    public static boolean isKeyDown(int glfwKey) {
        int key = Sdl.key(glfwKey);
        return key >= 0 && InputConstants.isKeyDown(key);
    }

    public static void openPath(Path path) {
        Blaze3D.openPath(path);
    }
}
