package com.atharva.rama.sriramakoti;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Persisted progress counter toward the koti goal.
 */
public final class CounterStore {

    private static final String PREFS = "counter_store";
    private static final String KEY_TOTAL = "total_count";
    private static final String KEY_IMPORTED = "imported_from_png";

    private static CounterStore instance;

    private final SharedPreferences prefs;

    private CounterStore(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static synchronized CounterStore getInstance(Context context) {
        if (instance == null) {
            instance = new CounterStore(context);
        }
        return instance;
    }

    public synchronized void importFromPngCountIfNeeded(Context context) {
        if (prefs.getBoolean(KEY_IMPORTED, false)) {
            return;
        }
        int pngCount = SriramaUtility.getInstance(context).getPngFileCount();
        if (pngCount > 0) {
            setTotalCount(pngCount);
        }
        prefs.edit().putBoolean(KEY_IMPORTED, true).apply();
    }

    public long getTotalCount() {
        return prefs.getLong(KEY_TOTAL, 0L);
    }

    public void setTotalCount(long count) {
        prefs.edit().putLong(KEY_TOTAL, Math.max(0, count)).apply();
    }

    public void add(int delta) {
        if (delta <= 0) {
            return;
        }
        setTotalCount(getTotalCount() + delta);
    }

    public String getDisplayText() {
        return ProgressCounterFormat.format(getTotalCount(), Constants.KOTI_GOAL);
    }
}