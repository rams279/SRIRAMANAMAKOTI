package com.atharva.rama.sriramakoti.recognition;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Finds which japa name was written, from the recognizer's candidate texts.
 *
 * <p>Only whole words count: one word, or consecutive words joined together, must equal a full
 * spelling. "SriRama" and "Sri Rama ji" match Sri Rama; "Rama", "Sri" and "Sri Ramesh" do not.
 */
public final class PhraseMatcher {

    /**
     * Invisible joiners, and the visarga of each script. The visarga is dropped because the
     * recognizer often returns it as a colon.
     */
    private static final Pattern IGNORED = Pattern.compile(
            "[\\p{Cf}:\\u0903\\u0983\\u0A03\\u0A83\\u0B03\\u0B83\\u0C03\\u0C83\\u0D03]");
    private static final Pattern SEPARATORS = Pattern.compile("[^\\p{L}\\p{M}\\p{N}]+");

    private final Map<String, PhraseCatalog.Phrase> phraseBySpelling = new HashMap<>();
    private final int longestSpelling;

    public PhraseMatcher(PhraseCatalog catalog) {
        int longest = 0;
        for (PhraseCatalog.Phrase phrase : catalog.getPhrases()) {
            for (String alias : phrase.aliases) {
                String spelling = normalize(alias).replace(" ", "");
                if (!spelling.isEmpty()) {
                    phraseBySpelling.put(spelling, phrase);
                    longest = Math.max(longest, spelling.length());
                }
            }
        }
        longestSpelling = longest;
    }

    /**
     * Returns the match for the best candidate that contains a full name, or null. When a
     * candidate contains several names the longest wins, so "Sri Rama Jayam" is never "Sri Rama".
     */
    public Match match(List<String> candidates) {
        if (candidates == null) {
            return null;
        }
        for (String candidate : candidates) {
            PhraseCatalog.Phrase phrase = longestNameIn(candidate);
            if (phrase != null) {
                return new Match(phrase, candidate);
            }
        }
        return null;
    }

    private PhraseCatalog.Phrase longestNameIn(String text) {
        String normalized = normalize(text);
        if (normalized.isEmpty()) {
            return null;
        }
        String[] words = normalized.split(" ");
        PhraseCatalog.Phrase best = null;
        int bestLength = 0;
        for (int start = 0; start < words.length; start++) {
            StringBuilder joined = new StringBuilder();
            for (int end = start; end < words.length; end++) {
                joined.append(words[end]);
                if (joined.length() > longestSpelling) {
                    break;
                }
                PhraseCatalog.Phrase phrase = phraseBySpelling.get(joined.toString());
                if (phrase != null && joined.length() > bestLength) {
                    best = phrase;
                    bestLength = joined.length();
                }
            }
        }
        return best;
    }

    /** Lower-case words separated by single spaces, without punctuation. */
    static String normalize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String composed = Normalizer.normalize(text, Normalizer.Form.NFC);
        String visible = IGNORED.matcher(composed).replaceAll("");
        return SEPARATORS.matcher(visible).replaceAll(" ").trim().toLowerCase(Locale.ROOT);
    }

    public static final class Match {
        public final PhraseCatalog.Phrase phrase;
        public final String recognizedText;

        Match(PhraseCatalog.Phrase phrase, String recognizedText) {
            this.phrase = phrase;
            this.recognizedText = recognizedText;
        }
    }
}
