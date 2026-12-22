package com.jigneshgaming.frax.hud;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.jigneshgaming.frax.config.ConfigManager;
import com.jigneshgaming.frax.module.HudModule;
import com.jigneshgaming.frax.module.Module;
import com.jigneshgaming.frax.module.ModuleManager;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/** Separate PvP and Survival placements for every HUD element. */
public final class HudLayouts {
    public static final String PVP = "pvp";
    public static final String SURVIVAL = "survival";
    private static final String SHARE_PREFIX = "FRAXHUD1:";

    private final ConfigManager config;
    private final ModuleManager modules;
    private final Map<String, Map<String, Placement>> layouts = new LinkedHashMap<>();
    private String active = SURVIVAL;

    public HudLayouts(ConfigManager config, ModuleManager modules) {
        this.config = config;
        this.modules = modules;
        layouts.put(PVP, new LinkedHashMap<>());
        layouts.put(SURVIVAL, new LinkedHashMap<>());
        load();
    }

    public String active() {
        return active;
    }

    public void setActive(String name) {
        if (layouts.containsKey(name)) {
            active = name;
        }
    }

    public Placement get(String layout, HudModule module) {
        return layouts.get(layout).computeIfAbsent(module.id, id -> module.defaultPlacement.copy());
    }

    public Placement get(HudModule module) {
        return get(active, module);
    }

    public void reset(String layout) {
        layouts.get(layout).clear();
        save();
    }

    public void reset(String layout, HudModule module) {
        layouts.get(layout).put(module.id, module.defaultPlacement.copy());
        save();
    }

    private JsonObject layoutJson(String name) {
        JsonObject o = new JsonObject();
        layouts.get(name).forEach((id, p) -> o.add(id, p.toJson()));
        return o;
    }

    private void readLayout(String name, JsonObject o) {
        Map<String, Placement> target = layouts.get(name);
        target.clear();
        for (Map.Entry<String, JsonElement> e : o.entrySet()) {
            Module m = modules.get(e.getKey());
            if (m instanceof HudModule hud) {
                target.put(hud.id, Placement.fromJson(e.getValue(), hud.defaultPlacement));
            }
        }
    }

    /** Drops in-memory placements and reads hud.json again. */
    public void reload() {
        layouts.values().forEach(Map::clear);
        active = SURVIVAL;
        load();
    }

    public void load() {
        JsonObject root = config.read(config.versionFile("hud.json"));
        for (String name : layouts.keySet()) {
            if (root.has(name) && root.get(name).isJsonObject()) {
                readLayout(name, root.getAsJsonObject(name));
            }
        }
        if (root.has("active") && root.get("active").isJsonPrimitive()) {
            setActive(root.get("active").getAsString());
        }
    }

    public void save() {
        JsonObject root = new JsonObject();
        root.addProperty("active", active);
        layouts.keySet().forEach(name -> root.add(name, layoutJson(name)));
        config.write(config.versionFile("hud.json"), root);
    }

    /** Compact text code for sharing a layout, including which elements are on. */
    public String share(String layout) {
        JsonObject o = new JsonObject();
        for (Module m : modules.all()) {
            if (m instanceof HudModule hud && hud.enabled()) {
                o.add(hud.id, get(layout, hud).toJson());
            }
        }
        return SHARE_PREFIX + Base64.getEncoder().encodeToString(o.toString().getBytes(StandardCharsets.UTF_8));
    }

    /** Applies a shared code to a layout; enables the elements it contains. */
    public boolean importShared(String layout, String code) {
        String s = code == null ? "" : code.trim();
        if (!s.startsWith(SHARE_PREFIX) || s.length() > 20000) {
            return false;
        }
        try {
            String json = new String(Base64.getDecoder().decode(s.substring(SHARE_PREFIX.length())),
                    StandardCharsets.UTF_8);
            JsonObject o = JsonParser.parseString(json).getAsJsonObject();
            readLayout(layout, o);
            o.keySet().forEach(id -> {
                if (modules.get(id) instanceof HudModule hud) {
                    hud.setEnabled(true);
                }
            });
            save();
            modules.save();
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
