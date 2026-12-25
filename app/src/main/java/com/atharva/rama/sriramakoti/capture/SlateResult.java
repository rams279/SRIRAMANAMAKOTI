package com.atharva.rama.sriramakoti.capture;

import com.atharva.rama.sriramakoti.recognition.PhraseCatalog;
import com.atharva.rama.sriramakoti.recognition.PhraseMatcher;

import java.util.List;
import java.util.Set;

/**
 * What a save did with one slate.
 */
final class SlateResult {

    enum Kind { COUNTED, SWITCHED_OFF, NOT_RECOGNIZED, FAILED }

    final int slateNumber;
    final Kind kind;
    /** The detected name; null unless COUNTED or SWITCHED_OFF. */
    final PhraseCatalog.Phrase phrase;
    /** What the recognizer read; empty when it read nothing. */
    final String recognizedText;

    private SlateResult(int slateNumber, Kind kind, PhraseCatalog.Phrase phrase, String recognizedText) {
        this.slateNumber = slateNumber;
        this.kind = kind;
        this.phrase = phrase;
        this.recognizedText = recognizedText;
    }

    /** The name is detected first and only then checked against the names that are switched on. */
    static SlateResult decide(int slateNumber, List<String> candidates, PhraseMatcher matcher,
                              Set<String> enabledNameIds) {
        PhraseMatcher.Match match = matcher.match(candidates);
        if (match == null) {
            return new SlateResult(slateNumber, Kind.NOT_RECOGNIZED, null,
                    candidates.isEmpty() ? "" : candidates.get(0));
        }
        Kind kind = enabledNameIds.contains(match.phrase.id) ? Kind.COUNTED : Kind.SWITCHED_OFF;
        return new SlateResult(slateNumber, kind, match.phrase, match.recognizedText);
    }

    static SlateResult failed(int slateNumber) {
        return new SlateResult(slateNumber, Kind.FAILED, null, "");
    }
}
