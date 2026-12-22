package com.jigneshgaming.frax.world;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.jigneshgaming.frax.config.ConfigManager;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Waypoints grouped by world or server. */
public final class WaypointStore {
    private static final int MAX_PER_WORLD = 500;
    private static final int[] COLORS = {0xFFFFFFFF, 0xFF55FFFF, 0xFF55FF55, 0xFFFFFF55, 0xFFFF55FF, 0xFFFFAA00};

    private final ConfigManager config;
    private final Map<String, List<Waypoint>> worlds = new LinkedHashMap<>();

    public WaypointStore(ConfigManager config) {
        this.config = config;
        load();
    }

    public List<Waypoint> list(String world) {
        return worlds.getOrDefault(world, List.of());
    }

    public Waypoint add(String world, String name, double x, double y, double z, String dimension) {
        List<Waypoint> list = worlds.computeIfAbsent(world, k -> new ArrayList<>());
        String n = name == null || name.isBlank() ? "Waypoint " + (list.size() + 1) : name.trim();
        Waypoint w = new Waypoint(n, (int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z), dimension,
                COLORS[list.size() % COLORS.length], false);
        list.add(w);
        trim(list);
        save();
        return w;
    }

    /** Records a death and drops the oldest death markers beyond {@code keep}. */
    public Waypoint addDeath(String world, double x, double y, double z, String dimension, int keep) {
        List<Waypoint> list = worlds.computeIfAbsent(world, k -> new ArrayList<>());
        Waypoint w = new Waypoint("Death", (int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z), dimension,
                0xFFFF5555, true);
        list.add(w);
        long deaths = list.stream().filter(p -> p.death).count();
        for (int i = 0; deaths > keep && i < list.size(); ) {
            if (list.get(i).death) {
                list.remove(i);
                deaths--;
            } else {
                i++;
            }
        }
        trim(list);
        save();
        return w;
    }

    private static void trim(List<Waypoint> list) {
        while (list.size() > MAX_PER_WORLD) {
            list.remove(0);
        }
    }

    public void remove(String world, Waypoint w) {
        List<Waypoint> list = worlds.get(world);
        if (list != null && list.remove(w)) {
            save();
        }
    }

    public void reload() {
        worlds.clear();
        load();
    }

    private void load() {
        JsonObject root = config.read(config.versionFile("waypoints.json"));
        for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
            if (!entry.getValue().isJsonArray()) {
                continue;
            }
            List<Waypoint> list = new ArrayList<>();
            for (JsonElement e : entry.getValue().getAsJsonArray()) {
                try {
                    Waypoint w = ConfigManager.GSON.fromJson(e, Waypoint.class);
                    if (w != null && w.name != null && w.dimension != null) {
                        list.add(w);
                    }
                } catch (RuntimeException ignored) {
                    // Skip a broken entry rather than losing the rest.
                }
            }
            worlds.put(entry.getKey(), list);
        }
    }

    public void save() {
        JsonObject root = new JsonObject();
        worlds.forEach((world, list) -> {
            JsonArray array = new JsonArray();
            list.forEach(w -> array.add(ConfigManager.GSON.toJsonTree(w)));
            root.add(world, array);
        });
        config.write(config.versionFile("waypoints.json"), root);
    }
}
