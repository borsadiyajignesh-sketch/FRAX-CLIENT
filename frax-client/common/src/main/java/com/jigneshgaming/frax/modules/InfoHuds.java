package com.jigneshgaming.frax.modules;

import com.jigneshgaming.frax.hud.Anchor;
import com.jigneshgaming.frax.module.Category;
import com.jigneshgaming.frax.module.Setting;
import com.jigneshgaming.frax.module.TextHudModule;
import com.jigneshgaming.frax.platform.GameState;
import com.jigneshgaming.frax.platform.ItemView;
import com.jigneshgaming.frax.util.Format;
import com.jigneshgaming.frax.util.Keys;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The text-only HUD elements. */
public final class InfoHuds {
    private InfoHuds() {
    }

    public static class Fps extends TextHudModule {
        private final Setting.Bool lows = add(new Setting.Bool("lows", "Show 1% low", false));

        public Fps() {
            super("fps", "FPS Counter", "Current frames per second.", true, Anchor.TOP_LEFT, 4, 4);
        }

        @Override
        protected List<String> lines(boolean preview) {
            String s = "FPS " + frax.state.fps;
            if (lows.get()) {
                s += " | 1% " + Math.round(frax.frames.window(10).onePercentLow());
            }
            return List.of(s);
        }
    }

    public static class Ping extends TextHudModule {
        public Ping() {
            super("ping", "Ping Display", "Latency to the server.", false, Anchor.TOP_LEFT, 54, 4);
        }

        @Override
        protected List<String> lines(boolean preview) {
            if (frax.state.ping >= 0 && !frax.state.singleplayer) {
                return List.of("Ping " + frax.state.ping + " ms");
            }
            return preview ? List.of("Ping 42 ms") : List.of();
        }
    }

    public static class Coordinates extends TextHudModule {
        private final Setting.Bool facing = add(new Setting.Bool("facing", "Show facing", true));
        private final Setting.Bool nether = add(new Setting.Bool("nether", "Show Nether/Overworld pair", false));

        public Coordinates() {
            super("coordinates", "Coordinates", "Your block position and facing.", true, Anchor.TOP_LEFT, 4, 18);
        }

        @Override
        protected List<String> lines(boolean preview) {
            GameState s = frax.state;
            List<String> out = new ArrayList<>();
            out.add(String.format(Locale.ROOT, "XYZ %d %d %d", floor(s.x), floor(s.y), floor(s.z)));
            if (facing.get()) {
                out.add("Facing " + Format.facing(s.yaw));
            }
            if (nether.get()) {
                if (s.dimension.endsWith("the_nether")) {
                    out.add("Overworld " + floor(s.x * 8) + " " + floor(s.z * 8));
                } else if (s.dimension.endsWith("overworld")) {
                    out.add("Nether " + floor(s.x / 8) + " " + floor(s.z / 8));
                }
            }
            return out;
        }

        private static int floor(double v) {
            return (int) Math.floor(v);
        }
    }

    public static class Cps extends TextHudModule {
        public Cps() {
            super("cps", "CPS Counter", "Left and right clicks per second.", Category.PVP, false,
                    Anchor.BOTTOM_LEFT, 4, -32);
        }

        @Override
        protected List<String> lines(boolean preview) {
            return List.of("CPS " + frax.clicks.left() + " | " + frax.clicks.right());
        }
    }

    public static class Memory extends TextHudModule {
        private final Setting.Num warn = add(new Setting.Num("warnAt", "Warn above %", 85, 60, 98, 1));

        public Memory() {
            super("memory", "Memory Monitor", "Java heap usage with a low-memory warning.",
                    Category.PERFORMANCE, false, Anchor.TOP_LEFT, 4, 122);
        }

        @Override
        protected List<String> lines(boolean preview) {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
            long max = rt.maxMemory() / (1024 * 1024);
            long percent = max == 0 ? 0 : used * 100 / max;
            List<String> out = new ArrayList<>();
            out.add("Mem " + used + "/" + max + " MB (" + percent + "%)");
            if (percent >= warn.asInt()) {
                out.add("Low memory!");
            }
            return out;
        }
    }

    public static class Biome extends TextHudModule {
        public Biome() {
            super("biome", "Biome Display", "The biome you are standing in.", Category.WORLD, false,
                    Anchor.TOP_LEFT, 4, 42);
        }

        @Override
        protected List<String> lines(boolean preview) {
            String b = frax.state.biome;
            return b.isEmpty() ? (preview ? List.of("Plains") : List.of()) : List.of(Format.title(b));
        }
    }

    public static class DayCounter extends TextHudModule {
        public DayCounter() {
            super("day_counter", "Day Counter", "In-game days passed.", Category.WORLD, false, Anchor.TOP_LEFT, 4, 56);
        }

        @Override
        protected List<String> lines(boolean preview) {
            return List.of("Day " + Format.day(frax.state.dayTime));
        }
    }

    public static class Time extends TextHudModule {
        private final Setting.Bool real = add(new Setting.Bool("realTime", "Show real clock too", true));

        public Time() {
            super("time", "Time Display", "In-game and real time.", Category.WORLD, false, Anchor.TOP_LEFT, 4, 70);
        }

        @Override
        protected List<String> lines(boolean preview) {
            String s = Format.clock(frax.state.dayTime);
            if (real.get()) {
                s += " (real " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + ")";
            }
            return List.of(s);
        }
    }

