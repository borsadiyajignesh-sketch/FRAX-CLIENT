package com.jigneshgaming.frax.modules;

import com.google.gson.JsonObject;
import com.jigneshgaming.frax.module.Category;
import com.jigneshgaming.frax.module.Module;
import com.jigneshgaming.frax.module.Setting;
import com.jigneshgaming.frax.perf.AdaptiveController;
import com.jigneshgaming.frax.perf.FrameStats;
import com.jigneshgaming.frax.perf.Profile;
import com.jigneshgaming.frax.platform.Option;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class PerfModules {
    private PerfModules() {
    }

    public static class SmartBoost extends Module {
        private final Setting.Num target = add(new Setting.Num("target", "Target FPS", 60, 30, 240, 5));
        private final Setting.Num minDistance = add(new Setting.Num("minDistance", "Lowest render distance", 4, 2, 16, 1));
        private AdaptiveController controller;
        private int ticks;

        public SmartBoost() {
            super("smart_boost", "FRAX Smart Boost", "Lowers settings automatically while FPS is below target.",
                    Category.PERFORMANCE, false);
        }

        @Override
        protected void onEnable() {
            controller = new AdaptiveController(frax.game.options());
            ticks = 0;
        }

        @Override
        protected void onDisable() {
            if (controller != null) {
                controller.restore();
                controller = null;
            }
        }

        @Override
        public void onShutdown() {
            if (controller != null) {
                controller.restore();
            }
        }

        @Override
        public void onTick() {
            if (controller == null || !frax.state.inWorld || !frax.state.windowFocused || frax.game.screenOpen()
                    || ++ticks % 20 != 0) {
                return;
            }
            FrameStats.Summary s = frax.frames.window(2);
            if (s.samples() > 5) {
                controller.sample(s.averageFps(), target.asInt(), minDistance.asInt());
            }
        }

        public int steps() {
            return controller == null ? 0 : controller.steps();
        }

        @Override
        public String note() {
            return "Changes are undone when this is turned off.";
        }
    }

    public static class FpsEngine extends Module {
        private static final String[] PARTS = {"particles", "entity_optimizer", "animation_optimizer"};
        private final Map<String, Boolean> previous = new LinkedHashMap<>();

        public FpsEngine() {
            super("fps_engine", "FRAX FPS Engine", "One switch for particle, entity and animation reductions.",
                    Category.PERFORMANCE, false);
        }

        @Override
        protected void onEnable() {
            previous.clear();
            for (String id : PARTS) {
                Module m = frax.modules.get(id);
                if (m != null) {
                    previous.put(id, m.enabled());
                    m.setEnabled(true);
                }
            }
        }

        @Override
        protected void onDisable() {
            previous.forEach((id, on) -> {
                Module m = frax.modules.get(id);
                if (m != null) {
                    m.setEnabled(on);
                }
            });
        }
    }

    /** Applies Potato Mode video options and restores the previous ones afterwards. */
    public static class LowEndMode extends Module {
        private final Setting.Text saved = add(new Setting.Text("saved", "Saved options (internal)", "", 2000));

        public LowEndMode() {
            super("low_end_mode", "FRAX Low-End Mode", "Minimum video settings for weak devices.",
                    Category.PERFORMANCE, false);
        }

        @Override
        protected void onEnable() {
            if (saved.get().isEmpty()) {
                JsonObject o = new JsonObject();
                for (Option option : Profile.POTATO.options().keySet()) {
                    double v = frax.game.options().get(option);
                    if (!Double.isNaN(v)) {
                        o.addProperty(option.name(), v);
                    }
                }
                saved.set(o.toString());
            }
            frax.game.options().setAll(Profile.POTATO.options());
            frax.game.options().save();
        }

        @Override
        protected void onDisable() {
            Map<Option, Double> restore = new EnumMap<>(Option.class);
            try {
                com.google.gson.JsonParser.parseString(saved.get()).getAsJsonObject().entrySet()
                        .forEach(e -> restore.put(Option.valueOf(e.getKey()), e.getValue().getAsDouble()));
            } catch (RuntimeException e) {
                restore.putAll(Profile.BALANCED.options());
            }
            frax.game.options().setAll(restore);
            frax.game.options().save();
            saved.set("");
        }
    }

    /** Caps the frame rate just above the slowest frames for even pacing. */
    public static class Stabilizer extends Module {
        private final Setting.Num floor = add(new Setting.Num("floor", "Never cap below", 30, 20, 120, 5));
        private double previousCap = -1;
        private int ticks;
        private int cap;

        public Stabilizer() {
            super("fps_stabilizer", "FRAX FPS Stabilizer", "Steadier frame times by capping to what your device sustains.",
                    Category.PERFORMANCE, false);
        }

        @Override
        protected void onEnable() {
            previousCap = frax.game.options().get(Option.MAX_FPS);
            ticks = 0;
            cap = 0;
        }

        @Override
        protected void onDisable() {
            if (previousCap > 0) {
                frax.game.options().set(Option.MAX_FPS, previousCap);
            }
            previousCap = -1;
        }

        @Override
        public void onShutdown() {
            if (previousCap > 0) {
                frax.game.options().set(Option.MAX_FPS, previousCap);
            }
        }

        public static int chooseCap(double onePercentLow, int floor, double userCap) {
            // Vanilla only accepts frame limits in steps of 10.
            int wanted = (int) Math.ceil(onePercentLow * 1.15 / 10) * 10;
            return (int) Math.max(floor, Math.min(userCap, wanted));
        }

        @Override
        public void onTick() {
            if (!frax.state.inWorld || !frax.state.windowFocused || ++ticks % 200 != 0) {
                return;
            }
            FrameStats.Summary s = frax.frames.window(10);
            if (s.samples() < 100 || previousCap <= 0) {
                return;
            }
            // Once capped the slow frames improve, so probe upwards a little.
            double low = cap > 0 && s.onePercentLow() > cap * 0.95 ? cap : s.onePercentLow();
            cap = chooseCap(low, floor.asInt(), previousCap);
            frax.game.options().set(Option.MAX_FPS, cap);
        }

        public int cap() {
            return cap;
        }
    }

    public static class EntityOptimizer extends Module {
        private final Setting.Num items = add(new Setting.Num("items", "Dropped items range", 48, 8, 128, 4));
        private final Setting.Num decorations = add(new Setting.Num("decorations",
                "Armor stands / frames range", 64, 8, 128, 4));
        private final Setting.Num mobs = add(new Setting.Num("mobs", "Mobs range (128 = vanilla)", 128, 24, 128, 4));

        public EntityOptimizer() {
            super("entity_optimizer", "FRAX Entity Optimizer", "Skip drawing small entities that are far away.",
                    Category.PERFORMANCE, false);
        }

        public static boolean isDecoration(String id) {
            return id.endsWith("armor_stand") || id.endsWith("item_frame") || id.endsWith("painting");
        }

        /** Players and bosses are always drawn. */
        public boolean shouldRender(String typeId, double distanceSq) {
            if (!enabled() || typeId.equals("minecraft:player") || typeId.equals("minecraft:ender_dragon")
                    || typeId.equals("minecraft:wither")) {
                return true;
            }
            double range;
            if (typeId.equals("minecraft:item") || typeId.equals("minecraft:experience_orb")) {
                range = items.get();
            } else if (isDecoration(typeId)) {
                range = decorations.get();
            } else {
                range = mobs.get();
                if (range >= 128) {
                    return true;
                }
            }
            return distanceSq <= range * range;
        }
    }

    public static class BackgroundOptimizer extends Module {
        private final Setting.Num fps = add(new Setting.Num("fps", "FPS while unfocused", 15, 10, 60, 5));
        private double previous = -1;

        public BackgroundOptimizer() {
            super("background_optimizer", "FRAX Background Optimizer", "Use less power while the window is not focused.",
                    Category.PERFORMANCE, true);
        }

        @Override
        public void onTick() {
            if (!frax.state.windowFocused && previous < 0) {
                previous = frax.game.options().get(Option.MAX_FPS);
                frax.game.options().set(Option.MAX_FPS, fps.get());
            } else if (frax.state.windowFocused && previous > 0) {
                frax.game.options().set(Option.MAX_FPS, previous);
                previous = -1;
            }
        }

        @Override
        protected void onDisable() {
            if (previous > 0) {
                frax.game.options().set(Option.MAX_FPS, previous);
                previous = -1;
            }
        }

        @Override
        public void onShutdown() {
            onDisable();
        }
    }

    public static class AnimationOptimizer extends Module {
        public AnimationOptimizer() {
            super("animation_optimizer", "FRAX Animation Optimizer",
                    "Freeze animated textures (water, lava, fire, portals).", Category.PERFORMANCE, false);
        }
    }

    public static class ChunkOptimizer extends Module {
        private final Map<Option, Double> previous = new EnumMap<>(Option.class);

        public ChunkOptimizer() {
            super("chunk_optimizer", "Smart Chunk Optimization",
                    "Background chunk building, light biome blending and matched simulation distance.",
                    Category.PERFORMANCE, false);
        }

        private void change(Option option, double value) {
            double current = frax.game.options().get(option);
            if (!Double.isNaN(current) && current != value) {
                previous.put(option, current);
                frax.game.options().set(option, value);
            }
        }

        @Override
        protected void onEnable() {
            previous.clear();
            change(Option.CHUNK_BUILDER, 0);
            double blend = frax.game.options().get(Option.BIOME_BLEND);
            if (blend > 1) {
                change(Option.BIOME_BLEND, 1);
            }
            double render = frax.game.options().get(Option.RENDER_DISTANCE);
            double simulation = frax.game.options().get(Option.SIMULATION_DISTANCE);
            if (simulation > Math.max(5, render)) {
                change(Option.SIMULATION_DISTANCE, Math.max(5, render));
            }
        }

        @Override
        protected void onDisable() {
            previous.forEach((o, v) -> frax.game.options().set(o, v));
            previous.clear();
        }
    }
}
