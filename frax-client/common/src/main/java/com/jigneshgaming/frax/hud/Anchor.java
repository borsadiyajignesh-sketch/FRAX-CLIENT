package com.jigneshgaming.frax.hud;

public enum Anchor {
    TOP_LEFT(0, 0), TOP(0.5f, 0), TOP_RIGHT(1, 0),
    LEFT(0, 0.5f), CENTER(0.5f, 0.5f), RIGHT(1, 0.5f),
    BOTTOM_LEFT(0, 1), BOTTOM(0.5f, 1), BOTTOM_RIGHT(1, 1);

    public final float fx;
    public final float fy;

    Anchor(float fx, float fy) {
        this.fx = fx;
        this.fy = fy;
    }

    /** The anchor whose third of the screen contains the point. */
    public static Anchor nearest(double cx, double cy, int width, int height) {
        int col = cx < width / 3.0 ? 0 : cx > width * 2 / 3.0 ? 2 : 1;
        int row = cy < height / 3.0 ? 0 : cy > height * 2 / 3.0 ? 2 : 1;
        return values()[row * 3 + col];
    }
}
