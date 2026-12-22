package com.jigneshgaming.frax.platform;

/** 2D drawing surface in scaled GUI coordinates, implemented by each version adapter. */
public interface Canvas {
    int width();

    int height();

    void fill(int x1, int y1, int x2, int y2, int argb);

    void text(String text, int x, int y, int argb, boolean shadow);

    int textWidth(String text);

    void push();

    void pop();

    void translate(float x, float y);

    void scale(float factor);

    /** Restricts drawing to a rectangle. Only used while no scale is active. */
    void clip(int x1, int y1, int x2, int y2);

    void unclip();

    /** Draws the icon of an item stack obtained from {@link GameBridge}. */
    void item(Object stack, int x, int y);

    /** Draws a texture registered through {@link GameBridge#setTexture}. */
    void image(String textureId, int x, int y, int width, int height);

    default int lineHeight() {
        return 9;
    }
}
