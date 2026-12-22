package com.jigneshgaming.frax.module;

import com.jigneshgaming.frax.hud.Anchor;
import com.jigneshgaming.frax.hud.Placement;
import com.jigneshgaming.frax.platform.Canvas;

/** A module that draws a movable, resizable element on the HUD. */
public abstract class HudModule extends Module {
    public final Placement defaultPlacement;

    protected HudModule(String id, String name, String description, boolean defaultEnabled,
                        Anchor anchor, int dx, int dy) {
        this(id, name, description, Category.HUD, defaultEnabled, anchor, dx, dy);
    }

    protected HudModule(String id, String name, String description, Category category, boolean defaultEnabled,
                        Anchor anchor, int dx, int dy) {
        super(id, name, description, category, defaultEnabled);
        this.defaultPlacement = new Placement(anchor, dx, dy);
    }

    /** Whether there is anything to show right now. The editor passes preview=true. */
    public boolean hasContent(boolean preview) {
        return true;
    }

    public abstract int width(Canvas c, boolean preview);

    public abstract int height(Canvas c, boolean preview);

    /** Draws at the origin; the caller applies position and scale. */
    public abstract void draw(Canvas c, Placement style, boolean preview);
}
