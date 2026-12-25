package com.atharva.rama.sriramakoti.recognition;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Parses {@code naam_catalog.json}.
 *
 * <p>An alias may list alternatives in braces: {@code "{Sri|Shri} {Rama|Ram}"} stands for four
 * spellings. Groups cannot be nested.
 */
final class PhraseCatalogParser {

    private PhraseCatalogParser() {
    }

    static PhraseCatalog parse(String json) throws JSONException {
        JSONObject root = new JSONObject(json);

        List<PhraseCatalog.Phrase> phrases = new ArrayList<>();
        JSONArray phraseArray = root.getJSONArray("phrases");
        for (int i = 0; i < phraseArray.length(); i++) {
            JSONObject phrase = phraseArray.getJSONObject(i);
            JSONArray aliasArray = phrase.getJSONArray("aliases");
            List<String> aliases = new ArrayList<>();
            for (int j = 0; j < aliasArray.length(); j++) {
                aliases.addAll(expandAlternatives(aliasArray.getString(j)));
            }
            phrases.add(new PhraseCatalog.Phrase(
                    phrase.getString("id"), phrase.getString("displayEn"), aliases));
        }

        List<PhraseCatalog.Language> languages = new ArrayList<>();
        JSONArray languageArray = root.getJSONArray("languages");
        for (int i = 0; i < languageArray.length(); i++) {
            JSONObject language = languageArray.getJSONObject(i);
            languages.add(new PhraseCatalog.Language(
                    language.getString("tag"), language.getString("label")));
        }
        return new PhraseCatalog(phrases, languages);
    }

    static PhraseCatalog fallback() {
        return new PhraseCatalog(
                Collections.singletonList(new PhraseCatalog.Phrase(
                        PhraseCatalog.DEFAULT_PHRASE_ID, "Sri Rama", Collections.singletonList("Sri Rama"))),
                Collections.singletonList(new PhraseCatalog.Language(
                        PhraseCatalog.DEFAULT_LANGUAGE_TAG, "English")));
    }

    static List<String> expandAlternatives(String pattern) {
        List<String> expanded = new ArrayList<>();
        expanded.add("");
        int position = 0;
        while (position < pattern.length()) {
            int open = pattern.indexOf('{', position);
            if (open < 0) {
                return appendToAll(expanded, pattern.substring(position));
            }
            int close = pattern.indexOf('}', open);
            if (close < 0) {
                throw new IllegalArgumentException("Missing } in alias: " + pattern);
            }
            expanded = appendToAll(expanded, pattern.substring(position, open));
            expanded = appendToAll(expanded, pattern.substring(open + 1, close).split("\\|"));
            position = close + 1;
        }
        return expanded;
    }

    private static List<String> appendToAll(List<String> prefixes, String... suffixes) {
        List<String> result = new ArrayList<>(prefixes.size() * suffixes.length);
        for (String prefix : prefixes) {
            for (String suffix : suffixes) {
                result.add(prefix + suffix);
            }
        }
        return result;
    }
}
