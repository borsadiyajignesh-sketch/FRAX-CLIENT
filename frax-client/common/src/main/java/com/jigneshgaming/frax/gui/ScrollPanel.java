package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.platform.Canvas;
import java.util.ArrayList;
import java.util.List;

/** A clipped, scrollable container. Children use coordinates relative to its content origin. */
public class ScrollPanel extends Widget {
    private final List<Widget> children = new ArrayList<>();
    private int contentHeight;
    private double scroll;
    private Widget dragging;
    /** Kept by the owning screen so the position survives rebuilds. */
    public java.util.function.DoubleConsumer onScroll = v -> {
    };

    public ScrollPanel(int x, int y, int w, int h) {
        super(x, y, w, h);
    }

    public <T extends Widget> T add(T child) {
        children.add(child);
        contentHeight = Math.max(contentHeight, child.y + child.h + 2);
        return child;
    }

    public void reserve(int height) {
        contentHeight = Math.max(contentHeight, height);
    }

    public void setScroll(double value) {
        scroll = Math.max(0, Math.min(maxScroll(), value));
    }

    public double scroll() {
        return scroll;
    }

    public int maxScroll() {
        return Math.max(0, contentHeight - h);
    }

    public List<Widget> children() {
        return children;
    }

    private double localX(double mx) {
        return mx - x;
    }

    private double localY(double my) {
        return my - y + scroll;
    }

    @Override
    public void render(Canvas c, Theme t, int mx, int my) {
        c.clip(x, y, x + w, y + h);
        c.push();
        c.translate(x, (float) (y - Math.round(scroll)));
        boolean inside = contains(mx, my);
        int lx = inside ? (int) localX(mx) : -10_000;
        int ly = inside ? (int) localY(my) : -10_000;
        for (Widget child : children) {
            if (child.visible && child.y + child.h >= scroll && child.y <= scroll + h) {
                child.render(c, t, lx, ly);
            }
        }
        c.pop();
        c.unclip();
        if (maxScroll() > 0) {
            int bar = Math.max(12, h * h / contentHeight);
            int by = y + (int) ((h - bar) * scroll / maxScroll());
            c.fill(x + w - 2, y, x + w, y + h, t.border());
            c.fill(x + w - 2, by, x + w, by + bar, t.muted());
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        double lx = localX(mx);
        double ly = localY(my);
        Widget hit = null;
        for (int i = children.size() - 1; i >= 0; i--) {
            if (children.get(i).contains(lx, ly)) {
                hit = children.get(i);
                break;
            }
        }
        for (Widget child : children) {
            child.focused = child == hit;
        }
        if (hit == null) {
            return false;
        }
        dragging = hit;
        return hit.mouseClicked(lx, ly, button);
    }

    @Override
    public void mouseDragged(double mx, double my) {
        if (dragging != null) {
            dragging.mouseDragged(localX(mx), localY(my));
        }
    }

    @Override
    public void mouseReleased(double mx, double my) {
        if (dragging != null) {
            dragging.mouseReleased(localX(mx), localY(my));
            dragging = null;
        }
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        setScroll(scroll - amount * 18);
        onScroll.accept(scroll);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int modifiers) {
        for (Widget child : children) {
            if (child.focused && child.keyPressed(key, modifiers)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean charTyped(char ch) {
        for (Widget child : children) {
            if (child.focused && child.charTyped(ch)) {
                return true;
            }
        }
        return false;
    }

    public void blur() {
        children.forEach(c -> c.focused = false);
    }
}
