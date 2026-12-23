package com.jigneshgaming.frax.modules;

import com.jigneshgaming.frax.gui.Draw;
import com.jigneshgaming.frax.hud.Anchor;
import com.jigneshgaming.frax.module.Category;
import com.jigneshgaming.frax.module.Module;
import com.jigneshgaming.frax.module.Setting;
import com.jigneshgaming.frax.module.TextHudModule;
import com.jigneshgaming.frax.platform.Canvas;
import com.jigneshgaming.frax.platform.Option;
import com.jigneshgaming.frax.util.Keys;
import java.util.List;

public final class PvpModules {
    private PvpModules() {
    }

    /** Uses the vanilla toggle option so it behaves exactly like the game expects. */
    public static class ToggleSprint extends TextHudModule {
        public ToggleSprint() {
            super("toggle_sprint", "Toggle Sprint", "Press sprint once to keep sprinting.", Category.PVP, false,
                    Anchor.BOTTOM_LEFT, 4, -4);
        }

        @Override
        protected void onEnable() {
            frax.game.options().set(Option.TOGGLE_SPRINT, 1);
        }

        @Override
        protected void onDisable() {
            frax.game.options().set(Option.TOGGLE_SPRINT, 0);
        }

        @Override
        protected List<String> lines(boolean preview) {
            return frax.state.sprinting || preview ? List.of("[Sprinting]") : List.of();
        }
    }

    public static class ToggleSneak extends TextHudModule {
        public ToggleSneak() {
            super("toggle_sneak", "Toggle Sneak", "Press sneak once to stay sneaking.", Category.PVP, false,
                    Anchor.BOTTOM_LEFT, 4, -18);
        }

        @Override
        protected void onEnable() {
            frax.game.options().set(Option.TOGGLE_SNEAK, 1);
        }

        @Override
        protected void onDisable() {
            frax.game.options().set(Option.TOGGLE_SNEAK, 0);
        }

        @Override
        protected List<String> lines(boolean preview) {
            return frax.state.sneaking || preview ? List.of("[Sneaking]") : List.of();
        }
    }

    public static class Zoom extends Module {
        public final Setting.Key key = add(new Setting.Key("key", "Zoom key", Keys.C));
        private final Setting.Num factor = add(new Setting.Num("factor", "Zoom factor", 4, 1.5, 10, 0.5));
        private final Setting.Bool smooth = add(new Setting.Bool("smooth", "Smooth zoom", true));
        private final Setting.Bool scroll = add(new Setting.Bool("scroll", "Scroll wheel adjusts zoom", true));
        private boolean active;
        private double target = 1;
        private double current = 1;
        private double scrolled;
        private long lastNanos;

        public Zoom() {
            super("zoom", "Zoom", "Hold a key to zoom in.", Category.PVP, true);
        }

        public boolean active() {
            return active;
        }

        public void setActive(boolean value) {
            if (value && !active) {
                scrolled = 0;
            }
            active = value && enabled();
        }

        /** Returns true when the scroll was used for zoom instead of the hotbar. */
        public boolean onScroll(double amount) {
            if (!active || !scroll.get()) {
                return false;
            }
            scrolled = Math.max(1.5 - factor.get(), Math.min(40 - factor.get(), scrolled + amount));
            return true;
        }

        /** Divisor applied to the field of view, updated once per frame. */
        public double zoomLevel(long now) {
            target = active && enabled() ? factor.get() + scrolled : 1;
            double seconds = lastNanos == 0 ? 0 : Math.min(0.1, (now - lastNanos) / 1e9);
            lastNanos = now;
            if (!smooth.get()) {
                current = target;
            } else {
                current += (target - current) * Math.min(1, seconds * 14);
                if (Math.abs(target - current) < 0.01) {
                    current = target;
                }
            }
            return current;
        }

        public double currentLevel() {
            return current;
        }

