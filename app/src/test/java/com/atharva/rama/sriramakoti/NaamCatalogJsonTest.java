package com.atharva.rama.sriramakoti;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class NaamCatalogJsonTest {

    @Test
    public void parse_readsPhrasesAndLanguages() throws Exception {
        String json = "{"
                + "\"phrases\":[{\"id\":\"sri_sai\",\"displayEn\":\"Sri Sai\","
                + "\"aliases\":[\"Sai\",\"SRI SAI\"]}],"
                + "\"languages\":[{\"tag\":\"te-IN\",\"label\":\"Telugu\"}"
                + "]}";
        NaamCatalogJson parsed = NaamCatalogJson.parse(json);
        assertEquals(1, parsed.phrases.size());
        assertEquals("sri_sai", parsed.phrases.get(0).id);
        assertEquals(2, parsed.phrases.get(0).aliases.size());
        assertEquals("te-IN", parsed.languages.get(0).tag);
        assertNotNull(parsed.phraseById.get("sri_sai"));
    }

    @Test
    public void fallback_providesSriRamaDefault() {
        NaamCatalogJson parsed = NaamCatalogJson.fallback();
        assertEquals(1, parsed.phrases.size());
        assertEquals("sri_rama", parsed.phrases.get(0).id);
        assertEquals("en-US", parsed.languages.get(0).tag);
    }
}