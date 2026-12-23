package com.jigneshgaming.frax.modules;

import com.jigneshgaming.frax.gui.Draw;
import com.jigneshgaming.frax.hud.Anchor;
import com.jigneshgaming.frax.hud.Placement;
import com.jigneshgaming.frax.module.Category;
import com.jigneshgaming.frax.module.HudModule;
import com.jigneshgaming.frax.module.Setting;
import com.jigneshgaming.frax.perf.FrameStats;
import com.jigneshgaming.frax.platform.Canvas;
import com.jigneshgaming.frax.platform.EffectView;
import com.jigneshgaming.frax.platform.ItemView;
import com.jigneshgaming.frax.util.Format;
import com.jigneshgaming.frax.util.Keys;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Graphical HUD elements. */
public final class VisualHuds {
    private VisualHuds() {
    }

    public static class Armor extends HudModule {
        private final Setting.Bool horizontal = add(new Setting.Bool("horizontal", "Horizontal layout", false));
        private final Setting.Bool hands = add(new Setting.Bool("hands", "Include held items", true));
        private final Setting.Choice durability = add(new Setting.Choice("durability", "Durability text",
                "number", "number", "percent", "none"));

        public Armor() {
            super("armor", "Armor Status", "Armor and held items with durability.", true, Anchor.BOTTOM_RIGHT, -4, -4);
        }

        private List<ItemView> items() {
            List<ItemView> items = new ArrayList<>(frax.game.armor());
            if (hands.get()) {
                ItemView main = frax.game.mainHand();
                if (main != null && main.damageable()) {
                    items.add(main);
                }
                ItemView off = frax.game.offHand();
                if (off != null) {
                    items.add(off);
                }
            }
            return items;
        }

        private String label(ItemView item) {
            if (!item.damageable()) {
                return item.count() > 1 ? "x" + item.count() : "";
            }
            return switch (durability.get()) {
                case "percent" -> (item.remaining() * 100 / item.maxDamage()) + "%";
                case "none" -> "";
                default -> Integer.toString(item.remaining());
            };
        }

        private static int durabilityColor(ItemView item, int base) {
            if (!item.damageable()) {
                return base;
            }
            double ratio = (double) item.remaining() / item.maxDamage();
            return ratio > 0.5 ? base : ratio > 0.2 ? 0xFFFFC857 : 0xFFFF5555;
        }

        @Override
        public boolean hasContent(boolean preview) {
            return preview || !items().isEmpty();
        }

        @Override
        public int width(Canvas c, boolean preview) {
            int n = Math.max(1, items().size());
            return horizontal.get() ? n * 40 : 18 + 30;
        }

        @Override
        public int height(Canvas c, boolean preview) {
            int n = Math.max(1, items().size());
            return horizontal.get() ? 26 : n * 18;
        }

        @Override
        public void draw(Canvas c, Placement style, boolean preview) {
            List<ItemView> items = items();
            int color = Draw.withAlpha(style.color, style.opacity);
            if (items.isEmpty()) {
                c.text("Armor", 2, 2, color, true);
                return;
            }
            for (int i = 0; i < items.size(); i++) {
                ItemView item = items.get(i);
                int x = horizontal.get() ? i * 40 : 0;
                int y = horizontal.get() ? 0 : i * 18;
                if (style.background) {
                    c.fill(x, y, x + 17, y + 17, Draw.withAlpha(0xFF000000, 0.35f * style.opacity));
                }
                c.item(item.stack(), x, y);
                String text = label(item);
                if (!text.isEmpty()) {
                    int tx = horizontal.get() ? x + 1 : x + 20;
                    int ty = horizontal.get() ? y + 17 : y + 5;
                    c.text(text, tx, ty, Draw.withAlpha(durabilityColor(item, color), style.opacity), true);
                }
            }
        }
    }

    public static class Potions extends HudModule {
        public Potions() {
            super("potions", "Potion Effects", "Active effects with time left.", true, Anchor.TOP_LEFT, 4, 160);
        }

