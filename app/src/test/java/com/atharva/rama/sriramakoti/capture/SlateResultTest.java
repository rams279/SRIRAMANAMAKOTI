package com.atharva.rama.sriramakoti.capture;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.atharva.rama.sriramakoti.recognition.PhraseMatcher;
import com.atharva.rama.sriramakoti.recognition.TestCatalogs;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class SlateResultTest {

    private final PhraseMatcher matcher = TestCatalogs.ramaAndJayam();
    private final Set<String> onlyRama = Collections.singleton("sri_rama");

    private SlateResult decide(String... candidates) {
        List<String> read = Arrays.asList(candidates);
        return SlateResult.decide(1, read, matcher, onlyRama);
    }

    @Test
    public void nameThatIsOnIsCounted() {
        SlateResult result = decide("Sri Rama");
        assertEquals(SlateResult.Kind.COUNTED, result.kind);
        assertEquals("sri_rama", result.phrase.id);
    }

    @Test
    public void nameThatIsOffIsNotCountedAsAShorterName() {
        SlateResult result = decide("Sri Rama Jayam");
        assertEquals(SlateResult.Kind.SWITCHED_OFF, result.kind);
        assertEquals("sri_rama_jayam", result.phrase.id);
    }

    @Test
    public void otherTextShowsWhatWasRead() {
        SlateResult result = decide("Rama", "Rana");
        assertEquals(SlateResult.Kind.NOT_RECOGNIZED, result.kind);
        assertEquals("Rama", result.recognizedText);
        assertNull(result.phrase);
    }

    @Test
    public void nothingReadIsNotRecognized() {
        SlateResult result = decide();
        assertEquals(SlateResult.Kind.NOT_RECOGNIZED, result.kind);
        assertEquals("", result.recognizedText);
    }
}
