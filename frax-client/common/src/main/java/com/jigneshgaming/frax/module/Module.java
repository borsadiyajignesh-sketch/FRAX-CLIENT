package com.jigneshgaming.frax.module;

import com.jigneshgaming.frax.FraxClient;
import com.jigneshgaming.frax.platform.Canvas;
import com.jigneshgaming.frax.util.Keys;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** A toggleable client feature. Failures disable the module instead of crashing the game. */
public abstract class Module {
    private static final Logger LOG = LoggerFactory.getLogger("FRAX");
    private static final int MAX_ERRORS = 3;

    public final String id;
    public final String name;
    public final String description;
    public final Category category;
    public final boolean defaultEnabled;
    public final Setting.Key toggleKey;
    private final List<Setting<?>> settings = new ArrayList<>();
    protected FraxClient frax;
    private boolean enabled;
    public boolean favorite;
    private String blockedReason;
    private String error;
    private int errors;

    protected Module(String id, String name, String description, Category category, boolean defaultEnabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.defaultEnabled = defaultEnabled;
        this.toggleKey = new Setting.Key("toggleKey", "Toggle key", Keys.NONE);
    }

    void attach(FraxClient client) {
        this.frax = client;
    }

    protected <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    public List<Setting<?>> settings() {
        return Collections.unmodifiableList(settings);
    }

    public Setting<?> setting(String settingId) {
        return settings.stream().filter(s -> s.id.equals(settingId)).findFirst().orElse(null);
    }

    public boolean enabled() {
        return enabled;
    }

    /** Why the module cannot be used on this installation, or {@code null}. */
    public String blockedReason() {
        return blockedReason != null ? blockedReason : error;
    }

    public void block(String reason) {
        blockedReason = reason;
        if (reason != null && enabled) {
            setEnabled(false);
        }
    }

    public void setEnabled(boolean value) {
        if (value == enabled || (value && blockedReason != null)) {
            return;
        }
        enabled = value;
        if (value) {
            errors = 0;
            error = null;
        }
        guard(value ? this::onEnable : this::onDisable);
    }

    /** Runs module code, isolating exceptions. */
    public void guard(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException | LinkageError e) {
            LOG.error("[FRAX] module {} failed", id, e);
            if (++errors >= MAX_ERRORS) {
                enabled = false;
                error = "Disabled after errors: " + e.getClass().getSimpleName();
            }
            if (frax != null) {
                frax.recordModuleError(id, e);
            }
        }
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    public void onTick() {
    }

    /** Undo temporary changes before the game exits; the module stays enabled. */
    public void onShutdown() {
    }

    /** World-space markers projected onto the screen, drawn under the HUD. */
    public void onOverlay(Canvas canvas) {
    }

    public void resetSettings() {
        settings.forEach(Setting::reset);
        toggleKey.reset();
    }

    /** Extra text shown in the module's settings panel. */
    public String note() {
        return null;
    }
}
