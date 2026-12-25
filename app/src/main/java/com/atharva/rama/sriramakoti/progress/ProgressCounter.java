package com.atharva.rama.sriramakoti.progress;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * One persisted total per japa name.
 */
public final class ProgressCounter {

    /** Counts PNG files saved before totals were stored. */
    public interface SavedImageCount {
        int count();
    }

    private static final String PREFS = "counter_store";
    private static final String KEY_NAME_TOTAL_PREFIX = "name_total_";
    /** Single total used before each name had its own. */
    private static final String KEY_OLD_TOTAL = "total_count";
    private static final String KEY_IMPORTED = "imported_from_png";

    private static ProgressCounter instance;

    private final SharedPreferences prefs;

    ProgressCounter(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    public static synchronized ProgressCounter getInstance(Context context) {
        if (instance == null) {
            instance = new ProgressCounter(context.getApplicationContext()
                    .getSharedPreferences(PREFS, Context.MODE_PRIVATE));
        }
        return instance;
    }

    /**
     * Moves an old single total to {@code nameId}. If totals were never stored, starts that name
     * from the number of images already on disk. Each step happens once.
     */
    public synchronized void importOldTotal(String nameId, SavedImageCount savedImages) {
        if (prefs.contains(KEY_OLD_TOTAL)) {
            long merged = getTotal(nameId) + prefs.getLong(KEY_OLD_TOTAL, 0L);
            prefs.edit()
                    .putLong(keyFor(nameId), merged)
                    .remove(KEY_OLD_TOTAL)
                    .putBoolean(KEY_IMPORTED, true)
                    .apply();
        } else if (!prefs.getBoolean(KEY_IMPORTED, false)) {
            SharedPreferences.Editor editor = prefs.edit().putBoolean(KEY_IMPORTED, true);
            int images = savedImages.count();
            if (images > 0) {
                editor.putLong(keyFor(nameId), getTotal(nameId) + images);
            }
            editor.apply();
        }
    }

    public synchronized long getTotal(String nameId) {
        return Math.max(0L, prefs.getLong(keyFor(nameId), 0L));
    }

    public synchronized void addOne(String nameId) {
        prefs.edit().putLong(keyFor(nameId), getTotal(nameId) + 1).apply();
    }

    private static String keyFor(String nameId) {
        return KEY_NAME_TOTAL_PREFIX + nameId;
    }
}
