package com.jigneshgaming.frax.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.jigneshgaming.frax.util.Keys;
import java.util.List;

/** Client-wide preferences. */
public final class GeneralSettings {
    public final Setting.Choice theme = new Setting.Choice("theme", "Theme", "dark", "dark", "light");
    public final Setting.Key menuKey = new Setting.Key("menuKey", "Open FRAX menu", Keys.RIGHT_SHIFT);
    public final Setting.Key quickKey = new Setting.Key("quickKey", "Open quick settings", Keys.NONE);
    public final Setting.Key editorKey = new Setting.Key("editorKey", "Open HUD editor", Keys.NONE);
    public final Setting.Key layoutKey = new Setting.Key("layoutKey", "Switch PvP/Survival layout", Keys.NONE);
    public final Setting.Bool welcome = new Setting.Bool("welcome", "Welcome message in chat", true);
    public final Setting.Bool warnings = new Setting.Bool("compatWarnings", "Show compatibility warnings", true);

    public List<Setting<?>> all() {
        return List.of(theme, menuKey, quickKey, editorKey, layoutKey, welcome, warnings);
    }

    void load(JsonObject o, List<String> problems) {
        for (Setting<?> s : all()) {
            JsonElement e = o.get(s.id);
            if (e != null && !s.load(e)) {
                problems.add("Ignored invalid value for general." + s.id);
            }
        }
        // The menu must stay reachable.
        if (menuKey.get() == Keys.NONE) {
            menuKey.reset();
        }
    }

    JsonObject save() {
        JsonObject o = new JsonObject();
        all().forEach(s -> o.add(s.id, s.save()));
        return o;
    }
}