        @Override
        protected void onDisable() {
            active = false;
            current = 1;
        }

        @Override
        public String note() {
            return "Default key: C.";
        }
    }

    public static class Freelook extends Module {
        public final Setting.Key key = add(new Setting.Key("key", "Freelook key", Keys.V));
        private boolean active;
        private int previousPerspective;
        private float yaw;
        private float pitch;

        public Freelook() {
            super("freelook", "Freelook", "Hold a key to look around without turning.", Category.PVP, false);
        }

        public boolean active() {
            return active;
        }

        public float yaw() {
            return yaw;
        }

        public float pitch() {
            return pitch;
        }

        public void setActive(boolean value) {
            value = value && enabled() && frax.state.inWorld;
            if (value == active) {
                return;
            }
            active = value;
            if (value) {
                previousPerspective = frax.game.perspective();
                yaw = frax.state.yaw;
                pitch = frax.state.pitch;
                frax.game.setPerspective(1);
            } else {
                frax.game.setPerspective(previousPerspective);
            }
        }

        /** Mouse movement while active, in the units of {@code Entity.turn}. */
        public void turn(double dx, double dy) {
            yaw += (float) (dx * 0.15);
            pitch = (float) Math.max(-90, Math.min(90, pitch + dy * 0.15));
        }

        @Override
        protected void onDisable() {
            if (active) {
                active = false;
                frax.game.setPerspective(previousPerspective);
            }
        }

        @Override
        public String note() {
            return "Default key: V. Some servers forbid freelook; check their rules.";
        }
    }

    public static class FovChanger extends Module {
        private final Setting.Num fov = add(new Setting.Num("fov", "Field of view", 90, 30, 130, 1));
        private final Setting.Bool steady = add(new Setting.Bool("steady", "No sprint/speed FOV effects", true));
        private double previousEffects = 1;

        public FovChanger() {
            super("fov_changer", "FOV Changer", "Set any FOV from 30 to 130.", Category.PVP, false);
            steady.onChange(() -> {
                if (enabled()) {
                    applyEffects();
                }
            });
        }

        private void applyEffects() {
            frax.game.options().set(Option.FOV_EFFECTS, steady.get() ? 0 : previousEffects);
        }

        @Override
        protected void onEnable() {
            double v = frax.game.options().get(Option.FOV_EFFECTS);
            previousEffects = Double.isNaN(v) || v == 0 ? 1 : v;
            applyEffects();
        }

        @Override
        protected void onDisable() {
            frax.game.options().set(Option.FOV_EFFECTS, previousEffects);
        }

        /** Scale applied to the computed field of view. */
        public double multiplier() {
            double base = frax.game.options().get(Option.FOV);
            return Double.isNaN(base) || base <= 0 ? 1 : fov.get() / base;
        }
    }

    public static class Crosshair extends Module {
        private final Setting.Choice style = add(new Setting.Choice("style", "Style", "cross",
                "cross", "dot", "circle", "square", "t"));
        private final Setting.Num size = add(new Setting.Num("size", "Length", 4, 1, 12, 1));
        private final Setting.Num gap = add(new Setting.Num("gap", "Gap", 2, 0, 8, 1));
        private final Setting.Num thickness = add(new Setting.Num("thickness", "Thickness", 1, 1, 4, 1));
        private final Setting.Bool outline = add(new Setting.Bool("outline", "Outline", true));
        private final Setting.Bool dot = add(new Setting.Bool("centerDot", "Center dot", false));
        private final Setting.Color color = add(new Setting.Color("color", "Color", 0xFFFFFFFF));

        public Crosshair() {
            super("crosshair", "Crosshair Customizer", "Replace the crosshair with your own design.", Category.PVP, false);
        }

