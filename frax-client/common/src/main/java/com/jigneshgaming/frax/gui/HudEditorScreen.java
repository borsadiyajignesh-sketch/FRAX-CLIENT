package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.hud.HudLayouts;
import com.jigneshgaming.frax.hud.Placement;
import com.jigneshgaming.frax.module.HudModule;
import com.jigneshgaming.frax.module.Module;
import com.jigneshgaming.frax.platform.Canvas;
import com.jigneshgaming.frax.util.Keys;
import java.util.LinkedHashMap;
import java.util.Map;

/** Drag, resize and restyle every HUD element, separately for PvP and Survival. */
public class HudEditorScreen extends FraxScreen {
    private String layout;
    private HudModule selected;
    private HudModule dragged;
    private double grabX;
    private double grabY;
    private final Map<HudModule, int[]> bounds = new LinkedHashMap<>();

    public HudEditorScreen(FraxClient frax, FraxScreen parent) {
        super(frax, parent);
        layout = frax.layouts.active();
    }

    @Override
    protected void build() {
        frax.hudEditorOpen = true;
        int n = 6;
        int bw = Math.min(56, (width - 8 - (n - 1) * 2) / n);
        int x = (width - (n * bw + (n - 1) * 2)) / 2;
        add(new Widgets.Button(x, 4, bw, 15, "PvP", () -> switchLayout(HudLayouts.PVP)))
                .selected(layout.equals(HudLayouts.PVP));
        x += bw + 2;
        add(new Widgets.Button(x, 4, bw, 15, "Survival", () -> switchLayout(HudLayouts.SURVIVAL)))
                .selected(layout.equals(HudLayouts.SURVIVAL));
        x += bw + 2;
        add(new Widgets.Button(x, 4, bw, 15, "Reset", () -> {
            frax.layouts.reset(layout);
            toast("Layout reset");
            requestRebuild();
        }));
        x += bw + 2;
        add(new Widgets.Button(x, 4, bw, 15, "Share", () -> {
            frax.game.setClipboard(frax.layouts.share(layout));
            toast("Layout code copied to clipboard");
        }));
        x += bw + 2;
        add(new Widgets.Button(x, 4, bw, 15, "Import", () -> {
            boolean ok = frax.layouts.importShared(layout, frax.game.getClipboard());
            toast(ok ? "Layout imported" : "Clipboard has no FRAX layout code");
            requestRebuild();
        }));
        x += bw + 2;
        add(new Widgets.Button(x, 4, bw, 15, "Done", this::close).primary());

        if (selected != null) {
            buildToolbar(selected);
        }
    }

    private void buildToolbar(HudModule m) {
        Placement p = frax.layouts.get(layout, m);
        int w = Math.min(250, width - 4);
        int left = (width - w) / 2;
        int[] b = bounds.get(m);
        boolean atBottom = b != null && b[1] + b[3] > height - 62;
        int top = atBottom ? 24 : height - 58;
        add(new ToolbarPanel(left, top, w, 56, m));
        int n = 7;
        int bw = (w - 8 - (n - 1) * 2) / n;
        int x = left + 4;
        int y = top + 14;
        add(new Widgets.Button(x, y, bw, 14, "Size -", () -> scale(m, -0.1f)));
        x += bw + 2;
        add(new Widgets.Button(x, y, bw, 14, "Size +", () -> scale(m, 0.1f)));
        x += bw + 2;
        add(new Widgets.Button(x, y, bw, 14, "Fade -", () -> fade(m, 0.1f)));
        x += bw + 2;
        add(new Widgets.Button(x, y, bw, 14, "Fade +", () -> fade(m, -0.1f)));
        x += bw + 2;
        add(new Widgets.Button(x, y, bw, 14, "Box", () -> {
            p.background = !p.background;
            frax.layouts.save();
        })).selected(p.background);
        x += bw + 2;
        add(new Widgets.Button(x, y, bw, 14, () -> p.visible ? "Hide" : "Show", () -> {
            p.visible = !p.visible;
            frax.layouts.save();
        }));
        x += bw + 2;
        add(new Widgets.Button(x, y, bw, 14, "Reset", () -> {
            frax.layouts.reset(layout, m);
            requestRebuild();
        }));
        add(new Widgets.Swatches(left + (w - Widgets.Swatches.COLORS.length * 11) / 2, top + 32,
                () -> p.color, color -> {
            p.color = color;
            frax.layouts.save();
        }));
    }

    private void switchLayout(String name) {
        frax.layouts.save();
        layout = name;
        selected = null;
        requestRebuild();
    }

    private void scale(HudModule m, float delta) {
        Placement p = frax.layouts.get(layout, m);
        p.scale = Math.round(Math.max(0.5f, Math.min(3f, p.scale + delta)) * 10) / 10f;
        frax.layouts.save();
    }

    private void fade(HudModule m, float delta) {
        Placement p = frax.layouts.get(layout, m);
        p.opacity = Math.round(Math.max(0.2f, Math.min(1f, p.opacity + delta)) * 10) / 10f;
        frax.layouts.save();
    }

