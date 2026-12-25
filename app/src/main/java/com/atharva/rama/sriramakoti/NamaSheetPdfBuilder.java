package com.atharva.rama.sriramakoti;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.pdf.PdfDocument;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Renders up to 1008 PNG thumbnails on one A4 portrait page.
 */
public final class NamaSheetPdfBuilder {

    private static final int A4_WIDTH_PX = 2480;
    private static final int A4_HEIGHT_PX = 3508;
    private static final int MARGIN_PX = 40;
    private static final int GUTTER_PX = 2;

    private NamaSheetPdfBuilder() {
    }

    public static void writeA4Sheet(List<File> imageFiles, OutputStream out) throws IOException {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(A4_WIDTH_PX, A4_HEIGHT_PX, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        canvas.drawColor(0xFFFFFFFF);

        int cols = Constants.PRINT_GRID_COLS;
        int rows = Constants.PRINT_GRID_ROWS;
        int usableW = A4_WIDTH_PX - 2 * MARGIN_PX;
        int usableH = A4_HEIGHT_PX - 2 * MARGIN_PX;
        float cellW = (usableW - (cols - 1) * GUTTER_PX) / (float) cols;
        float cellH = (usableH - (rows - 1) * GUTTER_PX) / (float) rows;

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        int maxCells = Math.min(Constants.PRINT_SHEET_CAPACITY, imageFiles.size());

        for (int index = 0; index < maxCells; index++) {
            int row = index / cols;
            int col = index % cols;
            float left = MARGIN_PX + col * (cellW + GUTTER_PX);
            float top = MARGIN_PX + row * (cellH + GUTTER_PX);
            RectF cell = new RectF(left, top, left + cellW, top + cellH);

            File file = imageFiles.get(index);
            Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
            if (bitmap != null) {
                drawFitCenter(canvas, bitmap, cell, paint);
                bitmap.recycle();
            }
        }

        document.finishPage(page);
        document.writeTo(out);
        document.close();
    }

    private static void drawFitCenter(Canvas canvas, Bitmap bitmap, RectF cell, Paint paint) {
        float scale = Math.min(cell.width() / bitmap.getWidth(), cell.height() / bitmap.getHeight());
        float dw = bitmap.getWidth() * scale;
        float dh = bitmap.getHeight() * scale;
        float dx = cell.left + (cell.width() - dw) / 2f;
        float dy = cell.top + (cell.height() - dh) / 2f;
        Matrix matrix = new Matrix();
        matrix.setScale(scale, scale);
        matrix.postTranslate(dx, dy);
        canvas.drawBitmap(bitmap, matrix, paint);
    }
}