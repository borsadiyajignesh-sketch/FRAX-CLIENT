package com.jigneshgaming.frax.platform;

/**
 * Vanilla video/gameplay options FRAX reads and writes. All values are numeric
 * so profiles can store, compare and restore them uniformly.
 */
public enum Option {
    RENDER_DISTANCE("Render distance", 2, 32),
    SIMULATION_DISTANCE("Simulation distance", 5, 32),
    MAX_FPS("Max framerate", 10, 260),
    VSYNC("VSync", 0, 1),
    /** 0 fast, 1 fancy, 2 fabulous. */
    GRAPHICS("Graphics", 0, 2),
    /** 0 all, 1 decreased, 2 minimal. */
    PARTICLES("Particles", 0, 2),
    /** 0 off, 1 fast, 2 fancy. */
    CLOUDS("Clouds", 0, 2),
    ENTITY_SHADOWS("Entity shadows", 0, 1),
    ENTITY_DISTANCE("Entity distance", 0.5, 5.0),
    BIOME_BLEND("Biome blend", 0, 7),
    MIPMAPS("Mipmap levels", 0, 4),
    SMOOTH_LIGHTING("Smooth lighting", 0, 1),
    /** 0 threaded, 1 semi blocking, 2 fully blocking. */
    CHUNK_BUILDER("Chunk updates", 0, 2),
    GUI_SCALE("GUI scale", 0, 6),
    FOV("Field of view", 30, 110),
    FOV_EFFECTS("FOV effects", 0, 1),
    VIEW_BOBBING("View bobbing", 0, 1),
    TOGGLE_SPRINT("Toggle sprint", 0, 1),
    TOGGLE_SNEAK("Toggle sneak", 0, 1),
    CHAT_OPACITY("Chat opacity", 0, 1),
    CHAT_SCALE("Chat scale", 0, 1),
    TEXT_BACKGROUND_OPACITY("Text background", 0, 1);

    public final String label;
    public final double min;
    public final double max;

    Option(String label, double min, double max) {
        this.label = label;
        this.min = min;
        this.max = max;
    }

    public double clamp(double v) {
        return Math.max(min, Math.min(max, v));
    }
}
