package com.atharva.rama.sriramakoti;

import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** In-memory preferences for JVM tests. Edits take effect on apply or commit. */
public class FakeSharedPreferences implements SharedPreferences {

    private final Map<String, Object> values = new HashMap<>();

    @SuppressWarnings("unchecked")
    private <T> T get(String key, T fallback) {
        return values.containsKey(key) ? (T) values.get(key) : fallback;
    }

    @Override
    public Map<String, ?> getAll() {
        return new HashMap<>(values);
    }

    @Override
    public String getString(String key, String fallback) {
        return get(key, fallback);
    }

    @Override
    public Set<String> getStringSet(String key, Set<String> fallback) {
        return get(key, fallback);
    }

    @Override
    public int getInt(String key, int fallback) {
        return get(key, fallback);
    }

    @Override
    public long getLong(String key, long fallback) {
        return get(key, fallback);
    }

    @Override
    public float getFloat(String key, float fallback) {
        return get(key, fallback);
    }

    @Override
    public boolean getBoolean(String key, boolean fallback) {
        return get(key, fallback);
    }

    @Override
    public boolean contains(String key) {
        return values.containsKey(key);
    }

    @Override
    public Editor edit() {
        return new FakeEditor();
    }

    @Override
    public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        throw new UnsupportedOperationException();
    }

    private final class FakeEditor implements Editor {
        private final Map<String, Object> changes = new HashMap<>();

        private Editor put(String key, Object value) {
            changes.put(key, value);
            return this;
        }

        @Override
        public Editor putString(String key, String value) {
            return put(key, value);
        }

        @Override
        public Editor putStringSet(String key, Set<String> value) {
            return put(key, value);
        }

        @Override
        public Editor putInt(String key, int value) {
            return put(key, value);
        }

        @Override
        public Editor putLong(String key, long value) {
            return put(key, value);
        }

        @Override
        public Editor putFloat(String key, float value) {
            return put(key, value);
        }

        @Override
        public Editor putBoolean(String key, boolean value) {
            return put(key, value);
        }

        @Override
        public Editor remove(String key) {
            return put(key, null);
        }

        @Override
        public Editor clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean commit() {
            changes.forEach((key, value) -> {
                if (value == null) {
                    values.remove(key);
                } else {
                    values.put(key, value);
                }
            });
            return true;
        }

        @Override
        public void apply() {
            commit();
        }
    }
}
