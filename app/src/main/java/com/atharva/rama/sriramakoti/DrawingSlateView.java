package com.atharva.rama.sriramakoti;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.media.MediaScannerConnection;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.google.mlkit.vision.digitalink.Ink;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Touch drawing surface for a single slate; records ink for ML Kit recognition.
 */
public class DrawingSlateView extends View {

    private static final float STROKE_WIDTH = 10f;
    private static final float HALF_STROKE_WIDTH = STROKE_WIDTH / 2;

    private final Paint paint = new Paint();
    private final Path path = new Path();
    private final RectF dirtyRect = new RectF();
    private final List<Ink.Stroke> inkStrokes = new ArrayList<>();
    private Ink.Stroke.Builder currentStroke;

    private float lastTouchX;
    private float lastTouchY;
    private boolean saveFlag;

    private SriramaUtility storage;

    public DrawingSlateView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setAntiAlias(true);
        paint.setColor(Color.BLUE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(STROKE_WIDTH);
        setMinimumWidth(100);
        setMinimumHeight(200);
        setPadding(5, 10, 5, 10);
        setBackgroundColor(ContextCompat.getColor(context, R.color.colorWhiteB));
    }

    public void bindStorage(SriramaUtility utility) {
        storage = utility;
    }

    public void setSaveFlag(boolean saveFlag) {
        this.saveFlag = saveFlag;
    }

    public boolean isSaveFlag() {
        return saveFlag;
    }

    public boolean hasInk() {
        return !inkStrokes.isEmpty() || currentStroke != null;
    }

    public Ink buildInk() {
        Ink.Builder builder = Ink.builder();
        for (Ink.Stroke stroke : inkStrokes) {
            builder.addStroke(stroke);
        }
        return builder.build();
    }

    public boolean saveToStorage() {
        if (storage == null) {
            return false;
        }
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return false;
        }
        Bitmap export = renderExportBitmap(width, height);
        File target = storage.getNewFile();
        try (FileOutputStream out = new FileOutputStream(target)) {
            if (!export.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                storage.onSaveFailed(target);
                return false;
            }
            out.flush();
            MediaScannerConnection.scanFile(
                    getContext(),
                    new String[]{target.getAbsolutePath()},
                    null,
                    null);
            return true;
        } catch (IOException e) {
            Log.e(Constants.LOG_TAG, "Save failed", e);
            storage.onSaveFailed(target);
            return false;
        } finally {
            export.recycle();
        }
    }

    private Bitmap renderExportBitmap(int viewWidth, int viewHeight) {
        int outW = Constants.SAVE_IMAGE_WIDTH_PX;
        int outH = Constants.SAVE_IMAGE_HEIGHT_PX;
        Bitmap export = Bitmap.createBitmap(outW, outH, Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(export);
        canvas.drawColor(ContextCompat.getColor(getContext(), R.color.colorWhiteB));

        float scale = Math.min((float) outW / viewWidth, (float) outH / viewHeight);
        float dx = (outW - viewWidth * scale) / 2f;
        float dy = (outH - viewHeight * scale) / 2f;
        canvas.save();
        canvas.translate(dx, dy);
        canvas.scale(scale, scale);
        canvas.drawPath(path, paint);
        canvas.restore();
        return export;
    }

    public void clear() {
        path.reset();
        inkStrokes.clear();
        currentStroke = null;
        invalidate();
        saveFlag = false;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawPath(path, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        saveFlag = true;
        long t = System.currentTimeMillis();
        float eventX = event.getX();
        float eventY = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                path.moveTo(eventX, eventY);
                currentStroke = Ink.Stroke.builder();
                currentStroke.addPoint(Ink.Point.create(eventX, eventY, t));
                lastTouchX = eventX;
                lastTouchY = eventY;
                return true;
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
                resetDirtyRect(eventX, eventY);
                int historySize = event.getHistorySize();
                for (int i = 0; i < historySize; i++) {
                    float historicalX = event.getHistoricalX(i);
                    float historicalY = event.getHistoricalY(i);
                    long historicalT = event.getHistoricalEventTime(i);
                    expandDirtyRect(historicalX, historicalY);
                    path.lineTo(historicalX, historicalY);
                    if (currentStroke != null) {
                        currentStroke.addPoint(Ink.Point.create(historicalX, historicalY, historicalT));
                    }
                }
                path.lineTo(eventX, eventY);
                if (currentStroke != null) {
                    currentStroke.addPoint(Ink.Point.create(eventX, eventY, t));
                }
                if (event.getActionMasked() == MotionEvent.ACTION_UP && currentStroke != null) {
                    inkStrokes.add(currentStroke.build());
                    currentStroke = null;
                }
                break;
            default:
                return false;
        }

        invalidate(
                (int) (dirtyRect.left - HALF_STROKE_WIDTH),
                (int) (dirtyRect.top - HALF_STROKE_WIDTH),
                (int) (dirtyRect.right + HALF_STROKE_WIDTH),
                (int) (dirtyRect.bottom + HALF_STROKE_WIDTH));

        lastTouchX = eventX;
        lastTouchY = eventY;
        return true;
    }

    private void expandDirtyRect(float historicalX, float historicalY) {
        if (historicalX < dirtyRect.left) {
            dirtyRect.left = historicalX;
        } else if (historicalX > dirtyRect.right) {
            dirtyRect.right = historicalX;
        }
        if (historicalY < dirtyRect.top) {
            dirtyRect.top = historicalY;
        } else if (historicalY > dirtyRect.bottom) {
            dirtyRect.bottom = historicalY;
        }
    }

    private void resetDirtyRect(float eventX, float eventY) {
        dirtyRect.left = Math.min(lastTouchX, eventX);
        dirtyRect.right = Math.max(lastTouchX, eventX);
        dirtyRect.top = Math.min(lastTouchY, eventY);
        dirtyRect.bottom = Math.max(lastTouchY, eventY);
    }
}