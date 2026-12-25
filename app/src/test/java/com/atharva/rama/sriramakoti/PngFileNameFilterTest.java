package com.atharva.rama.sriramakoti;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

public class PngFileNameFilterTest {

    @Test
    public void fromDirectoryListing_emptyForNullOrEmpty() {
        assertEquals(0, PngFileNameFilter.fromDirectoryListing(null).length);
        assertEquals(0, PngFileNameFilter.fromDirectoryListing(new String[0]).length);
    }

    @Test
    public void fromDirectoryListing_keepsOnlyPngSorted() {
        String[] input = {"b.txt", "a.png", "c.PNG", null, "z.jpg", "m.png"};
        String[] out = PngFileNameFilter.fromDirectoryListing(input);
        assertArrayEquals(new String[]{"a.png", "c.PNG", "m.png"}, out);
    }
}