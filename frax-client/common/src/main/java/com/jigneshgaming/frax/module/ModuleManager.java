package com.jigneshgaming.frax.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.config.ConfigManager;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ModuleManager {
    private final Map<String, Module> modules = new LinkedHashMap<>();
    private final ConfigManager config;
    private final GeneralSettings general;
    private final FraxClient client;
    /** Desired on/off state; applied once the game has started. */
    private final Map<String, Boolean> wanted = new LinkedHashMap<>();
    private boolean active;

    public ModuleManager(FraxClient client, ConfigManager config, GeneralSettings general) {
        this.client = client;
        this.config = config;
        this.general = general;
    }

    public void register(Module module) {
        if (modules.putIfAbsent(module.id, module) != null) {
            throw new IllegalStateException("Duplicate module " + module.id);
        }
        module.attach(client);
    }

    public Module get(String id) {
        return modules.get(id);
    }

    public <T extends Module> T get(Class<T> type) {
        for (Module m : modules.values()) {
            if (type.isInstance(m)) {
                return type.cast(m);
            }
        }
        return null;
    }

    public Collection<Module> all() {
        return modules.values();
    }

    public List<Module> byCategory(Category category) {
        return modules.values().stream().filter(m -> m.category == category).toList();
    }

    /** Matches name, id, description and category; favourites first. */
    public List<Module> search(String query, Category category, boolean favoritesOnly) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : modules.values()) {
            if (category != null && q.isEmpty() && m.category != category) {
                continue;
            }
            if (favoritesOnly && !m.favorite) {
                continue;
            }
            String hay = (m.name + " " + m.id + " " + m.description + " " + m.category.label).toLowerCase(Locale.ROOT);
            if (hay.contains(q)) {
                out.add(m);
            }
        }
        out.sort((a, b) -> Boolean.compare(b.favorite, a.favorite));
        return out;
    }

    /** Applies config.json; modules absent from the file get their defaults. */
    public void load() {
        JsonObject root = config.read(config.versionFile("config.json"));
        JsonObject generalJson = object(root, "general");
        general.load(generalJson, config.warnings());
        JsonObject stored = object(root, "modules");
        for (Module m : modules.values()) {
            JsonObject o = object(stored, m.id);
            JsonObject values = object(o, "settings");
            for (Setting<?> s : m.settings()) {
                loadSetting(m.id, s, values.get(s.id));
            }
            loadSetting(m.id, m.toggleKey, o.get("key"));
            m.favorite = bool(o, "favorite", false);
            wanted.put(m.id, bool(o, "enabled", m.defaultEnabled));
            if (active) {
                m.setEnabled(wanted.get(m.id));
            }
        }
    }

    /** Enables modules; called when options and renderer exist. */
    public void activate() {
        active = true;
        for (Module m : modules.values()) {
            m.setEnabled(wanted.getOrDefault(m.id, m.defaultEnabled));
        }
    }

    /** Whether a module is on, or will be once activated. */
    public boolean wants(String id) {
        Module m = modules.get(id);
        if (m == null) {
            return false;
        }
        return active ? m.enabled() : wanted.getOrDefault(id, m.defaultEnabled);
    }

    private void loadSetting(String module, Setting<?> setting, JsonElement value) {
        if (value == null) {
            return;
        }
        boolean ok;
        try {
            ok = setting.load(value);
        } catch (RuntimeException e) {
            ok = false;
        }
        if (!ok) {
            config.warnings().add("Ignored invalid value for " + module + "." + setting.id);
        }
    }

    private static JsonObject object(JsonObject parent, String key) {
        JsonElement e = parent.get(key);
        return e != null && e.isJsonObject() ? e.getAsJsonObject() : new JsonObject();
    }

    private static boolean bool(JsonObject o, String key, boolean fallback) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean() ? e.getAsBoolean() : fallback;
    }

    public void save() {
        JsonObject root = new JsonObject();
        root.addProperty("schema", 1);
        root.add("general", general.save());
        JsonObject all = new JsonObject();
        for (Module m : modules.values()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", wants(m.id));
            o.addProperty("favorite", m.favorite);
            o.addProperty("key", m.toggleKey.get());
            JsonObject values = new JsonObject();
            m.settings().forEach(s -> values.add(s.id, s.save()));
            o.add("settings", values);
            all.add(m.id, o);
        }
        root.add("modules", all);
        config.write(config.versionFile("config.json"), root);
    }
}
