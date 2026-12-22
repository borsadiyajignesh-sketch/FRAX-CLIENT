package com.jigneshgaming.frax.perf;

import com.jigneshgaming.frax.platform.Option;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** A set of video options plus the state of FRAX performance modules. */
public record Profile(String id, String name, String description, boolean builtin,
                      Map<Option, Double> options, Map<String, Boolean> modules, Map<String, Double> moduleSettings) {

    /** Modules a profile may switch; other modules are never touched. */
    public static final String[] PROFILE_MODULES = {"particles", "entity_optimizer", "animation_optimizer", "weather"};

    private static Map<Option, Double> options(double... v) {
        Option[] order = {Option.RENDER_DISTANCE, Option.SIMULATION_DISTANCE, Option.MAX_FPS, Option.VSYNC,
                Option.GRAPHICS, Option.PARTICLES, Option.CLOUDS, Option.ENTITY_SHADOWS, Option.ENTITY_DISTANCE,
                Option.BIOME_BLEND, Option.MIPMAPS, Option.SMOOTH_LIGHTING, Option.CHUNK_BUILDER};
        Map<Option, Double> m = new EnumMap<>(Option.class);
        for (int i = 0; i < order.length; i++) {
            m.put(order[i], v[i]);
        }
        return Collections.unmodifiableMap(m);
    }

    private static Map<String, Boolean> modules(boolean particles, boolean entities, boolean animations,
                                                boolean weather) {
        Map<String, Boolean> m = new LinkedHashMap<>();
        m.put("particles", particles);
        m.put("entity_optimizer", entities);
        m.put("animation_optimizer", animations);
        m.put("weather", weather);
        return Collections.unmodifiableMap(m);
    }

    //                                            rd sd  fps vs gfx par cld shd ent  bio mip light chunk
    public static final Profile POTATO = new Profile("potato", "Potato Mode", "Minimum graphics for the weakest devices.",
            true, options(2, 5, 260, 0, 0, 2, 0, 0, 0.5, 0, 0, 0, 0), modules(true, true, true, true),
            Map.of("particles.amount", 10.0, "entity_optimizer.items", 16.0, "entity_optimizer.decorations", 24.0));

    public static final Profile ULTRA_LOW = new Profile("ultra_low", "Ultra Low", "Very low-end phones and laptops.",
            true, options(4, 5, 260, 0, 0, 2, 0, 0, 0.75, 0, 1, 0, 0), modules(true, true, true, false),
            Map.of("particles.amount", 30.0, "entity_optimizer.items", 24.0, "entity_optimizer.decorations", 32.0));

    public static final Profile PERFORMANCE = new Profile("performance", "Performance", "Prioritise frame rate.",
            true, options(8, 6, 260, 0, 0, 1, 0, 0, 1.0, 1, 2, 1, 0), modules(true, true, false, false),
            Map.of("particles.amount", 60.0, "entity_optimizer.items", 48.0, "entity_optimizer.decorations", 64.0));

    public static final Profile BALANCED = new Profile("balanced", "Balanced", "Smooth with good visuals.",
            true, options(10, 8, 120, 0, 1, 1, 1, 1, 1.0, 2, 2, 1, 0), modules(false, false, false, false), Map.of());

    public static final Profile QUALITY = new Profile("quality", "Quality", "Prioritise visuals.",
            true, options(16, 12, 260, 1, 1, 0, 2, 1, 1.25, 5, 4, 1, 1), modules(false, false, false, false), Map.of());

    public static final Profile[] BUILTIN = {POTATO, ULTRA_LOW, BALANCED, PERFORMANCE, QUALITY};
}
