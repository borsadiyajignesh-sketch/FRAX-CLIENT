package com.jigneshgaming.frax.world;

public final class Waypoint {
    public String name;
    public int x;
    public int y;
    public int z;
    public String dimension;
    public int color;
    public boolean visible = true;
    public boolean death;
    public long created;

    public Waypoint() {
    }

    public Waypoint(String name, int x, int y, int z, String dimension, int color, boolean death) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
        this.dimension = dimension;
        this.color = color;
        this.death = death;
        this.created = System.currentTimeMillis();
    }
}
