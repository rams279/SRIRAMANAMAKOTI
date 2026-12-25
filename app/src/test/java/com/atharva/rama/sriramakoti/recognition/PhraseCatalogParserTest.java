package com.atharva.rama.sriramakoti.recognition;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

import java.util.Arrays;

public class PhraseCatalogParserTest {

    private static final String JSON = "{"
            + "\"phrases\":[{\"id\":\"sri_sai\",\"displayEn\":\"Sri Sai\","
            + "\"aliases\":[\"{Sri|Shri} Sai\",\"SAIRAM\"]}],"
            + "\"languages\":[{\"tag\":\"en-US\",\"label\":\"English\"},"
            + "{\"tag\":\"te\",\"label\":\"Telugu\"}]}";

    @Test
    public void parse_readsPhrasesAndLanguages() throws Exception {
        PhraseCatalog catalog = PhraseCatalogParser.parse(JSON);
        assertEquals(1, catalog.getPhrases().size());
        assertEquals(Arrays.asList("Sri Sai", "Shri Sai", "SAIRAM"), catalog.getPhrase("sri_sai").aliases);
        assertEquals("te", catalog.getLanguages().get(1).tag);
    }

    @Test
    public void expandAlternatives_combinesGroups() {
        assertEquals(Arrays.asList("a c", "a d", "b c", "b d"),
                PhraseCatalogParser.expandAlternatives("{a|b} {c|d}"));
        assertEquals(Arrays.asList("x plain"), PhraseCatalogParser.expandAlternatives("x plain"));
    }

    @Test
    public void expandAlternatives_rejectsUnclosedGroup() {
        assertThrows(IllegalArgumentException.class,
                () -> PhraseCatalogParser.expandAlternatives("{a|b"));
    }

    @Test
    public void fallback_providesSriRamaInEnglish() {
        PhraseCatalog catalog = PhraseCatalogParser.fallback();
        assertEquals("sri_rama", catalog.getPhrases().get(0).id);
        assertEquals("en-US", catalog.getLanguages().get(0).tag);
    }

    @Test
    public void supportedLanguageTag_mapsOldAndPhoneTags() throws Exception {
        PhraseCatalog catalog = PhraseCatalogParser.parse(JSON);
        assertEquals("te", catalog.supportedLanguageTag("te"));
        assertEquals("te", catalog.supportedLanguageTag("te-IN"));
        assertEquals("en-US", catalog.supportedLanguageTag("en-IN"));
        assertEquals("en-US", catalog.supportedLanguageTag("fr-FR"));
        assertEquals("en-US", catalog.supportedLanguageTag(null));
    }
}
