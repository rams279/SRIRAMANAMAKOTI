package com.atharva.rama.sriramakoti.storage;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PngFileNamesTest {

    @Test
    public void fromDirectoryListing_emptyForNullOrEmpty() {
        assertEquals(0, PngFileNames.fromDirectoryListing(null).length);
        assertEquals(0, PngFileNames.fromDirectoryListing(new String[0]).length);
    }

    @Test
    public void fromDirectoryListing_keepsOnlyPngSorted() {
        String[] input = {"b.txt", "a.png", "c.PNG", null, "z.jpg", "m.png"};
        assertArrayEquals(new String[]{"a.png", "c.PNG", "m.png"}, PngFileNames.fromDirectoryListing(input));
    }

    @Test
    public void withAdded_keepsOrderAndIgnoresDuplicates() {
        String[] sorted = {"a.png", "c.png"};
        assertArrayEquals(new String[]{"a.png", "b.png", "c.png"}, PngFileNames.withAdded(sorted, "b.png"));
        assertArrayEquals(new String[]{"a.png", "c.png", "d.png"}, PngFileNames.withAdded(sorted, "d.png"));
        assertArrayEquals(sorted, PngFileNames.withAdded(sorted, "c.png"));
        assertArrayEquals(new String[]{"a.png"}, PngFileNames.withAdded(new String[0], "a.png"));
    }
}
