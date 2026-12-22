package com.jigneshgaming.frax.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.List;
import java.util.Objects;

/**
 * A validated, persisted module setting. Values read from disk are clamped or
 * rejected so a hand-edited or corrupted config can never break the client.
 */
public abstract class Setting<T> {
    public final String id;
    public final String name;
    protected final T defaultValue;
    private T value;
    private Runnable onChange = () -> {
    };

    protected Setting(String id, String name, T defaultValue) {
        this.id = id;
        this.name = name;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public T get() {
        return value;
    }

    public void set(T next) {
        T clean = sanitize(next);
        if (clean != null && !Objects.equals(clean, value)) {
            value = clean;
            onChange.run();
        }
    }

    public void reset() {
        set(defaultValue);
    }

    public T defaultValue() {
        return defaultValue;
    }

    public Setting<T> onChange(Runnable r) {
        this.onChange = r;
        return this;
    }

    protected abstract T sanitize(T v);

    public abstract JsonElement save();

    /** Applies a stored value; returns false if it had the wrong type. */
    public abstract boolean load(JsonElement json);

    public static final class Bool extends Setting<Boolean> {
        public Bool(String id, String name, boolean def) {
            super(id, name, def);
        }

        @Override
        protected Boolean sanitize(Boolean v) {
            return v;
        }

        @Override
        public JsonElement save() {
            return new JsonPrimitive(get());
        }

        @Override
        public boolean load(JsonElement json) {
            if (!json.isJsonPrimitive() || !json.getAsJsonPrimitive().isBoolean()) {
                return false;
            }
            set(json.getAsBoolean());
            return true;
        }
    }

    public static final class Num extends Setting<Double> {
        public final double min;
        public final double max;
        public final double step;

        public Num(String id, String name, double def, double min, double max, double step) {
            super(id, name, def);
            this.min = min;
            this.max = max;
            this.step = step;
        }

        public int asInt() {
            return (int) Math.round(get());
        }

        @Override
        protected Double sanitize(Double v) {
            if (v == null || v.isNaN() || v.isInfinite()) {
                return null;
            }
            double stepped = Math.round((v - min) / step) * step + min;
            return Math.max(min, Math.min(max, Math.round(stepped * 1000) / 1000.0));
        }

        @Override
        public JsonElement save() {
            return new JsonPrimitive(get());
        }

        @Override
        public boolean load(JsonElement json) {
            if (!json.isJsonPrimitive() || !json.getAsJsonPrimitive().isNumber()) {
                return false;
            }
            set(json.getAsDouble());
            return true;
        }
    }

    public static final class Choice extends Setting<String> {
        public final List<String> options;

        public Choice(String id, String name, String def, String... options) {
            super(id, name, def);
            this.options = List.of(options);
        }

        public void next() {
            set(options.get((options.indexOf(get()) + 1) % options.size()));
        }

        public int index() {
            return options.indexOf(get());
        }

        @Override
        protected String sanitize(String v) {
            return options.contains(v) ? v : null;
        }

        @Override
        public JsonElement save() {
            return new JsonPrimitive(get());
        }

        @Override
        public boolean load(JsonElement json) {
            if (!json.isJsonPrimitive() || !options.contains(json.getAsString())) {
                return false;
            }
            set(json.getAsString());
            return true;
        }
    }

    public static final class Color extends Setting<Integer> {
        public Color(String id, String name, int argb) {
            super(id, name, argb);
        }

        @Override
        protected Integer sanitize(Integer v) {
            return v;
        }

        @Override
        public JsonElement save() {
            return new JsonPrimitive(String.format("#%08X", get()));
        }

        @Override
        public boolean load(JsonElement json) {
            if (!json.isJsonPrimitive()) {
                return false;
            }
            Integer parsed = parseColor(json.getAsString());
            if (parsed == null) {
                return false;
            }
            set(parsed);
            return true;
        }

        public static Integer parseColor(String s) {
            String hex = s.startsWith("#") ? s.substring(1) : s;
            if (!hex.matches("[0-9a-fA-F]{6}|[0-9a-fA-F]{8}")) {
                return null;
            }
            long v = Long.parseLong(hex, 16);
            return (int) (hex.length() == 6 ? v | 0xFF000000L : v);
        }
    }

    public static final class Text extends Setting<String> {
        public final int maxLength;

        public Text(String id, String name, String def, int maxLength) {
            super(id, name, def);
            this.maxLength = maxLength;
        }

        @Override
        protected String sanitize(String v) {
            if (v == null) {
                return null;
            }
            return v.length() > maxLength ? v.substring(0, maxLength) : v;
        }

        @Override
        public JsonElement save() {
            return new JsonPrimitive(get());
        }

        @Override
        public boolean load(JsonElement json) {
            if (!json.isJsonPrimitive()) {
                return false;
            }
            set(json.getAsString());
            return true;
        }
    }

    public static final class Key extends Setting<Integer> {
        public Key(String id, String name, int def) {
            super(id, name, def);
        }

        @Override
        protected Integer sanitize(Integer v) {
            return v != null && (v == -1 || (v >= 32 && v <= 348)) ? v : null;
        }

        @Override
        public JsonElement save() {
            return new JsonPrimitive(get());
        }

        @Override
        public boolean load(JsonElement json) {
            if (!json.isJsonPrimitive() || !json.getAsJsonPrimitive().isNumber()) {
                return false;
            }
            int v = json.getAsInt();
            if (sanitize(v) == null) {
                return false;
            }
            set(v);
            return true;
        }
    }
}
