package com.atharva.rama.sriramakoti.recognition;

/** Gives tests in other packages a small catalog. */
public final class TestCatalogs {

    private TestCatalogs() {
    }

    public static PhraseMatcher ramaAndJayam() {
        try {
            return new PhraseMatcher(PhraseCatalogParser.parse("{\"phrases\":["
                    + "{\"id\":\"sri_rama\",\"displayEn\":\"Sri Rama\",\"aliases\":[\"Sri Rama\"]},"
                    + "{\"id\":\"sri_rama_jayam\",\"displayEn\":\"Sri Rama Jayam\","
                    + "\"aliases\":[\"Sri Rama Jayam\"]}],\"languages\":[]}"));
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }
}