        private List<EffectView> effects(boolean preview) {
            List<EffectView> list = frax.game.effects();
            if (list.isEmpty() && preview) {
                return List.of(new EffectView("Speed", 1, 20 * 90, true, 0xFF7CAFC6),
                        new EffectView("Strength", 0, 20 * 45, true, 0xFF932423));
            }
            return list;
        }

        private static String label(EffectView e) {
            String n = e.name();
            String level = Format.roman(e.amplifier());
            return (level.isEmpty() ? n : n + " " + level) + "  " + Format.effectTime(e.durationTicks());
        }

        @Override
        public boolean hasContent(boolean preview) {
            return !effects(preview).isEmpty();
        }

        @Override
        public int width(Canvas c, boolean preview) {
            return effects(preview).stream().mapToInt(e -> c.textWidth(label(e))).max().orElse(40) + 11;
        }

        @Override
        public int height(Canvas c, boolean preview) {
            return Math.max(1, effects(preview).size()) * 10 + 3;
        }

        @Override
        public void draw(Canvas c, Placement style, boolean preview) {
            List<EffectView> list = effects(preview);
            if (style.background) {
                c.fill(0, 0, width(c, preview), height(c, preview), Draw.withAlpha(0xFF000000, 0.45f * style.opacity));
            }
            for (int i = 0; i < list.size(); i++) {
                EffectView e = list.get(i);
                int y = 2 + i * 10;
                c.fill(2, y + 1, 5, y + 7, Draw.withAlpha(e.color() | 0xFF000000, style.opacity));
                boolean ending = e.durationTicks() >= 0 && e.durationTicks() < 200;
                int color = ending ? 0xFFFF8080 : style.color;
                c.text(label(e), 8, y, Draw.withAlpha(color, style.opacity), true);
            }
        }
    }

    public static class Keystrokes extends HudModule {
        private final Setting.Bool mouse = add(new Setting.Bool("mouse", "Show mouse buttons", true));
        private final Setting.Bool space = add(new Setting.Bool("space", "Show space bar", true));
        private final Setting.Bool cps = add(new Setting.Bool("cps", "CPS on mouse buttons", true));

        public Keystrokes() {
            super("keystrokes", "Keystrokes", "WASD, space and mouse buttons.", Category.PVP, false,
                    Anchor.BOTTOM_LEFT, 134, -56);
        }

        @Override
        public int width(Canvas c, boolean preview) {
            return 58;
        }

        @Override
        public int height(Canvas c, boolean preview) {
            return 38 + (mouse.get() ? 20 : 0) + (space.get() ? 12 : 0);
        }

        private void key(Canvas c, Placement style, int x, int y, int w, int h, String label, boolean down) {
            int bg = down ? Draw.withAlpha(style.color, 0.85f * style.opacity)
                    : Draw.withAlpha(0xFF000000, (style.background ? 0.5f : 0.15f) * style.opacity);
            c.fill(x, y, x + w, y + h, bg);
            int fg = down ? Draw.withAlpha(0xFF000000, style.opacity) : Draw.withAlpha(style.color, style.opacity);
            c.text(label, x + (w - c.textWidth(label)) / 2, y + (h - 7) / 2, fg, false);
        }

        @Override
        public void draw(Canvas c, Placement style, boolean preview) {
            boolean active = !frax.game.screenOpen();
            key(c, style, 20, 0, 18, 18, "W", active && frax.game.isKeyDown(Keys.W));
            key(c, style, 0, 20, 18, 18, "A", active && frax.game.isKeyDown(Keys.A));
            key(c, style, 20, 20, 18, 18, "S", active && frax.game.isKeyDown(Keys.S));
            key(c, style, 40, 20, 18, 18, "D", active && frax.game.isKeyDown(Keys.D));
            int y = 40;
            if (mouse.get()) {
                String left = cps.get() ? "L " + frax.clicks.left() : "LMB";
                String right = cps.get() ? "R " + frax.clicks.right() : "RMB";
                key(c, style, 0, y, 28, 18, left, active && frax.game.isMouseDown(0));
                key(c, style, 30, y, 28, 18, right, active && frax.game.isMouseDown(1));
                y += 20;
            }
            if (space.get()) {
                boolean down = active && frax.game.isKeyDown(Keys.SPACE);
                c.fill(0, y, 58, y + 10, down ? Draw.withAlpha(style.color, 0.85f * style.opacity)
                        : Draw.withAlpha(0xFF000000, 0.5f * style.opacity));
                c.fill(16, y + 4, 42, y + 6, Draw.withAlpha(down ? 0xFF000000 : style.color, style.opacity));
            }
        }
    }

