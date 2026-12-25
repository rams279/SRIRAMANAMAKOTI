package com.atharva.rama.sriramakoti.print;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.pdf.PdfDocument;

import com.atharva.rama.sriramakoti.common.AppConstants;
import com.atharva.rama.sriramakoti.common.SampledBitmaps;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Renders up to 1008 PNG thumbnails on one A4 portrait page. Call from a background thread.
 */
final class A4SheetPdf {

    /** PDF pages are measured in points, 1/72 inch. */
    private static final int A4_WIDTH_PT = 595;
    private static final int A4_HEIGHT_PT = 842;
    private static final float MARGIN_PT = 10f;
    private static final float GUTTER_PT = 0.5f;

    /** A quarter of the saved size, about 240 dpi at the printed size. */
    private static final int DECODE_WIDTH_PX = AppConstants.SAVE_IMAGE_WIDTH_PX / 4;
    private static final int DECODE_HEIGHT_PX = AppConstants.SAVE_IMAGE_HEIGHT_PX / 4;

    private A4SheetPdf() {
    }

    /** Returns false, writing nothing, when cancelled. */
    static boolean write(List<File> images, OutputStream out, BooleanSupplier cancelled) throws IOException {
        PdfDocument document = new PdfDocument();
        try {
            PdfDocument.Page page = document.startPage(
                    new PdfDocument.PageInfo.Builder(A4_WIDTH_PT, A4_HEIGHT_PT, 1).create());
            boolean complete = drawImages(page.getCanvas(), images, cancelled);
            document.finishPage(page);
            if (!complete || cancelled.getAsBoolean()) {
                return false;
            }
            document.writeTo(out);
            return true;
        } finally {
            document.close();
        }
    }

    private static boolean drawImages(Canvas canvas, List<File> images, BooleanSupplier cancelled) {
        canvas.drawColor(Color.WHITE);
        int cols = AppConstants.PRINT_GRID_COLS;
        int rows = AppConstants.PRINT_GRID_ROWS;
        float cellW = (A4_WIDTH_PT - 2 * MARGIN_PT - (cols - 1) * GUTTER_PT) / cols;
        float cellH = (A4_HEIGHT_PT - 2 * MARGIN_PT - (rows - 1) * GUTTER_PT) / rows;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        RectF target = new RectF();

        int count = Math.min(AppConstants.PRINT_SHEET_CAPACITY, images.size());
        for (int index = 0; index < count; index++) {
            if (cancelled.getAsBoolean()) {
                return false;
            }
            Bitmap bitmap = SampledBitmaps.decode(images.get(index), DECODE_WIDTH_PX, DECODE_HEIGHT_PX);
            if (bitmap == null) {
                continue;
            }
            float left = MARGIN_PT + (index % cols) * (cellW + GUTTER_PT);
            float top = MARGIN_PT + (index / cols) * (cellH + GUTTER_PT);
            float scale = Math.min(cellW / bitmap.getWidth(), cellH / bitmap.getHeight());
            float width = bitmap.getWidth() * scale;
            float height = bitmap.getHeight() * scale;
            target.set(0, 0, width, height);
            target.offset(left + (cellW - width) / 2f, top + (cellH - height) / 2f);
            canvas.drawBitmap(bitmap, null, target, paint);
            bitmap.recycle();
        }
        return true;
    }
}
