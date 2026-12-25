package com.atharva.rama.sriramakoti;

import java.util.Arrays;
import java.util.Locale;

/**
 * Filters and sorts PNG file names from a directory listing.
 */
public final class PngFileNameFilter {

    private PngFileNameFilter() {
    }

    public static String[] fromDirectoryListing(String[] listed) {
        if (listed == null || listed.length == 0) {
            return new String[0];
        }
        return Arrays.stream(listed)
                .filter(name -> name != null && name.toLowerCase(Locale.US).endsWith(".png"))
                .sorted()
                .toArray(String[]::new);
    }
}