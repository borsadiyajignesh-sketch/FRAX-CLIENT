package com.jigneshgaming.frax.module;

public enum Category {
    PERFORMANCE("Performance"),
    PVP("PvP"),
    HUD("HUD"),
    VISUAL("Visual"),
    WORLD("World"),
    UTILITY("Utility"),
    AI("FRAX AI"),
    SETTINGS("Settings");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
