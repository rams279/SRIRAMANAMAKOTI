package com.atharva.rama.sriramakoti.progress;

/**
 * Formats progress toward the koti goal.
 */
public final class ProgressLabel {

    private ProgressLabel() {
    }

    public static String format(long count, long goal) {
        return Math.max(0, count) + " / " + goal;
    }

    public static String format(String name, long count, long goal) {
        return name + ": " + format(count, goal);
    }
}
