package com.jigneshgaming.frax.gui;

/** Black-and-white FRAX palettes. */
public record Theme(String id, int background, int panel, int panelHover, int border,
                    int text, int muted, int accent, int onAccent, int danger, int warning, int success) {
    public static final Theme DARK = new Theme("dark", 0xE8080808, 0xFF111111, 0xFF1C1C1C, 0xFF2E2E2E,
            0xFFF4F4F4, 0xFF929292, 0xFFFFFFFF, 0xFF000000, 0xFFFF6B6B, 0xFFFFC857, 0xFF8AF28A);
    public static final Theme LIGHT = new Theme("light", 0xEDEFEFEF, 0xFFFFFFFF, 0xFFECECEC, 0xFFD2D2D2,
            0xFF111111, 0xFF6B6B6B, 0xFF000000, 0xFFFFFFFF, 0xFFC62828, 0xFF9A6700, 0xFF2E7D32);

    public static Theme byId(String id) {
        return "light".equals(id) ? LIGHT : DARK;
    }
}
