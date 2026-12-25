package com.atharva.rama.sriramakoti;

/**
 * Formats the on-screen koti progress string.
 */
public final class ProgressCounterFormat {

    private ProgressCounterFormat() {
    }

    public static String format(long count, long goal) {
        long safeCount = Math.max(0, count);
        return safeCount + " / " + goal;
    }
}