package com.atharva.rama.sriramakoti.prefs;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * User choices: language, japa names to count, PNG saving, and the print position.
 */
public final class AppSettings {

    private static final String PREFS = "user_preferences";
    private static final String KEY_SETUP_COMPLETE = "setup_complete";
    private static final String KEY_ENABLED_NAMES = "enabled_name_ids";
    private static final String KEY_LAST_COUNTED_NAME = "last_counted_name_id";
    private static final String KEY_LANGUAGE = "recognition_language";
    private static final String KEY_SAVE_PNG = "save_png_enabled";
    private static final String KEY_LAST_PRINTED_INDEX = "last_printed_index";
    /** Single target name used before names had their own toggles and totals. */
    private static final String KEY_OLD_TARGET = "target_phrase_id";

    private static final String DEFAULT_NAME_ID = "sri_rama";

    private static AppSettings instance;

    private final SharedPreferences prefs;

    AppSettings(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    public static synchronized AppSettings getInstance(Context context) {
        if (instance == null) {
            instance = new AppSettings(context.getApplicationContext()
                    .getSharedPreferences(PREFS, Context.MODE_PRIVATE));
        }
        return instance;
    }

    public boolean isSetupComplete() {
        return prefs.getBoolean(KEY_SETUP_COMPLETE, false);
    }

    public void setSetupComplete() {
        prefs.edit().putBoolean(KEY_SETUP_COMPLETE, true).apply();
    }

    /** Names that count when written. Never empty. */
    public Set<String> getEnabledNameIds() {
        Set<String> stored = prefs.getStringSet(KEY_ENABLED_NAMES, null);
        if (stored == null || stored.isEmpty()) {
            return Collections.singleton(getOldTargetNameId());
        }
        return new LinkedHashSet<>(stored);
    }

    /** Stores the names to count. Returns false, changing nothing, when none is left on. */
    public boolean setEnabledNameIds(Set<String> ids) {
        if (ids.isEmpty()) {
            return false;
        }
        prefs.edit().putStringSet(KEY_ENABLED_NAMES, new LinkedHashSet<>(ids)).apply();
        return true;
    }

    /** Id of the name counted most recently, or null. */
    public String getLastCountedNameId() {
        return prefs.getString(KEY_LAST_COUNTED_NAME, null);
    }

    public void setLastCountedNameId(String id) {
        prefs.edit().putString(KEY_LAST_COUNTED_NAME, id).apply();
    }

    /** The stored tag, or null before setup. May be a tag this version no longer lists. */
    public String getLanguageTag() {
        return prefs.getString(KEY_LANGUAGE, null);
    }

    public void setLanguageTag(String tag) {
        prefs.edit().putString(KEY_LANGUAGE, tag).apply();
    }

    public boolean isSavePngEnabled() {
        return prefs.getBoolean(KEY_SAVE_PNG, false);
    }

    public void setSavePngEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_SAVE_PNG, enabled).apply();
    }

    public int getLastPrintedIndex() {
        return prefs.getInt(KEY_LAST_PRINTED_INDEX, 0);
    }

    public void setLastPrintedIndex(int index) {
        prefs.edit().putInt(KEY_LAST_PRINTED_INDEX, Math.max(0, index)).apply();
    }

    /** The name an old single total belongs to. */
    public String getOldTargetNameId() {
        return prefs.getString(KEY_OLD_TARGET, DEFAULT_NAME_ID);
    }

    public void removeOldTarget() {
        prefs.edit().remove(KEY_OLD_TARGET).apply();
    }
}
