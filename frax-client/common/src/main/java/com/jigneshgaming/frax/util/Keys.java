package com.jigneshgaming.frax.util;

/** GLFW key codes (stable across Minecraft versions) and their names. */
public final class Keys {
    public static final int NONE = -1;
    public static final int SPACE = 32;
    public static final int A = 65;
    public static final int B = 66;
    public static final int C = 67;
    public static final int D = 68;
    public static final int H = 72;
    public static final int R = 82;
    public static final int S = 83;
    public static final int V = 86;
    public static final int W = 87;
    public static final int X = 88;
    public static final int Z = 90;
    public static final int ESCAPE = 256;
    public static final int ENTER = 257;
    public static final int TAB = 258;
    public static final int BACKSPACE = 259;
    public static final int DELETE = 261;
    public static final int RIGHT = 262;
    public static final int LEFT = 263;
    public static final int DOWN = 264;
    public static final int UP = 265;
    public static final int PAGE_UP = 266;
    public static final int PAGE_DOWN = 267;
    public static final int HOME = 268;
    public static final int END = 269;
    public static final int F3 = 292;
    public static final int KP_ENTER = 335;
    public static final int LEFT_SHIFT = 340;
    public static final int LEFT_CONTROL = 341;
    public static final int RIGHT_SHIFT = 344;
    public static final int RIGHT_CONTROL = 345;

    public static final int MOD_SHIFT = 1;
    public static final int MOD_CONTROL = 2;
    public static final int MOD_ALT = 4;
    public static final int MOD_SUPER = 8;

    private Keys() {
    }

    public static String name(int key) {
        if (key == NONE) {
            return "Not bound";
        }
        if (key >= 48 && key <= 90) {
            return String.valueOf((char) key);
        }
        if (key >= 290 && key <= 314) {
            return "F" + (key - 289);
        }
        if (key >= 320 && key <= 329) {
            return "Numpad " + (key - 320);
        }
        return switch (key) {
            case SPACE -> "Space";
            case 39 -> "'";
            case 44 -> ",";
            case 45 -> "-";
            case 46 -> ".";
            case 47 -> "/";
            case 59 -> ";";
            case 61 -> "=";
            case 91 -> "[";
            case 92 -> "\\";
            case 93 -> "]";
            case 96 -> "`";
            case ESCAPE -> "Escape";
            case ENTER -> "Enter";
            case TAB -> "Tab";
            case BACKSPACE -> "Backspace";
            case 260 -> "Insert";
            case DELETE -> "Delete";
            case RIGHT -> "Right";
            case LEFT -> "Left";
            case DOWN -> "Down";
            case UP -> "Up";
            case PAGE_UP -> "Page Up";
            case PAGE_DOWN -> "Page Down";
            case HOME -> "Home";
            case END -> "End";
            case 280 -> "Caps Lock";
            case LEFT_SHIFT -> "Left Shift";
            case LEFT_CONTROL -> "Left Ctrl";
            case 342 -> "Left Alt";
            case RIGHT_SHIFT -> "Right Shift";
            case RIGHT_CONTROL -> "Right Ctrl";
            case 346 -> "Right Alt";
            default -> "Key " + key;
        };
    }
}
