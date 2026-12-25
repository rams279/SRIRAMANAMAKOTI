package com.atharva.rama.sriramakoti.prefs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.atharva.rama.sriramakoti.FakeSharedPreferences;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class AppSettingsTest {

    private final FakeSharedPreferences prefs = new FakeSharedPreferences();
    private final AppSettings settings = new AppSettings(prefs);

    @Test
    public void setupIsNeededOnlyOnce() {
        assertFalse(settings.isSetupComplete());
        settings.setSetupComplete();
        assertTrue(new AppSettings(prefs).isSetupComplete());
    }

    @Test
    public void sriRamaIsOnByDefault() {
        assertEquals(Collections.singleton("sri_rama"), settings.getEnabledNameIds());
    }

    @Test
    public void oldTargetIsOnByDefaultAfterAnUpgrade() {
        prefs.edit().putString("target_phrase_id", "sri_sai").apply();
        assertEquals(Collections.singleton("sri_sai"), settings.getEnabledNameIds());
    }

    @Test
    public void lastNameCannotBeSwitchedOff() {
        Set<String> names = new HashSet<>(Arrays.asList("govinda", "sri_sai"));
        assertTrue(settings.setEnabledNameIds(names));
        assertFalse(settings.setEnabledNameIds(Collections.emptySet()));
        assertEquals(names, settings.getEnabledNameIds());
    }

    @Test
    public void changingTheReturnedNamesDoesNotChangeTheSettings() {
        settings.setEnabledNameIds(Collections.singleton("govinda"));
        settings.getEnabledNameIds().add("sri_sai");
        assertEquals(Collections.singleton("govinda"), settings.getEnabledNameIds());
    }
}