    private HudModule at(double mx, double my) {
        HudModule hit = null;
        for (Map.Entry<HudModule, int[]> e : bounds.entrySet()) {
            int[] b = e.getValue();
            if (mx >= b[0] && my >= b[1] && mx < b[0] + b[2] && my < b[1] + b[3]) {
                hit = e.getKey();
            }
        }
        return hit;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) {
            return true;
        }
        HudModule hit = at(mx, my);
        if (hit != selected) {
            selected = hit;
            requestRebuild();
        }
        if (hit != null && button == 0) {
            dragged = hit;
            int[] b = bounds.get(hit);
            grabX = mx - b[0];
            grabY = my - b[1];
            return true;
        }
        return false;
    }

    @Override
    public void mouseDragged(double mx, double my) {
        if (dragged == null) {
            super.mouseDragged(mx, my);
            return;
        }
        int[] b = bounds.get(dragged);
        if (b != null) {
            frax.layouts.get(layout, dragged).moveTo((int) Math.round(mx - grabX), (int) Math.round(my - grabY),
                    b[2], b[3], width, height);
        }
    }

    @Override
    public void mouseReleased(double mx, double my) {
        if (dragged != null) {
            dragged = null;
            frax.layouts.save();
            requestRebuild();
        }
        super.mouseReleased(mx, my);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        HudModule hit = at(mx, my);
        if (hit != null) {
            scale(hit, amount > 0 ? 0.1f : -0.1f);
            return true;
        }
        return super.mouseScrolled(mx, my, amount);
    }

    @Override
    public boolean keyPressed(int key, int modifiers) {
        if (selected != null) {
            int step = (modifiers & Keys.MOD_SHIFT) != 0 ? 10 : 1;
            int dx = key == Keys.LEFT ? -step : key == Keys.RIGHT ? step : 0;
            int dy = key == Keys.UP ? -step : key == Keys.DOWN ? step : 0;
            int[] b = bounds.get(selected);
            if ((dx != 0 || dy != 0) && b != null) {
                frax.layouts.get(layout, selected).moveTo(b[0] + dx, b[1] + dy, b[2], b[3], width, height);
                frax.layouts.save();
                return true;
            }
        }
        return super.keyPressed(key, modifiers);
    }

    @Override
    protected void renderBackground(Canvas c, Theme t, int mx, int my) {
        c.fill(0, 0, width, height, 0x60000000);
        c.fill(width / 2, 0, width / 2 + 1, height, 0x20FFFFFF);
        c.fill(0, height / 2, width, height / 2 + 1, 0x20FFFFFF);
        bounds.clear();
        HudModule hover = null;
        for (Module m : frax.modules.all()) {
            if (!(m instanceof HudModule hud) || !hud.enabled()) {
                continue;
            }
            Placement p = frax.layouts.get(layout, hud);
            int[] b = frax.hud.draw(c, hud, p, true);
            if (b == null) {
                continue;
            }
            bounds.put(hud, b);
            if (!p.visible) {
                c.fill(b[0], b[1], b[0] + b[2], b[1] + b[3], 0xA0000000);
                c.text("hidden", b[0] + 2, b[1] + 2, t.muted(), false);
            }
        }
        hover = at(mx, my);
        for (Map.Entry<HudModule, int[]> e : bounds.entrySet()) {
            int[] b = e.getValue();
            int color = e.getKey() == selected ? 0xFFFFFFFF : e.getKey() == hover ? 0xB0FFFFFF : 0x50FFFFFF;
            Draw.border(c, b[0] - 1, b[1] - 1, b[2] + 2, b[3] + 2, color);
        }
        if (bounds.isEmpty()) {
            Draw.centered(c, "Enable HUD modules in the FRAX menu to place them here.", width / 2, height / 2 - 4,
                    t.text());
        } else if (selected == null) {
            Draw.centered(c, "Drag to move. Scroll to resize. Click for options.", width / 2, height - 14,
                    0xFFCCCCCC);
        }
    }

    @Override
    public void close() {
        frax.layouts.save();
        super.close();
    }

    @Override
    public void removed() {
        frax.hudEditorOpen = false;
    }

    private class ToolbarPanel extends Widget {
        private final HudModule module;

        ToolbarPanel(int x, int y, int w, int h, HudModule module) {
            super(x, y, w, h);
            this.module = module;
        }

        @Override
        public void render(Canvas c, Theme t, int mx, int my) {
            Draw.panel(c, x, y, w, h, t.background(), t.border());
            Placement p = frax.layouts.get(layout, module);
            c.text(Draw.ellipsize(c, module.name, w - 90), x + 5, y + 3, t.text(), false);
            Draw.right(c, Math.round(p.scale * 100) + "%  " + Math.round(p.opacity * 100) + "%", x + w - 5, y + 3,
                    t.muted());
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            return true;
        }
    }
}
