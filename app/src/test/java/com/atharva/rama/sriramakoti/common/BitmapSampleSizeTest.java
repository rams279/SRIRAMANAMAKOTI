package com.atharva.rama.sriramakoti.common;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class BitmapSampleSizeTest {

    @Test
    public void calculate_returnsOneWhenAlreadySmall() {
        assertEquals(1, BitmapSampleSize.calculate(400, 200, 400, 200));
        assertEquals(1, BitmapSampleSize.calculate(100, 50, 400, 200));
    }

    @Test
    public void calculate_downsamplesLargeImages() {
        assertEquals(2, BitmapSampleSize.calculate(800, 400, 400, 200));
        assertEquals(4, BitmapSampleSize.calculate(1600, 800, 400, 200));
    }

    @Test
    public void calculate_halvesThumbnailsAndQuartersPrintedImages() {
        assertEquals(2, BitmapSampleSize.calculate(
                AppConstants.SAVE_IMAGE_WIDTH_PX, AppConstants.SAVE_IMAGE_HEIGHT_PX,
                AppConstants.THUMBNAIL_WIDTH_PX, AppConstants.THUMBNAIL_HEIGHT_PX));
        assertEquals(4, BitmapSampleSize.calculate(
                AppConstants.SAVE_IMAGE_WIDTH_PX, AppConstants.SAVE_IMAGE_HEIGHT_PX, 100, 50));
    }

    @Test
    public void calculate_neverLessThanOne() {
        assertEquals(1, BitmapSampleSize.calculate(0, 0, 100, 100));
    }
}
