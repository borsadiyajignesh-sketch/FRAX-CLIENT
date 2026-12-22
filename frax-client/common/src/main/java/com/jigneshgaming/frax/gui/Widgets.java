package com.jigneshgaming.frax.gui;

import com.jigneshgaming.frax.platform.Canvas;
import com.jigneshgaming.frax.util.Keys;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** The small widget set every FRAX screen is built from. */
public final class Widgets {
    private Widgets() {
    }

    public static class Button extends Widget {
        private final Supplier<String> label;
        private final Runnable action;
        public boolean primary;
        public boolean selected;
        public BooleanSupplier enabled = () -> true;

        public Button(int x, int y, int w, int h, String label, Runnable action) {
            this(x, y, w, h, () -> label, action);
        }

        public Button(int x, int y, int w, int h, Supplier<String> label, Runnable action) {
            super(x, y, w, h);
            this.label = label;
            this.action = action;
        }

        public Button primary() {
            this.primary = true;
            return this;
        }

        public Button selected(boolean value) {
            this.selected = value;
            return this;
        }

        @Override
        public void render(Canvas c, Theme t, int mx, int my) {
            boolean on = enabled.getAsBoolean();
            boolean hover = on && contains(mx, my);
            boolean inverted = primary || selected;
            int fill = inverted ? t.accent() : hover ? t.panelHover() : t.panel();
            Draw.panel(c, x, y, w, h, fill, inverted ? t.accent() : hover ? t.muted() : t.border());
            int color = !on ? t.muted() : inverted ? t.onAccent() : t.text();
            String s = Draw.ellipsize(c, label.get(), w - 6);
            Draw.centered(c, s, x + w / 2, y + (h - 8) / 2, color);
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            if (button != 0 || !enabled.getAsBoolean()) {
                return false;
            }
            action.run();
            return true;
        }
    }

    public static class Toggle extends Widget {
        private final BooleanSupplier getter;
        private final Consumer<Boolean> setter;

        public Toggle(int x, int y, BooleanSupplier getter, Consumer<Boolean> setter) {
            super(x, y, 22, 11);
            this.getter = getter;
            this.setter = setter;
        }

        @Override
        public void render(Canvas c, Theme t, int mx, int my) {
            boolean on = getter.getAsBoolean();
            Draw.panel(c, x, y, w, h, on ? t.accent() : t.panel(), on ? t.accent() : t.muted());
            int knob = on ? x + w - 10 : x + 2;
            c.fill(knob, y + 2, knob + 8, y + h - 2, on ? t.onAccent() : t.muted());
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            if (button != 0) {
                return false;
            }
            setter.accept(!getter.getAsBoolean());
            return true;
        }
    }

    public static class Slider extends Widget {
        private final String label;
        private final double min;
        private final double max;
        private final double step;
        private final DoubleSupplier getter;
        private final DoubleConsumer setter;

        public Slider(int x, int y, int w, String label, double min, double max, double step,
                      DoubleSupplier getter, DoubleConsumer setter) {
            super(x, y, w, 18);
            this.label = label;
            this.min = min;
            this.max = max;
            this.step = step;
            this.getter = getter;
            this.setter = setter;
        }

        private String format(double v) {
            return step >= 1 ? Integer.toString((int) Math.round(v)) : String.format(java.util.Locale.ROOT, "%.2f", v);
        }

        @Override
        public void render(Canvas c, Theme t, int mx, int my) {
            double v = getter.getAsDouble();
            c.text(Draw.ellipsize(c, label, w - 40), x, y, t.text(), false);
            Draw.right(c, format(v), x + w, y, t.muted());
            int trackY = y + 13;
            c.fill(x, trackY, x + w, trackY + 2, t.border());
            int pos = (int) Math.round((v - min) / (max - min) * (w - 4));
            pos = Math.max(0, Math.min(w - 4, pos));
            c.fill(x, trackY, x + pos + 2, trackY + 2, t.accent());
            c.fill(x + pos, trackY - 3, x + pos + 4, trackY + 5, t.accent());
        }

