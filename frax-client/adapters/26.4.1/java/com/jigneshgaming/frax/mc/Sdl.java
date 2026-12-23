package com.jigneshgaming.frax.mc;

import java.util.HashMap;
import java.util.Map;

/**
 * 26.x reads input through SDL. FRAX stores GLFW key codes and mouse buttons
 * (as every other Minecraft version uses them), so this translates both ways.
 */
public final class Sdl {
    private static final Map<Integer, Integer> TO_SDL = new HashMap<>();
    private static final Map<Integer, Integer> TO_GLFW = new HashMap<>();

    private static void key(int glfw, int sdl) {
        TO_SDL.put(glfw, sdl);
        TO_GLFW.put(sdl, glfw);
    }

    static {
        for (int i = 0; i < 26; i++) {
            key('A' + i, 4 + i);
        }
        for (int i = 1; i <= 9; i++) {
            key('0' + i, 29 + i);
        }
        key('0', 39);
        for (int i = 0; i < 12; i++) {
            key(290 + i, 58 + i); // F1 to F12
            key(302 + i, 104 + i); // F13 to F24
        }
        for (int i = 1; i <= 9; i++) {
            key(320 + i, 88 + i); // keypad 1 to 9
        }
        int[][] others = {
                {32, 44}, {39, 52}, {44, 54}, {45, 45}, {46, 55}, {47, 56}, {59, 51}, {61, 46},
                {91, 47}, {92, 49}, {93, 48}, {96, 53},
                {256, 41}, {257, 40}, {258, 43}, {259, 42}, {260, 73}, {261, 76},
                {262, 79}, {263, 80}, {264, 81}, {265, 82}, {266, 75}, {267, 78}, {268, 74}, {269, 77},
                {280, 57}, {281, 71}, {282, 83}, {283, 70}, {284, 72},
                {320, 98}, {330, 99}, {331, 84}, {332, 85}, {333, 86}, {334, 87}, {335, 88}, {336, 103},
                {340, 225}, {341, 224}, {342, 226}, {343, 227}, {344, 229}, {345, 228}, {346, 230}, {347, 231},
                {348, 101},
        };
        for (int[] pair : others) {
            key(pair[0], pair[1]);
        }
    }

    private Sdl() {
    }

    /** SDL code for a GLFW key, or -1 when there is none. */
    public static int key(int glfw) {
        return TO_SDL.getOrDefault(glfw, -1);
    }

    /** GLFW code for an SDL key, or -1 when there is none. */
    public static int glfwKey(int sdl) {
        return TO_GLFW.getOrDefault(sdl, -1);
    }

    /** SDL numbers buttons left 1, middle 2, right 3; GLFW left 0, right 1, middle 2. */
    public static int glfwButton(int sdl) {
        return switch (sdl) {
            case 1 -> 0;
            case 2 -> 2;
            case 3 -> 1;
            default -> sdl - 1;
        };
    }

    /** SDL modifier bits to GLFW's (shift 1, control 2, alt 4, super 8). */
    public static int glfwModifiers(int sdl) {
        int mods = 0;
        if ((sdl & 3) != 0) {
            mods |= 1;
        }
        if ((sdl & 192) != 0) {
            mods |= 2;
        }
        if ((sdl & 768) != 0) {
            mods |= 4;
        }
        if ((sdl & 3072) != 0) {
            mods |= 8;
        }
        return mods;
    }
}
