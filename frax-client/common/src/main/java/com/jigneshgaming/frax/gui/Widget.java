package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.platform.Canvas;

public abstract class Widget {
    public int x;
    public int y;
    public int w;
    public int h;
    public boolean visible = true;
    public boolean focused;

    protected Widget(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    public boolean contains(double mx, double my) {
        return visible && mx >= x && my >= y && mx < x + w && my < y + h;
    }

    public abstract void render(Canvas c, Theme t, int mx, int my);

    public boolean mouseClicked(double mx, double my, int button) {
        return false;
    }

    public void mouseDragged(double mx, double my) {
    }

    public void mouseReleased(double mx, double my) {
    }

    public boolean mouseScrolled(double mx, double my, double amount) {
        return false;
    }

    public boolean keyPressed(int key, int modifiers) {
        return false;
    }

    public boolean charTyped(char ch) {
        return false;
    }
}