        private void apply(double mx) {
            double ratio = Math.max(0, Math.min(1, (mx - x - 2) / (w - 4)));
            double v = min + ratio * (max - min);
            v = Math.round((v - min) / step) * step + min;
            v = Math.max(min, Math.min(max, v));
            if (v != getter.getAsDouble()) {
                setter.accept(v);
            }
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            if (button != 0) {
                return false;
            }
            apply(mx);
            return true;
        }

        @Override
        public void mouseDragged(double mx, double my) {
            apply(mx);
        }
    }

    /** A labelled button cycling through a fixed set of choices. */
    public static class Cycle extends Button {
        public Cycle(int x, int y, int w, int h, Supplier<String> label, Runnable next) {
            super(x, y, w, h, label, next);
        }
    }

    public static class TextInput extends Widget {
        private final StringBuilder value = new StringBuilder();
        private final String placeholder;
        private final int maxLength;
        private int cursor;
        private long frame;
        public Consumer<String> onChange = s -> {
        };
        public Consumer<String> onSubmit;
        public Supplier<String> clipboard = () -> "";
        public Consumer<String> copy = s -> {
        };
        public boolean secret;
        /** Set to keep focus across screen rebuilds. */
        public String id;

        public TextInput(int x, int y, int w, String initial, String placeholder, int maxLength) {
            super(x, y, w, 16);
            this.placeholder = placeholder;
            this.maxLength = maxLength;
            value.append(initial == null ? "" : initial);
            cursor = value.length();
        }

        public String value() {
            return value.toString();
        }

        public void setValue(String s) {
            value.setLength(0);
            value.append(s, 0, Math.min(s.length(), maxLength));
            cursor = value.length();
            onChange.accept(value());
        }

        @Override
        public void render(Canvas c, Theme t, int mx, int my) {
            frame++;
            Draw.panel(c, x, y, w, h, t.panel(), focused ? t.accent() : t.border());
            String shown = secret ? "*".repeat(value.length()) : value();
            int avail = w - 10;
            if (shown.isEmpty() && !focused) {
                c.text(Draw.ellipsize(c, placeholder, avail), x + 5, y + 4, t.muted(), false);
                return;
            }
            int start = 0;
            while (start < cursor && c.textWidth(shown.substring(start, cursor)) > avail) {
                start++;
            }
            int end = shown.length();
            while (end > cursor && c.textWidth(shown.substring(start, end)) > avail) {
                end--;
            }
            c.text(shown.substring(start, end), x + 5, y + 4, t.text(), false);
            if (focused && (frame / 20) % 2 == 0) {
                int cx = x + 5 + c.textWidth(shown.substring(start, cursor));
                c.fill(cx, y + 3, cx + 1, y + h - 3, t.accent());
            }
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            cursor = value.length();
            return true;
        }

        private void insert(String s) {
            StringBuilder clean = new StringBuilder();
            for (char ch : s.toCharArray()) {
                if (ch >= 32 && ch != 127) {
                    clean.append(ch);
                }
            }
            int room = maxLength - value.length();
            String add = clean.length() > room ? clean.substring(0, Math.max(0, room)) : clean.toString();
            value.insert(cursor, add);
            cursor += add.length();
            onChange.accept(value());
        }

        @Override
        public boolean charTyped(char ch) {
            if (!focused) {
                return false;
            }
            insert(String.valueOf(ch));
            return true;
        }

