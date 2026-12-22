package com.jigneshgaming.frax.util;

import com.google.gson.JsonObject;
import com.jigneshgaming.frax.config.ConfigManager;
import java.util.function.LongSupplier;

/** Session and lifetime play time, shared across versions. */
public final class PlaytimeTracker {
    private final ConfigManager config;
    private final LongSupplier clock;
    private final long start;
    private final long storedSeconds;
    private long lastSave;

    public PlaytimeTracker(ConfigManager config, LongSupplier clock) {
        this.config = config;
        this.clock = clock;
        this.start = clock.getAsLong();
        this.lastSave = start;
        JsonObject o = config.read(config.sharedFile("stats.json"));
        long stored = 0;
        try {
            stored = o.has("playSeconds") ? Math.max(0, o.get("playSeconds").getAsLong()) : 0;
        } catch (RuntimeException ignored) {
            // Invalid value; start again.
        }
        this.storedSeconds = stored;
    }

    public long sessionSeconds() {
        return (clock.getAsLong() - start) / 1000;
    }

    public long totalSeconds() {
        return storedSeconds + sessionSeconds();
    }

    public void tick() {
        if (clock.getAsLong() - lastSave > 60_000) {
            save();
        }
    }

    public void save() {
        lastSave = clock.getAsLong();
        JsonObject o = new JsonObject();
        o.addProperty("playSeconds", totalSeconds());
        config.write(config.sharedFile("stats.json"), o);
    }
}
