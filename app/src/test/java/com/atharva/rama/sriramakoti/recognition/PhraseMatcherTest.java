package com.atharva.rama.sriramakoti.recognition;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.BeforeClass;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Runs against the real catalog file that ships in the app. */
public class PhraseMatcherTest {

    private static PhraseCatalog catalog;
    private static PhraseMatcher matcher;

    @BeforeClass
    public static void loadCatalog() throws Exception {
        byte[] json = Files.readAllBytes(Paths.get("src/main/assets/naam_catalog.json"));
        catalog = PhraseCatalogParser.parse(new String(json, StandardCharsets.UTF_8));
        matcher = new PhraseMatcher(catalog);
    }

    private static void assertCounts(String expectedId, String... writings) {
        for (String writing : writings) {
            PhraseMatcher.Match match = matcher.match(Collections.singletonList(writing));
            assertNotNull("Should count: " + writing, match);
            assertEquals(writing, expectedId, match.phrase.id);
        }
    }

    private static void assertNotCounted(String... writings) {
        for (String writing : writings) {
            assertNull("Should not count: " + writing, matcher.match(Collections.singletonList(writing)));
        }
    }

    @Test
    public void everySpellingBelongsToExactlyOneName() {
        Map<String, String> owner = new HashMap<>();
        for (PhraseCatalog.Phrase phrase : catalog.getPhrases()) {
            for (String alias : phrase.aliases) {
                String spelling = PhraseMatcher.normalize(alias).replace(" ", "");
                String other = owner.put(spelling, phrase.id);
                if (other != null) {
                    assertEquals("Shared spelling: " + alias, other, phrase.id);
                }
                assertCounts(phrase.id, alias, alias.replace(" ", ""));
            }
        }
    }

    @Test
    public void everyNameHasASpellingInEveryScript() {
        String[] scripts = {"LATIN", "DEVANAGARI", "TELUGU", "TAMIL", "KANNADA", "MALAYALAM",
                "BENGALI", "GUJARATI", "GURMUKHI", "ORIYA"};
        for (PhraseCatalog.Phrase phrase : catalog.getPhrases()) {
            for (String script : scripts) {
                Character.UnicodeScript wanted = Character.UnicodeScript.valueOf(script);
                boolean found = phrase.aliases.stream().anyMatch(alias -> alias.codePoints().allMatch(c ->
                        Character.UnicodeScript.of(c) == wanted
                                || Character.UnicodeScript.of(c) == Character.UnicodeScript.COMMON
                                || Character.UnicodeScript.of(c) == Character.UnicodeScript.INHERITED));
                assertEquals(phrase.id + " in " + script, true, found);
            }
        }
    }

    @Test
    public void fullNameCounts() {
        assertCounts("sri_rama", "SriRama", "Sri Rama", "sri  rama", "SHRI RAM", "Sri Rama ji",
                "శ్రీరామ", "श्री राम", "ஸ்ரீ ராம", "ಶ್ರೀರಾಮ", "ശ്രീരാമ");
        assertCounts("sri_sai", "SriSai", "Shri Sai", "శ్రీసాయి", "श्री साई", "ஸ்ரீ சாய்", "ಶ್ರೀ ಸಾಯಿ");
        assertCounts("om_namah_shivaya", "Om Namah Sivaya", "ॐ नमः शिवाय", "ఓం నమః శివాయ", "ஓம் நமசிவாய");
        assertCounts("govinda", "Govinda", "గోవింద", "गोविन्द");
    }

    @Test
    public void partOfANameDoesNotCount() {
        assertNotCounted("Rama", "rama", "రామ", "राम", "ராம", "ರಾಮ", "രാമ",
                "Sai", "సాయి", "साई", "சாய்", "ಸಾಯಿ",
                "Sri", "శ్రీ", "s", "r", "Om", "ॐ", "Krishna", "Radhe", "Om Namo", "Namah");
    }

    @Test
    public void longerWordThatStartsWithANameDoesNotCount() {
        assertNotCounted("Sri Ramesh", "Sri Ramana", "Srirampur", "Govindaraju", "శ్రీరాములు");
    }

    @Test
    public void longestNameWins() {
        assertCounts("sri_rama_jayam", "Sri Rama Jayam", "SriRamaJayam", "శ్రీ రామ జయం", "ஸ்ரீ ராம ஜெயம்");
        assertCounts("om_namo_bhagavate_vasudevaya", "Om Namo Bhagavate Vasudevaya");
        assertCounts("om_sai_ram", "Om Sai Ram", "ఓం సాయిరామ్");
    }

    @Test
    public void visargaReadAsColonStillCounts() {
        assertCounts("om_namah_shivaya", "ॐ नम: शिवाय", "ఓం నమ: శివాయ");
        assertCounts("sri_matre_namah", "श्री मात्रे नम:", "శ్రీ మాత్రే నమః");
    }

    @Test
    public void punctuationAndInvisibleJoinersAreIgnored() {
        assertCounts("sri_rama", "Sri, Rama!", "Sri-Rama", "श्\u200Dरी राम", "श्री राम।");
    }

    @Test
    public void firstCandidateWithANameDecides() {
        PhraseMatcher.Match match = matcher.match(Arrays.asList("Sri Rana", "Sri Rama", "Sri Sai"));
        assertEquals("sri_rama", match.phrase.id);
        assertEquals("Sri Rama", match.recognizedText);
    }

    @Test
    public void nothingReadDoesNotCount() {
        assertNull(matcher.match(null));
        assertNull(matcher.match(Collections.emptyList()));
        assertNotCounted("", "   ", "...");
    }
}
