package com.atharva.rama.sriramakoti;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class BitmapDecodeMathTest {

    @Test
    public void calculateInSampleSize_returnsOneWhenAlreadySmall() {
        assertEquals(1, BitmapDecodeMath.calculateInSampleSize(400, 200, 400, 200));
        assertEquals(1, BitmapDecodeMath.calculateInSampleSize(100, 50, 400, 200));
    }

    @Test
    public void calculateInSampleSize_downsamplesLargeImages() {
        assertEquals(2, BitmapDecodeMath.calculateInSampleSize(800, 400, 400, 200));
        assertEquals(4, BitmapDecodeMath.calculateInSampleSize(1600, 800, 400, 200));
    }

    @Test
    public void calculateInSampleSize_neverLessThanOne() {
        assertEquals(1, BitmapDecodeMath.calculateInSampleSize(0, 0, 100, 100));
    }
}