    public static class Weather extends TextHudModule {
        public Weather() {
            super("weather_display", "Weather Display", "Clear, rain or thunder.", Category.WORLD, false,
                    Anchor.TOP_LEFT, 4, 84);
        }

        @Override
        protected List<String> lines(boolean preview) {
            return List.of(frax.state.thundering ? "Thunderstorm" : frax.state.raining ? "Raining" : "Clear");
        }
    }

    public static class LightLevel extends TextHudModule {
        public LightLevel() {
            super("light_level", "Light Level", "Block and sky light at your feet.", Category.WORLD, false,
                    Anchor.TOP_LEFT, 4, 98);
        }

        @Override
        protected List<String> lines(boolean preview) {
            String s = "Light " + frax.state.blockLight + " | Sky " + frax.state.skyLight;
            return frax.state.blockLight == 0 ? List.of(s, "Mobs can spawn here") : List.of(s);
        }
    }

    public static class WorldInfo extends TextHudModule {
        public WorldInfo() {
            super("world_info", "World Information", "Dimension and game mode.", Category.WORLD, false,
                    Anchor.TOP_LEFT, 4, 136);
        }

        @Override
        protected List<String> lines(boolean preview) {
            String dim = Format.title(frax.state.dimension);
            return frax.state.gameMode.isEmpty() ? List.of(dim) : List.of(dim, Format.title(frax.state.gameMode));
        }
    }

    public static class ItemCounter extends TextHudModule {
        public ItemCounter() {
            super("item_counter", "Item Counter", "Total of the item you are holding.", false, Anchor.BOTTOM_RIGHT, -56, -45);
        }

        @Override
        protected List<String> lines(boolean preview) {
            ItemView held = frax.game.mainHand();
            if (held == null) {
                return preview ? List.of("Arrow x64") : List.of();
            }
            return List.of(held.name() + " x" + frax.game.countItem(held.id()));
        }
    }

    public static class ItemTracker extends TextHudModule {
        private final Setting.Text items = add(new Setting.Text("items", "Item ids (comma separated)",
                "arrow,golden_apple,ender_pearl,totem_of_undying", 400));

        public ItemTracker() {
            super("item_tracker", "Item Tracker", "Inventory totals for chosen items.", Category.WORLD, false,
                    Anchor.BOTTOM_RIGHT, -56, -59);
        }

        public List<String> itemIds() {
            List<String> ids = new ArrayList<>();
            for (String raw : items.get().split(",")) {
                String id = raw.trim().toLowerCase(Locale.ROOT);
                if (id.matches("[a-z0-9_.:/-]+")) {
                    ids.add(id.contains(":") ? id : "minecraft:" + id);
                }
            }
            return ids;
        }

        @Override
        protected List<String> lines(boolean preview) {
            List<String> out = new ArrayList<>();
            for (String id : itemIds()) {
                int n = frax.game.countItem(id);
                if (n > 0) {
                    out.add(Format.title(id) + ": " + n);
                }
            }
            return out.isEmpty() && preview ? List.of("Arrow: 64", "Golden Apple: 3") : out;
        }

        @Override
        public String note() {
            return "Only items you carry are listed.";
        }
    }

    public static class Stopwatch extends TextHudModule {
        private final Setting.Key startStop = add(new Setting.Key("startStop", "Start / stop key", Keys.NONE));
        private final Setting.Key resetKey = add(new Setting.Key("reset", "Reset key", Keys.NONE));
        private long startedAt = -1;
        private long banked;

        public Stopwatch() {
            super("stopwatch", "Stopwatch", "A stopwatch with its own keys.", Category.UTILITY, false, Anchor.TOP, 0, 41);
        }

        public void toggleRunning() {
            if (startedAt < 0) {
                startedAt = System.currentTimeMillis();
            } else {
                banked += System.currentTimeMillis() - startedAt;
                startedAt = -1;
            }
        }

        public void resetWatch() {
            banked = 0;
            startedAt = -1;
        }

        public void onKey(int key) {
            if (key == startStop.get()) {
                toggleRunning();
            } else if (key == resetKey.get()) {
                resetWatch();
            }
        }

        public long elapsedMillis() {
            return banked + (startedAt < 0 ? 0 : System.currentTimeMillis() - startedAt);
        }

        @Override
        protected List<String> lines(boolean preview) {
            return List.of(Format.stopwatch(elapsedMillis()));
        }

        @Override
        public String note() {
            return "Bind the keys below, then use them in game.";
        }
    }

    public static class Playtime extends TextHudModule {
        public Playtime() {
            super("playtime", "Playtime Counter", "This session and total play time.", Category.UTILITY, false,
                    Anchor.TOP, 0, 55);
        }

        @Override
        protected List<String> lines(boolean preview) {
            return List.of("Session " + Format.duration(frax.playtime.sessionSeconds()),
                    "Total " + Format.duration(frax.playtime.totalSeconds()));
        }
    }

    public static class Combo extends TextHudModule {
        public Combo() {
            super("combo", "Combo Counter", "Consecutive hits without being hit.", Category.PVP, false,
                    Anchor.CENTER, 6, 30);
        }

        @Override
        protected List<String> lines(boolean preview) {
            int n = frax.combo.count();
            if (n > 0) {
                return List.of(n + " Combo");
            }
            return preview ? List.of("3 Combo") : List.of();
        }
    }
}
