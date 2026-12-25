package com.atharva.rama.sriramakoti.common;

import android.graphics.Bitmap;

/**
 * Created by Rama on 29-04-2017.
 */
public class ThumbnailItem {

    private final Bitmap bitmap;

    public ThumbnailItem(Bitmap bitmap) {
        this.bitmap = bitmap;
    }

    public Bitmap getBitmap() {
        return bitmap;
    }
}
