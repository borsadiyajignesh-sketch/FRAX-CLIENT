package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.platform.Canvas;
import com.jigneshgaming.frax.util.Keys;
import java.util.ArrayList;
import java.util.List;

/** A FRAX screen independent of the Minecraft version; wrapped by the adapter. */
public abstract class FraxScreen {
    protected final FraxClient frax;
    protected FraxScreen parent;
    public int width;
    public int height;
    private final List<Widget> widgets = new ArrayList<>();
    private Widget dragging;
    private boolean dirty;
    private String toast = "";
    private long toastUntil;

    protected FraxScreen(FraxClient frax, FraxScreen parent) {
        this.frax = frax;
        this.parent = parent;
    }

    public Theme theme() {
        return Theme.byId(frax.general.theme.get());
    }

    public final void init(int width, int height) {
        this.width = width;
        this.height = height;
        widgets.clear();
        dragging = null;
        build();
    }

    /** Creates widgets for the current size and state. */
    protected abstract void build();

    /** Rebuilds before the next frame; safe to call from widget callbacks. */
    public void requestRebuild() {
        dirty = true;
    }

    protected <T extends Widget> T add(T widget) {
        widgets.add(widget);
        return widget;
    }

    protected <T extends Widgets.TextInput> T input(T field) {
        field.clipboard = () -> frax.game.getClipboard();
        field.copy = s -> frax.game.setClipboard(s);
        return add(field);
    }

    /** Shows a short confirmation message at the bottom of the screen. */
    public void toast(String message) {
        toast = message;
        toastUntil = System.currentTimeMillis() + 3000;
    }

    public void render(Canvas c, int mx, int my) {
        if (dirty) {
            dirty = false;
            Widgets.TextInput focused = focusedInput(widgets);
            String focusedId = focused == null ? null : focused.id;
            init(width, height);
            if (focusedId != null) {
                restoreFocus(widgets, focusedId);
            }
        }
        Theme t = theme();
        renderBackground(c, t, mx, my);
        for (Widget w : widgets) {
            if (w.visible) {
                w.render(c, t, mx, my);
            }
        }
        renderForeground(c, t, mx, my);
        if (!toast.isEmpty() && System.currentTimeMillis() < toastUntil) {
            int w = Math.min(width - 8, c.textWidth(toast) + 12);
            Draw.panel(c, (width - w) / 2, height - 30, w, 16, t.accent(), 0);
            Draw.centered(c, Draw.ellipsize(c, toast, w - 8), width / 2, height - 26, t.onAccent());
        }
    }

    private static Widgets.TextInput focusedInput(List<Widget> list) {
        for (Widget w : list) {
            if (w instanceof Widgets.TextInput in && in.focused) {
                return in;
            }
            if (w instanceof ScrollPanel p) {
                Widgets.TextInput in = focusedInput(p.children());
                if (in != null) {
                    return in;
                }
            }
        }
        return null;
    }

    private static void restoreFocus(List<Widget> list, String id) {
        for (Widget w : list) {
            if (w instanceof Widgets.TextInput in && id.equals(in.id)) {
                in.focused = true;
            } else if (w instanceof ScrollPanel p) {
                restoreFocus(p.children(), id);
            }
        }
    }

    protected void renderBackground(Canvas c, Theme t, int mx, int my) {
        c.fill(0, 0, width, height, 0x90000000);
    }

    protected void renderForeground(Canvas c, Theme t, int mx, int my) {
    }

    public boolean mouseClicked(double mx, double my, int button) {
        Widget hit = null;
        for (int i = widgets.size() - 1; i >= 0; i--) {
            if (widgets.get(i).contains(mx, my)) {
                hit = widgets.get(i);
                break;
            }
        }
        for (Widget w : widgets) {
            if (w != hit) {
                w.focused = false;
                if (w instanceof ScrollPanel p) {
                    p.blur();
                }
            }
        }
        if (hit == null) {
            return false;
        }
        hit.focused = true;
        dragging = hit;
        boolean used = hit.mouseClicked(mx, my, button);
        if (used) {
            frax.game.playClickSound();
        }
        return used;
    }

    public void mouseDragged(double mx, double my) {
        if (dragging != null) {
            dragging.mouseDragged(mx, my);
        }
    }

    public void mouseReleased(double mx, double my) {
        if (dragging != null) {
            dragging.mouseReleased(mx, my);
            dragging = null;
        }
    }

    public boolean mouseScrolled(double mx, double my, double amount) {
        for (int i = widgets.size() - 1; i >= 0; i--) {
            Widget w = widgets.get(i);
            if (w.contains(mx, my)) {
                return w.mouseScrolled(mx, my, amount);
            }
        }
        return false;
    }

    public boolean keyPressed(int key, int modifiers) {
        for (Widget w : List.copyOf(widgets)) {
            if (w.focused && w.keyPressed(key, modifiers)) {
                return true;
            }
        }
        if (key == Keys.ESCAPE) {
            close();
            return true;
        }
        return false;
    }

    /** True while a text field has focus; platforms with IME input switch it on then. */
    public boolean wantsTextInput() {
        return focusedInput(widgets) != null;
    }

    public boolean charTyped(char ch) {
        for (Widget w : List.copyOf(widgets)) {
            if (w.focused && w.charTyped(ch)) {
                return true;
            }
        }
        return false;
    }

    public void tick() {
    }

    public void close() {
        if (parent != null) {
            frax.game.openScreen(parent);
        } else {
            frax.game.closeScreen();
        }
    }

    /** Called when another screen replaces this one. */
    public void removed() {
    }

    public boolean pausesGame() {
        return false;
    }
}
