package com.jigneshgaming.frax.perf;

import com.jigneshgaming.frax.platform.GameOptions;
import com.jigneshgaming.frax.platform.Option;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * FRAX Smart Boost: lowers settings one step at a time while the frame rate is
 * below target and restores them when there is headroom again. Every change is
 * recorded so stopping puts the original values back.
 */
public final class AdaptiveController {
    private static final int LOW_SAMPLES = 3;
    private static final int HIGH_SAMPLES = 8;
    private static final int COOLDOWN = 4;

    private record Change(Option option, double previous, double applied) {
    }

    private final GameOptions options;
    private final Deque<Change> changes = new ArrayDeque<>();
    private int low;
    private int high;
    private int cooldown;

    public AdaptiveController(GameOptions options) {
        this.options = options;
    }

    public int steps() {
        return changes.size();
    }

    /** Feed one averaged FPS sample, roughly once per second. */
    public boolean sample(double fps, int targetFps, int minRenderDistance) {
        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        if (fps < targetFps * 0.85) {
            low++;
            high = 0;
        } else if (fps > targetFps * 1.25) {
            high++;
            low = 0;
        } else {
            low = 0;
            high = 0;
        }
        boolean changed = false;
        if (low >= LOW_SAMPLES) {
            changed = lower(minRenderDistance);
            low = 0;
        } else if (high >= HIGH_SAMPLES) {
            changed = raise();
            high = 0;
        }
        if (changed) {
            // Not saved: a crash then leaves the player's own settings on disk.
            cooldown = COOLDOWN;
        }
        return changed;
    }

    private boolean lower(int minRenderDistance) {
        return step(Option.PARTICLES, options.get(Option.PARTICLES) + 1)
                || step(Option.CLOUDS, 0)
                || step(Option.ENTITY_SHADOWS, 0)
                || step(Option.ENTITY_DISTANCE, options.get(Option.ENTITY_DISTANCE) - 0.25)
                || step(Option.RENDER_DISTANCE, Math.max(minRenderDistance, options.get(Option.RENDER_DISTANCE) - 2))
                || step(Option.BIOME_BLEND, 0);
    }

    private boolean step(Option option, double value) {
        double current = options.get(option);
        double next = option.clamp(value);
        boolean lowers = option == Option.PARTICLES ? next > current : next < current;
        if (Double.isNaN(current) || !lowers) {
            return false;
        }
        options.set(option, next);
        changes.push(new Change(option, current, next));
        return true;
    }

    private boolean raise() {
        Change last = changes.poll();
        if (last == null) {
            return false;
        }
        // Respect manual edits the player made since we changed it.
        if (Math.abs(options.get(last.option()) - last.applied()) < 1e-6) {
            options.set(last.option(), last.previous());
        }
        return true;
    }

    public void restore() {
        while (raise()) {
            // Undo every change, newest first.
        }
        low = 0;
        high = 0;
        cooldown = 0;
        options.save();
    }
}