        public void draw(Canvas c, int cx, int cy) {
            int col = color.get();
            int t = thickness.asInt();
            int g = gap.asInt();
            int len = size.asInt();
            int half = t / 2;
            switch (style.get()) {
                case "dot" -> box(c, cx - half - 1, cy - half - 1, t + 2, t + 2, col);
                case "circle" -> {
                    int r = g + len;
                    for (int a = 0; a < 360; a += 6) {
                        int x = cx + (int) Math.round(Math.cos(Math.toRadians(a)) * r);
                        int y = cy + (int) Math.round(Math.sin(Math.toRadians(a)) * r);
                        c.fill(x, y, x + 1, y + 1, col);
                    }
                }
                case "square" -> {
                    int r = g + len / 2 + 1;
                    box(c, cx - r, cy - r, r * 2 + 1, t, col);
                    box(c, cx - r, cy + r - t + 1, r * 2 + 1, t, col);
                    box(c, cx - r, cy - r + t, t, r * 2 + 1 - 2 * t, col);
                    box(c, cx + r - t + 1, cy - r + t, t, r * 2 + 1 - 2 * t, col);
                }
                default -> {
                    box(c, cx - g - len - half, cy - half, len, t, col);
                    box(c, cx + g + t - half, cy - half, len, t, col);
                    box(c, cx - half, cy + g + t - half, t, len, col);
                    if (!style.get().equals("t")) {
                        box(c, cx - half, cy - g - len - half, t, len, col);
                    }
                }
            }
            if (dot.get() && !style.get().equals("dot")) {
                box(c, cx - half, cy - half, t, t, col);
            }
        }

        private void box(Canvas c, int x, int y, int w, int h, int col) {
            if (outline.get()) {
                Draw.border(c, x - 1, y - 1, w + 2, h + 2, Draw.withAlpha(0xFF000000, 0.6f));
            }
            c.fill(x, y, x + w, y + h, col);
        }
    }

    public static class HitColor extends Module {
        private final Setting.Color color = add(new Setting.Color("color", "Hurt overlay color", 0xFFFF0000));
        private final Setting.Num strength = add(new Setting.Num("strength", "Strength %", 40, 10, 100, 5));

        public HitColor() {
            super("hit_color", "Hit Color", "Change the flash on damaged mobs and players.", Category.PVP, false);
        }

        /**
         * Texel for the hurt rows of the entity overlay texture. Its alpha is how
         * much of the entity's own colour is kept; {@code null} gives vanilla red.
         */
        public static int overlayTexel(Integer tint) {
            if (tint == null) {
                return 0xB2FF0000;
            }
            return ((255 - (tint >>> 24)) << 24) | (tint & 0x00FFFFFF);
        }

        /** ARGB of the hurt tint: alpha is how much colour is mixed in (vanilla: red at about 30%). */
        public int overlayColor() {
            int alpha = (int) Math.round(strength.get() * 2.55);
            return (alpha << 24) | (color.get() & 0x00FFFFFF);
        }
    }

    public static class BossBar extends Module {
        public final Setting.Bool hide = add(new Setting.Bool("hide", "Hide boss bars", false));
        public final Setting.Num scale = add(new Setting.Num("scale", "Scale", 1, 0.5, 1.5, 0.05));
        public final Setting.Num offset = add(new Setting.Num("offset", "Move down (px)", 0, 0, 120, 2));

        public BossBar() {
            super("boss_bar", "Boss Bar Customizer", "Hide, scale or move boss bars.", Category.PVP, false);
        }
    }

    public static class Scoreboard extends Module {
        public final Setting.Bool hide = add(new Setting.Bool("hide", "Hide sidebar", false));
        public final Setting.Num scale = add(new Setting.Num("scale", "Scale", 1, 0.5, 1.5, 0.05));
        public final Setting.Num offset = add(new Setting.Num("offset", "Move down (px)", 0, -100, 100, 2));

        public Scoreboard() {
            super("scoreboard", "Scoreboard Customizer", "Hide, scale or move the sidebar.", Category.PVP, false);
        }
    }
}
