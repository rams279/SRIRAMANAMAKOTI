package com.atharva.rama.sriramakoti.capture;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;

import com.atharva.rama.sriramakoti.common.AppConstants;
import com.google.mlkit.vision.digitalink.recognition.Ink;

/**
 * A private copy of one drawing, so the slate can be cleared while the copy is processed.
 */
final class SlateSnapshot {

    final int slateNumber;
    final Ink ink;
    final int width;
    final int height;
    private final Path path;
    private final Paint paint;

    SlateSnapshot(int slateNumber, Ink ink, Path path, Paint paint, int width, int height) {
        this.slateNumber = slateNumber;
        this.ink = ink;
        this.path = new Path(path);
        this.paint = new Paint(paint);
        this.width = width;
        this.height = height;
    }

    /** Draws the copy, centered, at the fixed size of saved images. Safe on any one thread. */
    Bitmap renderForSaving() {
        int outW = AppConstants.SAVE_IMAGE_WIDTH_PX;
        int outH = AppConstants.SAVE_IMAGE_HEIGHT_PX;
        Bitmap image = Bitmap.createBitmap(outW, outH, Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(image);
        canvas.drawColor(Color.WHITE);

        float scale = Math.min((float) outW / width, (float) outH / height);
        canvas.translate((outW - width * scale) / 2f, (outH - height * scale) / 2f);
        canvas.scale(scale, scale);
        canvas.drawPath(path, paint);
        return image;
    }
}
