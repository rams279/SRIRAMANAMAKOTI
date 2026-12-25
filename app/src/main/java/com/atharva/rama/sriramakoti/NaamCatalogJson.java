package com.atharva.rama.sriramakoti;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Parses {@code naam_catalog.json} structure from a JSON string.
 */
final class NaamCatalogJson {

    final List<NaamCatalog.Phrase> phrases;
    final List<NaamCatalog.Language> languages;
    final Map<String, NaamCatalog.Phrase> phraseById;

    private NaamCatalogJson(List<NaamCatalog.Phrase> phrases,
                            List<NaamCatalog.Language> languages,
                            Map<String, NaamCatalog.Phrase> phraseById) {
        this.phrases = phrases;
        this.languages = languages;
        this.phraseById = phraseById;
    }

    static NaamCatalogJson parse(String json) throws Exception {
        List<NaamCatalog.Phrase> loadedPhrases = new ArrayList<>();
        List<NaamCatalog.Language> loadedLanguages = new ArrayList<>();
        Map<String, NaamCatalog.Phrase> byId = new LinkedHashMap<>();

        JSONObject root = new JSONObject(json);
        JSONArray phraseArr = root.getJSONArray("phrases");
        for (int i = 0; i < phraseArr.length(); i++) {
            JSONObject o = phraseArr.getJSONObject(i);
            String id = o.getString("id");
            String displayEn = o.getString("displayEn");
            JSONArray aliasArr = o.getJSONArray("aliases");
            List<String> aliases = new ArrayList<>();
            for (int j = 0; j < aliasArr.length(); j++) {
                aliases.add(aliasArr.getString(j));
            }
            NaamCatalog.Phrase p = new NaamCatalog.Phrase(id, displayEn, aliases);
            loadedPhrases.add(p);
            byId.put(id, p);
        }
        JSONArray langArr = root.getJSONArray("languages");
        for (int i = 0; i < langArr.length(); i++) {
            JSONObject o = langArr.getJSONObject(i);
            loadedLanguages.add(new NaamCatalog.Language(o.getString("tag"), o.getString("label")));
        }
        return new NaamCatalogJson(
                Collections.unmodifiableList(loadedPhrases),
                Collections.unmodifiableList(loadedLanguages),
                Collections.unmodifiableMap(byId));
    }

    static NaamCatalogJson fallback() {
        NaamCatalog.Phrase fallback = new NaamCatalog.Phrase(
                "sri_rama", "Sri Rama", Collections.singletonList("Sri Rama"));
        Map<String, NaamCatalog.Phrase> byId = new LinkedHashMap<>();
        byId.put("sri_rama", fallback);
        return new NaamCatalogJson(
                Collections.singletonList(fallback),
                Collections.singletonList(new NaamCatalog.Language("en-US", "English")),
                Collections.unmodifiableMap(byId));
    }
}