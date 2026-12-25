package com.atharva.rama.sriramakoti;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * User settings for recognition target, language, PNG saving, and print cursor.
 */
public final class UserPreferences {

    private static final String PREFS = "user_preferences";
    private static final String KEY_TARGET_PHRASE = "target_phrase_id";
    private static final String KEY_LANGUAGE = "recognition_language";
    private static final String KEY_SAVE_PNG = "save_png_enabled";
    private static final String KEY_LAST_PRINTED_INDEX = "last_printed_index";

    private static UserPreferences instance;

    private final SharedPreferences prefs;

    private UserPreferences(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static synchronized UserPreferences getInstance(Context context) {
        if (instance == null) {
            instance = new UserPreferences(context);
        }
        return instance;
    }

    public String getTargetPhraseId() {
        return prefs.getString(KEY_TARGET_PHRASE, "sri_rama");
    }

    public void setTargetPhraseId(String id) {
        prefs.edit().putString(KEY_TARGET_PHRASE, id).apply();
    }

    public String getRecognitionLanguageTag() {
        return prefs.getString(KEY_LANGUAGE, "en-US");
    }

    public void setRecognitionLanguageTag(String tag) {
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
}