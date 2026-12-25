package com.atharva.rama.sriramakoti.recognition;

import android.content.Context;
import android.util.Log;

import com.atharva.rama.sriramakoti.common.AppConstants;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The likhita japa names the app can count and the languages it can read.
 */
public final class PhraseCatalog {

    public static final String DEFAULT_PHRASE_ID = "sri_rama";
    public static final String DEFAULT_LANGUAGE_TAG = "en-US";

    private static final String ASSET_NAME = "naam_catalog.json";

    private static PhraseCatalog instance;

    private final List<Phrase> phrases;
    private final List<Language> languages;
    private final Map<String, Phrase> phraseById = new LinkedHashMap<>();

    PhraseCatalog(List<Phrase> phrases, List<Language> languages) {
        this.phrases = Collections.unmodifiableList(phrases);
        this.languages = Collections.unmodifiableList(languages);
        for (Phrase phrase : phrases) {
            phraseById.put(phrase.id, phrase);
        }
    }

    public static synchronized PhraseCatalog getInstance(Context context) {
        if (instance == null) {
            instance = loadFromAssets(context.getApplicationContext());
        }
        return instance;
    }

    private static PhraseCatalog loadFromAssets(Context context) {
        try (InputStream in = context.getAssets().open(ASSET_NAME);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line).append('\n');
            }
            return PhraseCatalogParser.parse(json.toString());
        } catch (Exception e) {
            Log.e(AppConstants.LOG_TAG, "Could not read " + ASSET_NAME, e);
            return PhraseCatalogParser.fallback();
        }
    }

    public List<Phrase> getPhrases() {
        return phrases;
    }

    public List<Language> getLanguages() {
        return languages;
    }

    /** Returns the phrase, or null when the id is not in the catalog. */
    public Phrase getPhrase(String id) {
        return phraseById.get(id);
    }

    /**
     * Maps any language tag (a phone locale, or a tag stored by an older version such as
     * {@code te-IN}) to a supported one. Falls back to English.
     */
    public String supportedLanguageTag(String tag) {
        if (tag == null || tag.isEmpty()) {
            return DEFAULT_LANGUAGE_TAG;
        }
        for (Language language : languages) {
            if (language.tag.equalsIgnoreCase(tag)) {
                return language.tag;
            }
        }
        String base = baseLanguage(tag);
        for (Language language : languages) {
            if (baseLanguage(language.tag).equals(base)) {
                return language.tag;
            }
        }
        return DEFAULT_LANGUAGE_TAG;
    }

    private static String baseLanguage(String tag) {
        int dash = tag.indexOf('-');
        return (dash < 0 ? tag : tag.substring(0, dash)).toLowerCase(Locale.ROOT);
    }

    public static final class Phrase {
        public final String id;
        public final String displayEn;
        public final List<String> aliases;

        Phrase(String id, String displayEn, List<String> aliases) {
            this.id = id;
            this.displayEn = displayEn;
            this.aliases = Collections.unmodifiableList(aliases);
        }
    }

    public static final class Language {
        public final String tag;
        public final String label;

        Language(String tag, String label) {
            this.tag = tag;
            this.label = label;
        }
    }
}
