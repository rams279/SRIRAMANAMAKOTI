package com.atharva.rama.sriramakoti.common;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.File;

/**
 * Decodes image files close to the size they are shown at. Call from a background thread.
 */
public final class SampledBitmaps {

    private SampledBitmaps() {
    }

    /** Returns null when the file is missing or not an image. */
    public static Bitmap decode(File file, int reqWidth, int reqHeight) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), options);

        options.inSampleSize = BitmapSampleSize.calculate(
                options.outWidth, options.outHeight, reqWidth, reqHeight);
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        options.inJustDecodeBounds = false;
        return BitmapFactory.decodeFile(file.getAbsolutePath(), options);
    }
}