    /** A sliding compass strip. */
    public static class Compass extends HudModule {
        private static final String[] LABELS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

        public Compass() {
            super("direction", "Direction HUD", "A compass bar showing where you face.", false, Anchor.TOP, 0, 22);
        }

        @Override
        public int width(Canvas c, boolean preview) {
            return 120;
        }

        @Override
        public int height(Canvas c, boolean preview) {
            return 18;
        }

        @Override
        public void draw(Canvas c, Placement style, boolean preview) {
            if (style.background) {
                c.fill(0, 0, 120, 18, Draw.withAlpha(0xFF000000, 0.45f * style.opacity));
            }
            float yaw = ((frax.state.yaw % 360) + 360) % 360;
            int color = Draw.withAlpha(style.color, style.opacity);
            // 1 pixel per 1.5 degrees: 180 degrees visible.
            for (int deg = 0; deg < 360; deg += 15) {
                float diff = ((deg - yaw + 540) % 360) - 180;
                int x = 60 + Math.round(diff / 1.5f);
                if (x < 6 || x > 113) {
                    continue;
                }
                if (deg % 45 == 0) {
                    String s = LABELS[deg / 45];
                    c.text(s, x - c.textWidth(s) / 2, 7, color, true);
                    c.fill(x, 2, x + 1, 5, color);
                } else {
                    c.fill(x, 2, x + 1, 4, Draw.withAlpha(style.color, 0.5f * style.opacity));
                }
            }
            c.fill(60, 0, 61, 3, 0xFFFF5555);
        }
    }

    public static class Performance extends HudModule {
        private final Setting.Bool graph = add(new Setting.Bool("graph", "Frame time graph", true));

        public Performance() {
            super("performance_hud", "FRAX Performance HUD", "FPS, frame-time lows, memory and a graph.",
                    Category.PERFORMANCE, false, Anchor.TOP_RIGHT, -80, 79);
        }

        @Override
        public int width(Canvas c, boolean preview) {
            return 124;
        }

        @Override
        public int height(Canvas c, boolean preview) {
            return graph.get() ? 58 : 34;
        }

        @Override
        public void draw(Canvas c, Placement style, boolean preview) {
            if (style.background) {
                c.fill(0, 0, 124, height(c, preview), Draw.withAlpha(0xFF000000, 0.55f * style.opacity));
            }
            int color = Draw.withAlpha(style.color, style.opacity);
            FrameStats.Summary s = frax.frames.window(5);
            Runtime rt = Runtime.getRuntime();
            long mem = (rt.totalMemory() - rt.freeMemory()) * 100 / Math.max(1, rt.maxMemory());
            c.text(String.format(Locale.ROOT, "FPS %d  avg %.0f", frax.state.fps, s.averageFps()), 3, 2, color, true);
            c.text(String.format(Locale.ROOT, "1%% low %.0f", s.onePercentLow()), 3, 12, color, true);
            c.text("Mem " + mem + "%  stutters " + s.stutters(), 3, 22, color, true);
            if (graph.get()) {
                long[] frames = frax.frames.recent(118);
                int base = 55;
                // 50 ms (20 FPS) fills the graph; green under 16.7 ms.
                for (int i = 0; i < frames.length; i++) {
                    double ms = frames[i] / 1e6;
                    int h = (int) Math.max(1, Math.min(22, ms * 22 / 50));
                    int col = ms <= 16.7 ? 0xFF8AF28A : ms <= 33.4 ? 0xFFFFC857 : 0xFFFF6B6B;
                    c.fill(3 + i, base - h, 4 + i, base, Draw.withAlpha(col, style.opacity));
                }
            }
        }
    }
}
