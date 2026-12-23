package com.jigneshgaming.frax.platform;

/** Snapshot of the player and world, refreshed by the adapter every tick and frame. */
public final class GameState {
    public boolean inWorld;
    public boolean singleplayer;
    /** Server address or world name; used to keep waypoints per world. */
    public String worldKey = "";
    public String dimension = "minecraft:overworld";
    public double x;
    public double y;
    public double z;
    public float yaw;
    public float pitch;
    public double camX;
    public double camY;
    public double camZ;
    public float camYaw;
    public float camPitch;
    public double fov = 70;
    public int fps;
    public int ping = -1;
    public float health = 20;
    public int hurtTime;
    public boolean sprinting;
    public boolean sneaking;
    public String biome = "";
    public long dayTime;
    public boolean raining;
    public boolean thundering;
    public int blockLight;
    public int skyLight;
    public String gameMode = "";
    public boolean hudHidden;
    public boolean debugOpen;
    public boolean windowFocused = true;
    public boolean firstPerson = true;
    /** False while blindness, darkness or a fluid limits sight. */
    public boolean clearVision = true;
    /** Attack cooldown, 0 to 1. */
    public float attackStrength = 1;
    /** Vanilla is set to show the attack indicator at the crosshair. */
    public boolean crosshairIndicator;
}
