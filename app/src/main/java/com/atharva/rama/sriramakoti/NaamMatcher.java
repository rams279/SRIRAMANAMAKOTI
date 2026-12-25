package com.atharva.rama.sriramakoti;

import android.text.TextUtils;

import java.text.Normalizer;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Compares recognition candidates to catalog aliases for a target phrase.
 */
public final class NaamMatcher {

    private final NaamCatalog catalog;

    public NaamMatcher(NaamCatalog catalog) {
        this.catalog = catalog;
    }

    public MatchResult match(List<String> candidates, String targetPhraseId) {
        NaamCatalog.Phrase phrase = catalog.getPhrase(targetPhraseId);
        if (phrase == null) {
            return MatchResult.noMatch();
        }
        return matchAgainstAliases(candidates, phrase.displayEn, phrase.aliases);
    }

    static MatchResult matchAgainstAliases(List<String> candidates, String displayEn, List<String> aliases) {
        if (candidates == null || candidates.isEmpty() || aliases == null) {
            return MatchResult.noMatch();
        }
        Set<String> normalizedAliases = new HashSet<>();
        for (String alias : aliases) {
            normalizedAliases.add(normalize(alias));
        }
        for (String raw : candidates) {
            String norm = normalize(raw);
            if (norm.isEmpty()) {
                continue;
            }
            if (normalizedAliases.contains(norm)) {
                return MatchResult.matched(displayEn, raw);
            }
            for (String alias : normalizedAliases) {
                if (norm.contains(alias) || alias.contains(norm)) {
                    return MatchResult.matched(displayEn, raw);
                }
            }
        }
        return MatchResult.noMatch();
    }

    static String normalize(String input) {
        if (TextUtils.isEmpty(input)) {
            return "";
        }
        String nfc = Normalizer.normalize(input.trim(), Normalizer.Form.NFC);
        nfc = nfc.replaceAll("\\s+", " ");
        if (isMostlyLatin(nfc)) {
            nfc = nfc.toLowerCase(Locale.US);
        }
        return nfc;
    }

    private static boolean isMostlyLatin(String s) {
        int latin = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) <= 127) {
                latin++;
            }
        }
        return latin * 2 >= s.length();
    }

    public static final class MatchResult {
        public final boolean matched;
        public final String displayEn;
        public final String recognizedText;

        private MatchResult(boolean matched, String displayEn, String recognizedText) {
            this.matched = matched;
            this.displayEn = displayEn;
            this.recognizedText = recognizedText;
        }

        static MatchResult matched(String displayEn, String recognizedText) {
            return new MatchResult(true, displayEn, recognizedText);
        }

        static MatchResult noMatch() {
            return new MatchResult(false, null, null);
        }
    }
}