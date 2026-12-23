package com.jigneshgaming.frax.hud;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.Hooks;
import com.jigneshgaming.frax.gui.Draw;
import com.jigneshgaming.frax.module.HudModule;
import com.jigneshgaming.frax.module.Module;
import com.jigneshgaming.frax.modules.PvpModules;
import com.jigneshgaming.frax.modules.SmartHud;
import com.jigneshgaming.frax.platform.Canvas;
import java.util.LinkedHashMap;
import java.util.Map;

/** Draws world markers, HUD elements and the custom crosshair each frame. */
public final class HudRenderer {
    private final FraxClient frax;
    /** Screen bounds (x, y, width, height) of the elements drawn last frame, by module id. */
    public final Map<String, int[]> drawn = new LinkedHashMap<>();

    public HudRenderer(FraxClient frax) {
        this.frax = frax;
    }

    public void render(Canvas c) {
        drawn.clear();
        if (!frax.state.inWorld || frax.state.hudHidden || frax.hudEditorOpen) {
            return;
        }
        SmartHud smart = frax.modules.get(SmartHud.class);
        if (smart != null && smart.hideForDebug() && frax.state.debugOpen) {
            return;
        }
        for (Module m : frax.modules.all()) {
            if (m.enabled()) {
                m.guard(() -> m.onOverlay(c));
            }
        }
        for (Module m : frax.modules.all()) {
            if (m instanceof HudModule hud && hud.enabled()) {
                Placement p = frax.layouts.get(hud);
                if (p.visible) {
                    hud.guard(() -> {
                        int[] bounds = draw(c, hud, p, false);
                        if (bounds != null) {
                            drawn.put(hud.id, bounds);
                        }
                    });
                }
            }
        }
        PvpModules.Crosshair crosshair = frax.modules.get(PvpModules.Crosshair.class);
        if (Hooks.replaceCrosshair() && frax.state.firstPerson && !frax.game.screenOpen()) {
            crosshair.guard(() -> crosshair.draw(c, c.width() / 2, c.height() / 2));
            // Replaces vanilla's indicator, which is drawn together with its crosshair.
            if (frax.state.crosshairIndicator && frax.state.attackStrength < 1) {
                int x = c.width() / 2 - 8;
                int y = c.height() / 2 + 14;
                c.fill(x, y, x + 16, y + 2, 0x80000000);
                c.fill(x, y, x + (int) (16 * frax.state.attackStrength), y + 2, 0xFFFFFFFF);
            }
        }
        if (frax.benchmark.running()) {
            double progress = frax.benchmark.progress(System.nanoTime());
            int w = 160;
            int x = (c.width() - w) / 2;
            c.fill(x, 40, x + w, 62, 0xC0000000);
            Draw.centered(c, "FRAX benchmark running...", c.width() / 2, 43, 0xFFFFFFFF);
            c.fill(x + 6, 55, x + w - 6, 58, 0xFF303030);
            c.fill(x + 6, 55, x + 6 + (int) ((w - 12) * progress), 58, 0xFFFFFFFF);
        }
    }

    /** Draws one element at its placement; returns its on-screen bounds. */
    public int[] draw(Canvas c, HudModule hud, Placement p, boolean preview) {
        if (!hud.hasContent(preview)) {
            return null;
        }
        int w = Math.round(hud.width(c, preview) * p.scale);
        int h = Math.round(hud.height(c, preview) * p.scale);
        int x = p.x(c.width(), w);
        int y = p.y(c.height(), h);
        c.push();
        c.translate(x, y);
        c.scale(p.scale);
        try {
            hud.draw(c, p, preview);
        } finally {
            c.pop();
        }
        return new int[]{x, y, w, h};
    }
}
