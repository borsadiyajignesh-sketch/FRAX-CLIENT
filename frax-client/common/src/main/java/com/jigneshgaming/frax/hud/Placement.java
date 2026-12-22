package com.jigneshgaming.frax.hud;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.jigneshgaming.frax.module.Setting;

/** Where and how one HUD element is drawn in one layout. */
public final class Placement {
    public Anchor anchor;
    public int dx;
    public int dy;
    public float scale = 1f;
    public float opacity = 1f;
    public int color = 0xFFFFFFFF;
    public boolean background = true;
    public boolean visible = true;

    public Placement(Anchor anchor, int dx, int dy) {
        this.anchor = anchor;
        this.dx = dx;
        this.dy = dy;
    }

    public Placement copy() {
        Placement p = new Placement(anchor, dx, dy);
        p.scale = scale;
        p.opacity = opacity;
        p.color = color;
        p.background = background;
        p.visible = visible;
        return p;
    }

    /** Top-left corner for an element of the given size, kept on screen. */
    public int x(int screenWidth, int width) {
        int x = Math.round(anchor.fx * (screenWidth - width)) + dx;
        return Math.max(0, Math.min(Math.max(0, screenWidth - width), x));
    }

    public int y(int screenHeight, int height) {
        int y = Math.round(anchor.fy * (screenHeight - height)) + dy;
        return Math.max(0, Math.min(Math.max(0, screenHeight - height), y));
    }

    /** Re-anchors so the element's top-left is at (x, y). */
    public void moveTo(int x, int y, int width, int height, int screenWidth, int screenHeight) {
        x = Math.max(0, Math.min(screenWidth - width, x));
        y = Math.max(0, Math.min(screenHeight - height, y));
        anchor = Anchor.nearest(x + width / 2.0, y + height / 2.0, screenWidth, screenHeight);
        dx = x - Math.round(anchor.fx * (screenWidth - width));
        dy = y - Math.round(anchor.fy * (screenHeight - height));
    }

    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("anchor", anchor.name());
        o.addProperty("x", dx);
        o.addProperty("y", dy);
        o.addProperty("scale", scale);
        o.addProperty("opacity", opacity);
        o.addProperty("color", String.format("#%08X", color));
        o.addProperty("background", background);
        o.addProperty("visible", visible);
        return o;
    }

    /** Reads a stored placement, keeping the defaults for anything invalid. */
    public static Placement fromJson(JsonElement json, Placement defaults) {
        Placement p = defaults.copy();
        if (json == null || !json.isJsonObject()) {
            return p;
        }
        JsonObject o = json.getAsJsonObject();
        try {
            if (o.has("anchor")) {
                p.anchor = Anchor.valueOf(o.get("anchor").getAsString());
            }
            if (o.has("x")) {
                p.dx = clamp(o.get("x").getAsInt(), -4000, 4000);
            }
            if (o.has("y")) {
                p.dy = clamp(o.get("y").getAsInt(), -4000, 4000);
            }
            if (o.has("scale")) {
                p.scale = clamp(o.get("scale").getAsFloat(), 0.5f, 3f);
            }
            if (o.has("opacity")) {
                p.opacity = clamp(o.get("opacity").getAsFloat(), 0.1f, 1f);
            }
            if (o.has("color")) {
                Integer c = Setting.Color.parseColor(o.get("color").getAsString());
                p.color = c != null ? c : p.color;
            }
            if (o.has("background")) {
                p.background = o.get("background").getAsBoolean();
            }
            if (o.has("visible")) {
                p.visible = o.get("visible").getAsBoolean();
            }
        } catch (RuntimeException e) {
            return defaults.copy();
        }
        return p;
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static float clamp(float v, float min, float max) {
        return Float.isNaN(v) ? min : Math.max(min, Math.min(max, v));
    }
}
