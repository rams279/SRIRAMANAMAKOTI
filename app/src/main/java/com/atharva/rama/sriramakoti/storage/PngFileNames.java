package com.atharva.rama.sriramakoti.storage;

import java.util.Arrays;
import java.util.Locale;

/**
 * Keeps the sorted list of PNG file names.
 */
public final class PngFileNames {

    private PngFileNames() {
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

    /** Returns a copy of {@code sorted} with {@code name} inserted in order. */
    static String[] withAdded(String[] sorted, String name) {
        int found = Arrays.binarySearch(sorted, name);
        if (found >= 0) {
            return sorted;
        }
        int insertAt = -found - 1;
        String[] result = Arrays.copyOf(sorted, sorted.length + 1);
        System.arraycopy(sorted, insertAt, result, insertAt + 1, sorted.length - insertAt);
        result[insertAt] = name;
        return result;
    }
}
