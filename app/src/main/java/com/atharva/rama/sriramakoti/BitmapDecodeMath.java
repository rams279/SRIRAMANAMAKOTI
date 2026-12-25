package com.atharva.rama.sriramakoti;

/**
 * Sample size calculation for downsampling bitmaps (Android {@code inSampleSize} rules).
 */
public final class BitmapDecodeMath {

    private BitmapDecodeMath() {
    }

    public static int calculateInSampleSize(int width, int height, int reqWidth, int reqHeight) {
        int inSampleSize = 1;
        if (height > reqHeight || width > reqWidth) {
            int halfH = height / 2;
            int halfW = width / 2;
            while (halfH / inSampleSize >= reqHeight && halfW / inSampleSize >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return Math.max(1, inSampleSize);
    }
}