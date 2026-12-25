package com.atharva.rama.sriramakoti.progress;

import static org.junit.Assert.assertEquals;

import com.atharva.rama.sriramakoti.FakeSharedPreferences;

import org.junit.Test;

public class ProgressCounterTest {

    private final FakeSharedPreferences prefs = new FakeSharedPreferences();
    private final ProgressCounter counter = new ProgressCounter(prefs);

    @Test
    public void eachNameHasItsOwnTotal() {
        counter.addOne("sri_rama");
        counter.addOne("sri_rama");
        counter.addOne("govinda");
        assertEquals(2, counter.getTotal("sri_rama"));
        assertEquals(1, counter.getTotal("govinda"));
        assertEquals(0, counter.getTotal("sri_sai"));
    }

    @Test
    public void totalsSurviveARestart() {
        counter.addOne("govinda");
        assertEquals(1, new ProgressCounter(prefs).getTotal("govinda"));
    }

    @Test
    public void oldTotalMovesToOneNameOnce() {
        prefs.edit().putLong("total_count", 108).putBoolean("imported_from_png", true).apply();
        counter.importOldTotal("sri_sai", () -> 999);
        counter.importOldTotal("sri_sai", () -> 999);
        assertEquals(108, counter.getTotal("sri_sai"));
        assertEquals(0, counter.getTotal("sri_rama"));
    }

    @Test
    public void savedImagesAreImportedOnlyWhenNothingWasCountedBefore() {
        counter.importOldTotal("sri_rama", () -> 7);
        counter.importOldTotal("sri_rama", () -> 50);
        assertEquals(7, counter.getTotal("sri_rama"));
    }
}
