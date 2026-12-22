package com.jigneshgaming.frax.util;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.LongSupplier;

/** Clicks in the last second for each mouse button. */
public final class ClickTracker {
    private final Deque<Long> left = new ArrayDeque<>();
    private final Deque<Long> right = new ArrayDeque<>();
    private final LongSupplier clock;

    public ClickTracker(LongSupplier clock) {
        this.clock = clock;
    }

    public void click(int button) {
        if (button == 0) {
            left.add(clock.getAsLong());
        } else if (button == 1) {
            right.add(clock.getAsLong());
        }
    }

    private int count(Deque<Long> q) {
        long cutoff = clock.getAsLong() - 1000;
        while (!q.isEmpty() && q.peekFirst() <= cutoff) {
            q.pollFirst();
        }
        return q.size();
    }

    public int left() {
        return count(left);
    }

    public int right() {
        return count(right);
    }
}
