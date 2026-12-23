package com.jigneshgaming.frax.modules;

import com.jigneshgaming.frax.module.Category;
import com.jigneshgaming.frax.module.Module;
import com.jigneshgaming.frax.module.Setting;
import com.jigneshgaming.frax.platform.Option;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class VisualModules {
    private VisualModules() {
    }

    public static class Nametags extends Module {
        public final Setting.Bool own = add(new Setting.Bool("own", "Show your own name in third person", true));
        private final Setting.Bool noBackground = add(new Setting.Bool("noBackground", "Remove text backgrounds", false));
        private double previous = 0.25;

        public Nametags() {
            super("nametags", "Custom Nametags", "See your own nametag; cleaner text.", Category.VISUAL, false);
            noBackground.onChange(() -> {
                if (enabled()) {
                    apply();
                }
            });
        }

        private void apply() {
            frax.game.options().set(Option.TEXT_BACKGROUND_OPACITY, noBackground.get() ? 0 : previous);
        }

        @Override
        protected void onEnable() {
            double v = frax.game.options().get(Option.TEXT_BACKGROUND_OPACITY);
            previous = Double.isNaN(v) || v == 0 ? 0.25 : v;
            apply();
        }

        @Override
        protected void onDisable() {
            frax.game.options().set(Option.TEXT_BACKGROUND_OPACITY, previous);
        }
    }

    public static class Chat extends Module {
        private final Setting.Bool timestamps = add(new Setting.Bool("timestamps", "Timestamps", true));
        private final Setting.Num opacity = add(new Setting.Num("opacity", "Text opacity %", 100, 10, 100, 5));
        private final Setting.Num scale = add(new Setting.Num("scale", "Chat scale %", 100, 40, 100, 5));
        private double previousOpacity = 1;
        private double previousScale = 1;

        public Chat() {
            super("chat", "Custom Chat", "Timestamps, chat opacity and size.", Category.VISUAL, false);
            Runnable apply = () -> {
                if (enabled()) {
                    apply();
                }
            };
            opacity.onChange(apply);
            scale.onChange(apply);
        }

        private void apply() {
            frax.game.options().set(Option.CHAT_OPACITY, opacity.get() / 100);
            frax.game.options().set(Option.CHAT_SCALE, scale.get() / 100);
        }

        @Override
        protected void onEnable() {
            double o = frax.game.options().get(Option.CHAT_OPACITY);
            double s = frax.game.options().get(Option.CHAT_SCALE);
            previousOpacity = Double.isNaN(o) ? 1 : o;
            previousScale = Double.isNaN(s) ? 1 : s;
            apply();
        }

        @Override
        protected void onDisable() {
            frax.game.options().set(Option.CHAT_OPACITY, previousOpacity);
            frax.game.options().set(Option.CHAT_SCALE, previousScale);
        }

        /** Prefix for incoming chat lines, or {@code null}. */
        public String prefix() {
            return enabled() && timestamps.get()
                    ? "[" + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + "] " : null;
        }
    }

    public static class TabList extends Module {
        public TabList() {
            super("tab_list", "Custom Tab List", "Show ping as numbers in the player list.", Category.VISUAL, false);
        }
    }

    public static class Particles extends Module {
        public final Setting.Num amount = add(new Setting.Num("amount", "Particles kept %", 50, 0, 100, 5));
        private final Setting.Bool blocks = add(new Setting.Bool("hideBlockBreak", "Hide block break particles", false));
        private final Setting.Bool explosions = add(new Setting.Bool("hideExplosions", "Hide explosion particles", false));
        private final Setting.Bool smoke = add(new Setting.Bool("hideSmoke", "Hide smoke", false));
        private int accumulator;

        public Particles() {
            super("particles", "FRAX Particle Reducer", "Spawn fewer particles; hide the heavy ones.",
                    Category.PERFORMANCE, false);
        }

        /** Whether a new particle of this registry id should be created. */
        public boolean allow(String id) {
            // Vanilla code uses these particles right after creating them, so they must exist.
            if (!enabled() || id.equals("minecraft:firework") || id.equals("minecraft:flash")) {
                return true;
            }
            if (blocks.get() && (id.endsWith(":block") || id.endsWith("block_marker") || id.endsWith("dust_pillar"))) {
                return false;
            }
            if (explosions.get() && id.contains("explosion")) {
                return false;
            }
            if (smoke.get() && id.contains("smoke")) {
                return false;
            }
            // Spread the kept particles evenly instead of random bursts.
            accumulator += amount.asInt();
            if (accumulator >= 100) {
                accumulator -= 100;
                return true;
            }
            return false;
        }
    }

    public static class WeatherHider extends Module {
        public WeatherHider() {
            super("weather", "Hide Weather", "Stop drawing rain and snow (visual only).", Category.VISUAL, false);
        }
    }

    public static class Fog extends Module {
        public Fog() {
            super("fog", "Fog Customizer", "Remove distance fog for clearer views.", Category.VISUAL, false);
        }
    }

    public static class LowFire extends Module {
        public final Setting.Num offset = add(new Setting.Num("offset", "Lower fire by", 0.3, 0.1, 0.5, 0.05));

        public LowFire() {
            super("low_fire", "Low Fire", "Lower the burning overlay so you can see.", Category.PVP, false);
        }
    }

    public static class ViewModel extends Module {
        public final Setting.Num x = add(new Setting.Num("x", "Move sideways", 0, -0.5, 0.5, 0.05));
        public final Setting.Num y = add(new Setting.Num("y", "Move up/down", 0, -0.5, 0.5, 0.05));
        public final Setting.Num z = add(new Setting.Num("z", "Move away", 0, -0.5, 0.5, 0.05));
        public final Setting.Num scale = add(new Setting.Num("scale", "Item scale", 1, 0.4, 1.5, 0.05));

        public ViewModel() {
            super("view_model", "Hand & Item Position", "Move and resize the held item (custom animations).",
                    Category.VISUAL, false);
        }
    }

    public static class MainMenu extends Module {
        public MainMenu() {
            super("main_menu", "FRAX Main Menu", "The black-and-white FRAX title screen.", Category.VISUAL, true);
        }
    }

    public static class LoadingScreen extends Module {
        public LoadingScreen() {
            super("loading_screen", "FRAX Loading Screen", "FRAX branding on the loading screen.",
                    Category.VISUAL, true);
        }
    }
}
