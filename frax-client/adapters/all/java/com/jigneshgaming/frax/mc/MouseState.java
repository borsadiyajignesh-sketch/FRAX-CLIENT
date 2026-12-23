package com.jigneshgaming.frax.mc;

/** Mouse buttons currently held, in GLFW numbering, fed by the input mixins. */
public final class MouseState {
    private static int down;

    private MouseState() {
    }

    public static void set(int button, int action) {
        if (button < 0 || button > 30) {
            return;
        }
        if (action == 1) {
            down |= 1 << button;
        } else if (action == 0) {
            down &= ~(1 << button);
        }
    }

    public static boolean down(int button) {
        return button >= 0 && button <= 30 && (down & (1 << button)) != 0;
    }
}
