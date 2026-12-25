package com.atharva.rama.sriramakoti;

import android.content.Context;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Loads target phrases and recognition languages from assets.
 */
public final class NaamCatalog {

    private static NaamCatalog instance;

    private final List<Phrase> phrases;
    private final List<Language> languages;
    private final Map<String, Phrase> phraseById;

    private NaamCatalog(Context context) {
        NaamCatalogJson parsed = loadFromAssets(context);
        phrases = parsed.phrases;
        languages = parsed.languages;
        phraseById = parsed.phraseById;
    }

    private static NaamCatalogJson loadFromAssets(Context context) {
        try (InputStream in = context.getAssets().open("naam_catalog.json");
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return NaamCatalogJson.parse(sb.toString());
        } catch (Exception e) {
            return NaamCatalogJson.fallback();
        }
    }

    public static synchronized NaamCatalog getInstance(Context context) {
        if (instance == null) {
            instance = new NaamCatalog(context.getApplicationContext());
        }
        return instance;
    }

    public List<Phrase> getPhrases() {
        return phrases;
    }

    public List<Language> getLanguages() {
        return languages;
    }

    public Phrase getPhrase(String id) {
        return phraseById.get(id);
    }

    public static final class Phrase {
        public final String id;
        public final String displayEn;
        public final List<String> aliases;

        Phrase(String id, String displayEn, List<String> aliases) {
            this.id = id;
            this.displayEn = displayEn;
            this.aliases = aliases;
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