        @Override
        public boolean keyPressed(int key, int modifiers) {
            if (!focused) {
                return false;
            }
            boolean ctrl = (modifiers & (Keys.MOD_CONTROL | Keys.MOD_SUPER)) != 0;
            if (ctrl && key == Keys.V) {
                insert(clipboard.get());
            } else if (ctrl && key == Keys.C) {
                copy.accept(value());
            } else if (ctrl && key == Keys.A) {
                value.setLength(0);
                cursor = 0;
                onChange.accept("");
            } else if (key == Keys.BACKSPACE && cursor > 0) {
                value.deleteCharAt(--cursor);
                onChange.accept(value());
            } else if (key == Keys.DELETE && cursor < value.length()) {
                value.deleteCharAt(cursor);
                onChange.accept(value());
            } else if (key == Keys.LEFT) {
                cursor = Math.max(0, cursor - 1);
            } else if (key == Keys.RIGHT) {
                cursor = Math.min(value.length(), cursor + 1);
            } else if (key == Keys.HOME) {
                cursor = 0;
            } else if (key == Keys.END) {
                cursor = value.length();
            } else if ((key == Keys.ENTER || key == Keys.KP_ENTER) && onSubmit != null) {
                onSubmit.accept(value());
            } else {
                return key != Keys.ESCAPE;
            }
            return true;
        }
    }

    /** Button that captures the next key press; Escape clears the binding. */
    public static class KeyCapture extends Widget {
        private final IntSupplier getter;
        private final IntConsumer setter;
        private boolean listening;

        public KeyCapture(int x, int y, int w, IntSupplier getter, IntConsumer setter) {
            super(x, y, w, 14);
            this.getter = getter;
            this.setter = setter;
        }

        @Override
        public void render(Canvas c, Theme t, int mx, int my) {
            Draw.panel(c, x, y, w, h, contains(mx, my) ? t.panelHover() : t.panel(), listening ? t.accent() : t.border());
            String s = listening ? "Press a key..." : Keys.name(getter.getAsInt());
            Draw.centered(c, Draw.ellipsize(c, s, w - 4), x + w / 2, y + 3, t.text());
            if (!focused) {
                listening = false;
            }
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            listening = !listening;
            return true;
        }

        @Override
        public boolean keyPressed(int key, int modifiers) {
            if (!listening) {
                return false;
            }
            setter.accept(key == Keys.ESCAPE ? Keys.NONE : key);
            listening = false;
            return true;
        }
    }

    /** Row of preset colour swatches. */
    public static class Swatches extends Widget {
        public static final int[] COLORS = {
                0xFFFFFFFF, 0xFFBDBDBD, 0xFF757575, 0xFF000000, 0xFFFF5555, 0xFFFFAA00,
                0xFFFFFF55, 0xFF55FF55, 0xFF55FFFF, 0xFF5599FF, 0xFFAA55FF, 0xFFFF55FF,
        };
        private final IntSupplier getter;
        private final IntConsumer setter;

        public Swatches(int x, int y, IntSupplier getter, IntConsumer setter) {
            super(x, y, COLORS.length * 11, 11);
            this.getter = getter;
            this.setter = setter;
        }

        @Override
        public void render(Canvas c, Theme t, int mx, int my) {
            int current = getter.getAsInt() | 0xFF000000;
            for (int i = 0; i < COLORS.length; i++) {
                int sx = x + i * 11;
                c.fill(sx, y, sx + 10, y + 10, COLORS[i]);
                Draw.border(c, sx, y, 10, 10, current == COLORS[i] ? t.accent() : t.border());
                if (current == COLORS[i]) {
                    Draw.border(c, sx + 2, y + 2, 6, 6, t.muted());
                }
            }
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            int i = (int) ((mx - x) / 11);
            if (i < 0 || i >= COLORS.length) {
                return false;
            }
            setter.accept((getter.getAsInt() & 0xFF000000) | (COLORS[i] & 0x00FFFFFF));
            return true;
        }
    }

    /** Non-interactive text row used inside lists. */
    public static class Label extends Widget {
        private final Supplier<String> text;
        public boolean muted;

        public Label(int x, int y, int w, Supplier<String> text) {
            super(x, y, w, 10);
            this.text = text;
        }

        public Label muted() {
            muted = true;
            return this;
        }

        @Override
        public void render(Canvas c, Theme t, int mx, int my) {
            c.text(Draw.ellipsize(c, text.get(), w), x, y + 1, muted ? t.muted() : t.text(), false);
        }
    }
}
