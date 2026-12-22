package com.jigneshgaming.frax.util;

/** Hits landed in a row; reset by taking damage or a 3 second gap. */
public final class ComboTracker {
    private static final long TIMEOUT_TICKS = 60;
    private int count;
    private long lastHit;
    private int lastTarget = Integer.MIN_VALUE;
    private long tick;
    private int lastHurt;

    public void hit(int targetId) {
        // Ignore repeat swings inside the invulnerability window on the same target.
        if (targetId == lastTarget && tick - lastHit < 10 && count > 0) {
            return;
        }
        count++;
        lastHit = tick;
        lastTarget = targetId;
    }

    public void tick(int hurtTime) {
        tick++;
        if (hurtTime > lastHurt || tick - lastHit > TIMEOUT_TICKS) {
            count = 0;
        }
        lastHurt = hurtTime;
    }

    public int count() {
        return count;
    }
}
