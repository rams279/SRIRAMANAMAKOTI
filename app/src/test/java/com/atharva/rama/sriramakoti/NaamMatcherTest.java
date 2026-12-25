package com.atharva.rama.sriramakoti;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class NaamMatcherTest {

    @Test
    public void normalize_collapsesLatinCaseAndSpaces() {
        assertEquals("sri rama", NaamMatcher.normalize("  Sri   Rama  "));
    }

    @Test
    public void normalize_preservesIndicCharacters() {
        String telugu = "శ్రీ రామ";
        assertEquals(telugu, NaamMatcher.normalize("  " + telugu + "  "));
    }

    @Test
    public void match_acceptsExactAlias() {
        NaamMatcher.MatchResult result = NaamMatcher.matchAgainstAliases(
                Collections.singletonList("rama"),
                "Sri Rama",
                Arrays.asList("Sri Rama", "Rama"));
        assertTrue(result.matched);
        assertEquals("Sri Rama", result.displayEn);
        assertEquals("rama", result.recognizedText);
    }

    @Test
    public void match_acceptsTeluguAlias() {
        List<String> aliases = Collections.singletonList("శ్రీ రామ");
        NaamMatcher.MatchResult result = NaamMatcher.matchAgainstAliases(
                Collections.singletonList("శ్రీ రామ"),
                "Sri Rama",
                aliases);
        assertTrue(result.matched);
    }

    @Test
    public void match_acceptsCandidateContainingAlias() {
        NaamMatcher.MatchResult result = NaamMatcher.matchAgainstAliases(
                Collections.singletonList("Sri Rama ji"),
                "Sri Rama",
                Collections.singletonList("sri rama"));
        assertTrue(result.matched);
    }

    @Test
    public void match_rejectsWrongTarget() {
        NaamMatcher.MatchResult result = NaamMatcher.matchAgainstAliases(
                Collections.singletonList("Sai"),
                "Sri Rama",
                Collections.singletonList("Sri Rama"));
        assertFalse(result.matched);
    }

    @Test
    public void match_rejectsEmptyCandidates() {
        NaamMatcher.MatchResult result = NaamMatcher.matchAgainstAliases(
                Collections.emptyList(),
                "Sri Rama",
                Collections.singletonList("Sri Rama"));
        assertFalse(result.matched);
    }

    @Test
    public void match_sriSaiAliases() {
        NaamMatcher.MatchResult result = NaamMatcher.matchAgainstAliases(
                Collections.singletonList("sai"),
                "Sri Sai",
                Arrays.asList("Sri Sai", "Sai", "साई"));
        assertTrue(result.matched);
        assertEquals("Sri Sai", result.displayEn);
    }
}