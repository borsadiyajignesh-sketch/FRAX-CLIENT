package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.platform.Canvas;

/** Base for screens made of a titled, centred panel with a scrolling body. */
public abstract class PanelScreen extends FraxScreen {
    private final String title;
    protected int px;
    protected int py;
    protected int pw;
    protected int ph;
    private int footerHeight;
    private double scroll;
    protected ScrollPanel body;

    protected PanelScreen(FraxClient frax, FraxScreen parent, String title) {
        super(frax, parent);
        this.title = title;
    }

    /** Width and height the panel would like; clamped to the window. */
    protected int preferredWidth() {
        return 360;
    }

    protected int preferredHeight() {
        return 250;
    }

    @Override
    protected final void build() {
        pw = Math.min(preferredWidth(), width - 8);
        ph = Math.min(preferredHeight(), height - 8);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        add(new Widgets.Button(px + pw - 20, py + 4, 16, 16, "x", this::close));
        footerHeight = buildFooter(py + ph - 20);
        body = add(new ScrollPanel(px + 6, py + 26, pw - 10, ph - 30 - footerHeight));
        body.onScroll = v -> scroll = v;
        buildBody(body, pw - 16);
        body.setScroll(scroll);
    }

    /** Adds footer buttons starting at {@code y}; returns the height used. */
    protected int buildFooter(int y) {
        return 0;
    }

    protected abstract void buildBody(ScrollPanel body, int width);

    protected void resetScroll() {
        scroll = 0;
    }

    /** Lays out equally sized footer buttons in one row. */
    protected int footerRow(int y, Object... labelAndAction) {
        int n = labelAndAction.length / 2;
        int bw = (pw - 8 - (n - 1) * 3) / n;
        for (int i = 0; i < n; i++) {
            add(new Widgets.Button(px + 4 + i * (bw + 3), y, bw, 16, (String) labelAndAction[i * 2],
                    (Runnable) labelAndAction[i * 2 + 1]));
        }
        return 20;
    }

    @Override
    protected void renderBackground(Canvas c, Theme t, int mx, int my) {
        c.fill(0, 0, width, height, 0x80000000);
        Draw.panel(c, px, py, pw, ph, t.background(), t.border());
        Logo.draw(c, px + 6, py + 5, 14, t.text());
        c.text(Draw.ellipsize(c, title, pw - 50), px + 24, py + 8, t.text(), false);
        c.fill(px + 4, py + 23, px + pw - 4, py + 24, t.border());
    }
}
