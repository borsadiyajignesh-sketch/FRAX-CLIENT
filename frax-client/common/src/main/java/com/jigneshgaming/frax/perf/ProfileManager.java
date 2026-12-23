package com.jigneshgaming.frax.perf;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.jigneshgaming.frax.config.ConfigManager;
import com.jigneshgaming.frax.module.Module;
import com.jigneshgaming.frax.module.ModuleManager;
import com.jigneshgaming.frax.module.Setting;
import com.jigneshgaming.frax.platform.GameOptions;
import com.jigneshgaming.frax.platform.Option;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Built-in and user-saved performance profiles. */
public final class ProfileManager {
    private final ConfigManager config;
    private final ModuleManager modules;
    private final GameOptions options;
    private final List<Profile> custom = new ArrayList<>();
    private String active = "";

    public ProfileManager(ConfigManager config, ModuleManager modules, GameOptions options) {
        this.config = config;
        this.modules = modules;
        this.options = options;
        load();
    }

    public List<Profile> all() {
        List<Profile> list = new ArrayList<>(List.of(Profile.BUILTIN));
        list.addAll(custom);
        return list;
    }

    public Profile byId(String id) {
        return all().stream().filter(p -> p.id().equals(id)).findFirst().orElse(null);
    }

    /** Last applied profile id, possibly empty. */
    public String active() {
        return active;
    }

    public void apply(Profile profile) {
        Map<Option, Double> values = new EnumMap<>(Option.class);
        profile.options().forEach((option, value) -> values.put(option, option.clamp(value)));
        options.setAll(values);
        profile.moduleSettings().forEach(this::applySetting);
        profile.modules().forEach((id, on) -> {
            Module m = modules.get(id);
            if (m != null) {
                m.setEnabled(on);
            }
        });
        options.save();
        active = profile.id();
        save();
        modules.save();
    }

    private void applySetting(String key, double value) {
        int dot = key.indexOf('.');
        Module m = dot > 0 ? modules.get(key.substring(0, dot)) : null;
        if (m != null && m.setting(key.substring(dot + 1)) instanceof Setting.Num num) {
            num.set(value);
        }
    }

    /** Snapshot of the current settings as a new custom profile. */
    public Profile capture(String name) {
        String clean = name.trim().isEmpty() ? "My profile" : name.trim();
        String base = "custom_" + clean.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
        String id = base;
        for (int n = 2; byId(id) != null; n++) {
            id = base + "_" + n;
        }
        Map<Option, Double> opts = new EnumMap<>(Option.class);
        for (Option o : Profile.BALANCED.options().keySet()) {
            double v = options.get(o);
            if (!Double.isNaN(v)) {
                opts.put(o, v);
            }
        }
        Map<String, Boolean> mods = new LinkedHashMap<>();
        Map<String, Double> settings = new LinkedHashMap<>();
        for (String moduleId : Profile.PROFILE_MODULES) {
            Module m = modules.get(moduleId);
            if (m == null) {
                continue;
            }
            mods.put(moduleId, m.enabled());
            for (Setting<?> s : m.settings()) {
                if (s instanceof Setting.Num num) {
                    settings.put(moduleId + "." + s.id, num.get());
                }
            }
        }
        Profile p = new Profile(id, clean, "Saved from your settings.", false, opts, mods, settings);
        custom.add(p);
        active = id;
        save();
        return p;
    }

    public void delete(String id) {
        custom.removeIf(p -> p.id().equals(id));
        if (active.equals(id)) {
            active = "";
        }
        save();
    }

    public void reload() {
        custom.clear();
        active = "";
        load();
    }

    private void load() {
        JsonObject root = config.read(config.versionFile("profiles.json"));
        try {
            if (root.has("active")) {
                active = root.get("active").getAsString();
            }
            if (!root.has("custom")) {
                return;
            }
            for (JsonElement e : root.getAsJsonArray("custom")) {
                JsonObject o = e.getAsJsonObject();
                Map<Option, Double> opts = new EnumMap<>(Option.class);
                for (Map.Entry<String, JsonElement> v : o.getAsJsonObject("options").entrySet()) {
                    for (Option option : Option.values()) {
                        if (option.name().equals(v.getKey())) {
                            opts.put(option, option.clamp(v.getValue().getAsDouble()));
                        }
                    }
                }
                Map<String, Boolean> mods = new LinkedHashMap<>();
                o.getAsJsonObject("modules").entrySet().forEach(v -> mods.put(v.getKey(), v.getValue().getAsBoolean()));
                Map<String, Double> settings = new LinkedHashMap<>();
                o.getAsJsonObject("settings").entrySet()
                        .forEach(v -> settings.put(v.getKey(), v.getValue().getAsDouble()));
                custom.add(new Profile(o.get("id").getAsString(), o.get("name").getAsString(),
                        "Saved from your settings.", false, opts, mods, settings));
            }
        } catch (RuntimeException e) {
            config.warnings().add("profiles.json had invalid entries: " + e.getMessage());
        }
    }

    public void save() {
        JsonObject root = new JsonObject();
        root.addProperty("active", active);
        com.google.gson.JsonArray list = new com.google.gson.JsonArray();
        for (Profile p : custom) {
            JsonObject o = new JsonObject();
            o.addProperty("id", p.id());
            o.addProperty("name", p.name());
            JsonObject opts = new JsonObject();
            p.options().forEach((k, v) -> opts.addProperty(k.name(), v));
            o.add("options", opts);
            JsonObject mods = new JsonObject();
            p.modules().forEach(mods::addProperty);
            o.add("modules", mods);
            JsonObject settings = new JsonObject();
            p.moduleSettings().forEach(settings::addProperty);
            o.add("settings", settings);
            list.add(o);
        }
        root.add("custom", list);
        config.write(config.versionFile("profiles.json"), root);
    }
}
