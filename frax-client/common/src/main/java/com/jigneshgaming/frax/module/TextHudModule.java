package com.jigneshgaming.frax.module;

import com.jigneshgaming.frax.gui.Draw;
import com.jigneshgaming.frax.hud.Anchor;
import com.jigneshgaming.frax.hud.Placement;
import com.jigneshgaming.frax.platform.Canvas;
import java.util.List;

/** HUD element made of text lines on an optional translucent panel. */
public abstract class TextHudModule extends HudModule {
    protected TextHudModule(String id, String name, String description, boolean defaultEnabled,
                            Anchor anchor, int dx, int dy) {
        super(id, name, description, defaultEnabled, anchor, dx, dy);
    }

    protected TextHudModule(String id, String name, String description, Category category, boolean defaultEnabled,
                            Anchor anchor, int dx, int dy) {
        super(id, name, description, category, defaultEnabled, anchor, dx, dy);
    }

    protected abstract List<String> lines(boolean preview);

    @Override
    public boolean hasContent(boolean preview) {
        return !lines(preview).isEmpty();
    }

    @Override
    public int width(Canvas c, boolean preview) {
        int w = 0;
        for (String s : lines(preview)) {
            w = Math.max(w, c.textWidth(s));
        }
        return w + 6;
    }

    @Override
    public int height(Canvas c, boolean preview) {
        return lines(preview).size() * 10 + 3;
    }

    @Override
    public void draw(Canvas c, Placement style, boolean preview) {
        List<String> text = lines(preview);
        if (style.background) {
            c.fill(0, 0, width(c, preview), height(c, preview), Draw.withAlpha(0xFF000000, 0.45f * style.opacity));
        }
        int color = Draw.withAlpha(style.color, style.opacity);
        for (int i = 0; i < text.size(); i++) {
            c.text(text.get(i), 3, 2 + i * 10, color, true);
        }
    }
}
